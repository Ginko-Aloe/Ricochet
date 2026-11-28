package io.github.ginkoaloe.ricochet.domaine

import org.junit.After
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

/** Voir `docs/adr/0002-heure-des-rendez-vous-dans-la-journee.md`. */
class ChangementDeJourTest {

    private val paris: ZoneId = ZoneId.of("Europe/Paris")
    private val troisHeures: LocalTime = LocalTime.of(3, 0)

    private fun le(texte: String): Instant = LocalDateTime.parse(texte).atZone(paris).toInstant()

    @After
    fun retablir() {
        ChangementDeJour.heure = LocalTime.MIDNIGHT
    }

    // ------------------------------------------------------------- la journee

    @Test
    fun `avant le changement de jour, on est encore la veille`() {
        assertEquals(LocalDate.of(2026, 11, 9), le("2026-11-10T01:30").journee(paris, troisHeures))
        assertEquals(LocalDate.of(2026, 11, 10), le("2026-11-10T03:00").journee(paris, troisHeures))
        assertEquals(LocalDate.of(2026, 11, 10), le("2026-11-10T01:30").journee(paris, LocalTime.MIDNIGHT))
    }

    /** Le 29 mars 2026, Paris passe de 2 h a 3 h : la journee commence a 3 h quand meme. */
    @Test
    fun `le changement d'heure ne trouble pas la journee`() {
        assertEquals(LocalDate.of(2026, 3, 28), le("2026-03-29T01:30").journee(paris, troisHeures))
        assertEquals(LocalDate.of(2026, 3, 29), le("2026-03-29T03:30").journee(paris, troisHeures))
        assertEquals(le("2026-03-29T03:00"), LocalDate.of(2026, 3, 29).debut(paris, troisHeures))
    }

    // ------------------------------------------------------------- « Demain », « Dans N jours »

    /** A 23 h, une echeance a 1 h 30 tombe dans la meme journee : dans 2 heures, pas demain. */
    @Test
    fun `les jours se comptent en journees`() {
        val pilule = Tache("Pilule", 8.hours, listOf(le("2026-11-10T17:30")), creee = le("2026-11-01T08:00"))
        val maintenant = le("2026-11-10T23:00")

        assertEquals(0, (pilule.etatEcheance(maintenant, paris, troisHeures) as EtatEcheance.AVenir).jours)
        assertEquals(1, (pilule.etatEcheance(maintenant, paris, LocalTime.MIDNIGHT) as EtatEcheance.AVenir).jours)
    }

    // ------------------------------------------------------------- calendrier

    @Test
    fun `un Fait a 1 h 30 s'inscrit la veille au calendrier`() {
        val chat = Tache("Chat", 1.days, listOf(le("2026-11-10T01:30")), creee = le("2026-11-01T08:00"))

        val agenda = listOf(chat).agenda(
            LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 10), le("2026-11-10T12:00"), paris, troisHeures,
        )
        assertEquals(SorteDeMarque.FAIT, agenda[LocalDate.of(2026, 11, 9)]!!.single().sorte)
    }

    // ------------------------------------------------------------- rappel du matin

    /** Changement a 3 h, rappel a 8 h : la journee en cours, jusqu'a 3 h la nuit suivante. */
    @Test
    fun `le rappel du matin annonce jusqu'au prochain changement de jour`() {
        val chat = Tache("Chat", 1.days, listOf(le("2026-11-10T02:00")), creee = le("2026-11-01T08:00"))   // due le 11 a 2 h

        assertEquals(listOf("Chat"), listOf(chat).duJour(le("2026-11-10T08:00"), paris, troisHeures).map { it.nom })
        assertEquals(emptyList(), listOf(chat).duJour(le("2026-11-10T08:00"), paris, LocalTime.MIDNIGHT))
    }

    /** Changement a 9 h, rappel a 8 h : c'est la journee qui commence a 9 h qu'il annonce. */
    @Test
    fun `un changement de jour apres le rappel annonce la journee qui vient`() {
        val linge = Tache("Linge", 1.days, listOf(le("2026-11-10T08:30")), creee = le("2026-11-01T08:00"))   // due le 11 a 8 h 30

        assertEquals(listOf("Linge"), listOf(linge).duJour(le("2026-11-10T08:00"), paris, LocalTime.of(9, 0)).map { it.nom })
    }

    // ------------------------------------------------------------- Rendez-vous de nuit

    @Test
    fun `lundi a 1 h tombe la nuit de lundi a mardi`() {
        ChangementDeJour.heure = troisHeures
        val nuit = Tache(
            "Sortir le chien",
            Rythme.RendezVous(Calendrier.Hebdomadaire(setOf(DayOfWeek.MONDAY)), LocalTime.of(1, 0), zone = paris),
            creee = le("2026-11-04T10:00"),
        )

        assertEquals(le("2026-11-10T01:00"), nuit.echeance)
    }

    /**
     * Passer de minuit a 3 h fait glisser « lundi a 1 h » d'un jour : le saut et le
     * decalage de cette occurrence la suivent, sans quoi ils ne la retrouveraient plus.
     */
    @Test
    fun `un saut et un decalage suivent leur occurrence quand le changement de jour bouge`() {
        val nuit = Tache(
            "Sortir le chien",
            Rythme.RendezVous(Calendrier.Hebdomadaire(setOf(DayOfWeek.MONDAY)), LocalTime.of(1, 0), zone = paris),
            creee = le("2026-11-04T10:00"),
        )
        val sautee = nuit.sauter(le("2026-11-05T10:00"))!!
        val decalee = nuit.decaler(1, le("2026-11-05T10:00"), paris)!!

        ChangementDeJour.heure = troisHeures
        val sauteeApres = sautee.suivreLeChangementDeJour(LocalTime.MIDNIGHT, troisHeures)
        val decaleeApres = decalee.suivreLeChangementDeJour(LocalTime.MIDNIGHT, troisHeures)

        assertEquals(le("2026-11-17T01:00"), sauteeApres.echeance)
        assertEquals(le("2026-11-11T01:00"), decaleeApres.echeance)
        assertEquals(sautee, sautee.suivreLeChangementDeJour(LocalTime.MIDNIGHT, LocalTime.of(0, 30)))
    }

    @Test
    fun `sans changement de jour, lundi a 1 h reste lundi`() {
        val nuit = Tache(
            "Sortir le chien",
            Rythme.RendezVous(Calendrier.Hebdomadaire(setOf(DayOfWeek.MONDAY)), LocalTime.of(1, 0), zone = paris),
            creee = le("2026-11-04T10:00"),
        )

        assertEquals(le("2026-11-09T01:00"), nuit.echeance)
    }
}
