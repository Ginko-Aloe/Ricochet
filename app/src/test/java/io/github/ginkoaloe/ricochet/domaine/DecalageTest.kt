package io.github.ginkoaloe.ricochet.domaine

import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

class DecalageTest {

    private val paris: ZoneId = ZoneId.of("Europe/Paris")

    private fun le(texte: String): Instant = LocalDateTime.parse(texte).atZone(paris).toInstant()

    /** Arrosee le lundi 2 novembre a 18 h, tous les 3 jours : due le jeudi 5 a 18 h. */
    private val arroser = Tache("Arroser", 3.days, listOf(le("2026-11-02T18:00")), creee = le("2026-10-01T08:00"))

    // ------------------------------------------------------------ Ricochet

    @Test
    fun `decaler une echeance a venir la deplace d'autant de jours`() {
        val decalee = arroser.decaler(2, maintenant = le("2026-11-03T10:00"), zone = paris)!!

        assertEquals(le("2026-11-07T18:00"), decalee.echeance)
        assertEquals(arroser.historique, decalee.historique)
    }

    @Test
    fun `une tache en retard se decale depuis maintenant`() {
        val decalee = arroser.decaler(1, maintenant = le("2026-11-07T12:00"), zone = paris)!!

        assertEquals(le("2026-11-08T12:00"), decalee.echeance)
        assertFalse(decalee.estDue(le("2026-11-07T12:00")))
    }

    @Test
    fun `une periode en heures se decale en heures`() {
        val pilule = Tache("Pilule", 8.hours, listOf(le("2026-11-03T08:00")), creee = le("2026-11-01T08:00"))

        assertEquals(UniteDeDecalage.HEURES, pilule.uniteDeDecalage)
        assertEquals(le("2026-11-03T19:00"), pilule.decaler(3, le("2026-11-03T10:00"), paris)!!.echeance)
        assertEquals(UniteDeDecalage.JOURS, arroser.uniteDeDecalage)
    }

    @Test
    fun `on peut avancer, jusqu'a mettre la tache en retard`() {
        val avancee = arroser.decaler(-1, le("2026-11-03T10:00"), paris)!!
        assertEquals(le("2026-11-04T18:00"), avancee.echeance)

        val enRetard = arroser.decaler(-3, le("2026-11-03T10:00"), paris)!!
        assertTrue(enRetard.estDue(le("2026-11-03T10:00")))
    }

    @Test
    fun `les decalages se cumulent`() {
        val maintenant = le("2026-11-03T10:00")
        val deuxFois = arroser.decaler(1, maintenant, paris)!!.decaler(1, maintenant, paris)!!

        assertEquals(le("2026-11-07T18:00"), deuxFois.echeance)
        assertEquals(Decalage(le("2026-11-05T18:00"), le("2026-11-07T18:00")), deuxFois.decalageActif)
    }

    @Test
    fun `un decalage ramene a zero s'efface`() {
        val maintenant = le("2026-11-03T10:00")
        val aller = arroser.decaler(2, maintenant, paris)!!

        assertNull(aller.decaler(-2, maintenant, paris)!!.decalage)
        assertNull(aller.annulerDecalage().decalage)
        assertEquals(arroser.echeance, aller.annulerDecalage().echeance)
    }

    @Test
    fun `le Fait suivant rend la main au rythme`() {
        val decalee = arroser.decaler(2, le("2026-11-03T10:00"), paris)!!
        val faite = decalee.accomplir(le("2026-11-06T09:00"))

        assertEquals(le("2026-11-09T09:00"), faite.echeance)
        assertNull(faite.decalageActif)
    }

    @Test
    fun `retirer le Fait rend vie au decalage`() {
        val decalee = arroser.decaler(2, le("2026-11-03T10:00"), paris)!!
        val faite = decalee.accomplir(le("2026-11-06T09:00"))

        assertEquals(le("2026-11-07T18:00"), faite.annulerDernier().echeance)
    }

    @Test
    fun `changer la periode annule le decalage`() {
        val decalee = arroser.decaler(2, le("2026-11-03T10:00"), paris)!!
        val modifiee = decalee.copy(rythme = Rythme.Ricochet(4.days))

        assertEquals(le("2026-11-06T18:00"), modifiee.echeance)
    }

    // ------------------------------------------------------------ Rendez-vous

    /** Chaque lundi a 19 h, creee le mercredi 4 novembre : premiere occurrence le 9. */
    private val poubelles = Tache(
        "Poubelles",
        Rythme.RendezVous(Calendrier.Hebdomadaire(setOf(DayOfWeek.MONDAY)), LocalTime.of(19, 0), zone = paris),
        creee = le("2026-11-04T10:00"),
    )

    @Test
    fun `un rendez-vous decale ne deplace que la prochaine occurrence`() {
        val decale = poubelles.decaler(1, le("2026-11-06T10:00"), paris)!!

        assertEquals(le("2026-11-10T19:00"), decale.echeance)
        assertTrue(decale.decalageActif != null)
        val apres = decale.accomplir(le("2026-11-10T19:30"))
        assertEquals(le("2026-11-16T19:00"), apres.echeance)
        assertNull(apres.decalageActif)
    }

    @Test
    fun `le Fait de l'occurrence decalee se mesure a sa nouvelle date`() {
        val fait = poubelles.decaler(1, le("2026-11-06T10:00"), paris)!!.accomplir(le("2026-11-10T19:00"))

        assertEquals(0, fait.accomplissements().single().ecart!!.inWholeMinutes.toInt())
    }

    @Test
    fun `un rendez-vous ne se decale pas au-dela de l'occurrence suivante`() {
        val maintenant = le("2026-11-06T10:00")

        assertNull(poubelles.decaler(7, maintenant, paris))
        assertTrue(poubelles.decaler(6, maintenant, paris) != null)
    }

    @Test
    fun `un rendez-vous ne recule pas avant l'occurrence precedente`() {
        val semaineDeux = poubelles.accomplir(le("2026-11-09T19:10"))

        assertNull(semaineDeux.decaler(-7, le("2026-11-10T10:00"), paris))
    }

    /** Absorbe : les lundis manques sont pardonnes, decaler repart de maintenant. */
    @Test
    fun `un rendez-vous en retard se decale depuis maintenant et n'est plus du`() {
        val maintenant = le("2026-11-18T10:00")
        assertTrue(poubelles.estDue(maintenant))

        val decale = poubelles.decaler(1, maintenant, paris)!!

        assertEquals(le("2026-11-19T10:00"), decale.echeance)
        assertFalse(decale.estDue(maintenant))
        assertEquals(0, decale.oublis(maintenant))
    }
}
