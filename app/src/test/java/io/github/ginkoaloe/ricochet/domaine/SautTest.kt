package io.github.ginkoaloe.ricochet.domaine

import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days

class SautTest {

    private val paris: ZoneId = ZoneId.of("Europe/Paris")

    private fun le(texte: String): Instant = LocalDateTime.parse(texte).atZone(paris).toInstant()

    private fun lundis(compte: Boolean = false) = Tache(
        "Encombrants",
        Rythme.RendezVous(Calendrier.Hebdomadaire(setOf(DayOfWeek.MONDAY)), LocalTime.of(19, 0), compte, paris),
        creee = le("2026-11-04T10:00"),
    )

    @Test
    fun `sauter la prochaine occurrence fait de la suivante l'echeance`() {
        val sautee = lundis().sauter(le("2026-11-06T10:00"))!!

        assertEquals(le("2026-11-16T19:00"), sautee.echeance)
        assertFalse(sautee.estDue(le("2026-11-10T08:00")))
        assertEquals(emptyList(), sautee.historique)
    }

    @Test
    fun `le saut figure dans l'historique relu`() {
        val sautee = lundis().sauter(le("2026-11-06T10:00"))!!.accomplir(le("2026-11-16T19:05"))

        val lignes = sautee.accomplissements()
        assertEquals(listOf(false, true), lignes.map { it.saute })
        assertEquals(le("2026-11-09T19:00"), lignes.last().pour)
        assertNull(lignes.last().ecart)
        assertEquals(5, lignes.first().ecart!!.inWholeMinutes.toInt())
    }

    @Test
    fun `retirer un saut rend l'occurrence due`() {
        val sautee = lundis().sauter(le("2026-11-06T10:00"))!!

        val rendue = sautee.retirerSaut(le("2026-11-09T19:00"))
        assertEquals(le("2026-11-09T19:00"), rendue.echeance)
    }

    /** Absorbe : en retard de deux lundis, sauter vise le plus recent et pardonne l'autre. */
    @Test
    fun `sauter une tache en retard la remet a jour`() {
        val maintenant = le("2026-11-18T10:00")
        val sautee = lundis().sauter(maintenant)!!

        assertEquals(le("2026-11-23T19:00"), sautee.echeance)
        assertFalse(sautee.estDue(maintenant))
        assertEquals(listOf(le("2026-11-16T19:00")), sautee.sauts)
    }

    /** En tenant le compte, sauter solde l'oubli le plus ancien, sans Fait. */
    @Test
    fun `sauter un oubli le retire du compte`() {
        val maintenant = le("2026-11-18T10:00")
        val tache = lundis(compte = true)
        assertEquals(2, tache.oublis(maintenant))

        val sautee = tache.sauter(maintenant)!!
        assertEquals(1, sautee.oublis(maintenant))
        assertEquals(le("2026-11-16T19:00"), sautee.echeance)
    }

    @Test
    fun `un Ricochet ne se saute pas, et ignore les sauts herites`() {
        val ricochet = Tache("Arroser", Rythme.Ricochet(3.days), creee = le("2026-11-04T10:00"))
        assertNull(ricochet.sauter(le("2026-11-06T10:00")))

        val converti = lundis().sauter(le("2026-11-06T10:00"))!!.copy(rythme = Rythme.Ricochet(3.days))
        assertEquals(le("2026-11-07T10:00"), converti.echeance)
        assertEquals(emptyList(), converti.accomplissements())
    }

    @Test
    fun `un saut se voit au calendrier`() {
        val sautee = lundis().sauter(le("2026-11-06T10:00"))!!

        val agenda = listOf(sautee).agenda(
            LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 9), le("2026-11-10T10:00"), paris,
        )
        assertEquals(listOf(SorteDeMarque.SAUT), agenda[LocalDate.of(2026, 11, 9)]!!.map { it.sorte })
    }

    @Test
    fun `sauter puis faire la tache ne solde pas l'occurrence sautee`() {
        val faite = lundis().sauter(le("2026-11-06T10:00"))!!.accomplir(le("2026-11-10T09:00"))

        assertTrue(faite.accomplissements().first { !it.saute }.pour == le("2026-11-16T19:00"))
    }
}
