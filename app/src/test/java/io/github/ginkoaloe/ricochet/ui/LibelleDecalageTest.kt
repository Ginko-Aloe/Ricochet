package io.github.ginkoaloe.ricochet.ui

import io.github.ginkoaloe.ricochet.domaine.Accomplissement
import io.github.ginkoaloe.ricochet.domaine.UniteDeDecalage
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals

class LibelleDecalageTest {

    private val fr = TextesDeTest.francais
    private val en = TextesDeTest.anglais
    private val paris: ZoneId = ZoneId.of("Europe/Paris")

    private fun le(texte: String): Instant = LocalDateTime.parse(texte).atZone(paris).toInstant()

    @Test
    fun `le pas du decalage, signe`() {
        assertEquals("+2 jours", libellePas(fr, 2, UniteDeDecalage.JOURS))
        assertEquals("−1 jour", libellePas(fr, -1, UniteDeDecalage.JOURS))
        assertEquals("+3 heures", libellePas(fr, 3, UniteDeDecalage.HEURES))
        assertEquals("Sans décalage", libellePas(fr, 0, UniteDeDecalage.JOURS))
        assertEquals("+2 days", libellePas(en, 2, UniteDeDecalage.JOURS))
        assertEquals("No change", libellePas(en, 0, UniteDeDecalage.HEURES))
    }

    @Test
    fun `une occurrence sautee dans l'historique`() {
        val saut = Accomplissement(le("2026-11-09T19:00"), ecart = null, pour = le("2026-11-09T19:00"), saute = true)

        assertEquals("Sautée", libelleAccomplissement(fr, saut, paris))
        assertEquals("Skipped", libelleAccomplissement(en, saut, paris))
    }

    @Test
    fun `le reglage du changement de jour dit sa consequence`() {
        assertEquals("Minuit", libelleChangementDeJour(fr, java.time.LocalTime.MIDNIGHT))
        assertEquals("3 h · avant, c'est encore la veille", libelleChangementDeJour(fr, java.time.LocalTime.of(3, 0)))
        assertEquals("3:00 · earlier still counts as the day before", libelleChangementDeJour(en, java.time.LocalTime.of(3, 0)))
    }

    @Test
    fun `la nouvelle date, jour et heure`() {
        assertEquals("Décalée au samedi 7 nov. à 18 h", libelleDecalee(fr, le("2026-11-07T18:00"), paris))
        assertEquals("Moved to Saturday, Nov 7 at 18:00", libelleDecalee(en, le("2026-11-07T18:00"), paris))
        assertEquals("Nouvelle échéance : dimanche 1er nov. à 9 h 30", libelleNouvelleEcheance(fr, le("2026-11-01T09:30"), paris))
    }
}
