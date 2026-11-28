package io.github.ginkoaloe.ricochet.ui

import io.github.ginkoaloe.ricochet.domaine.Periode
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class UnitePeriodeTest {

    @Test
    fun `la plus grande unite qui tombe juste l'emporte`() {
        assertEquals(2L to UnitePeriode.SEMAINES, 14.days.decomposer())
        assertEquals(1L to UnitePeriode.SEMAINES, 7.days.decomposer())
        assertEquals(3L to UnitePeriode.JOURS, 3.days.decomposer())
        assertEquals(1L to UnitePeriode.JOURS, 24.hours.decomposer())
        assertEquals(8L to UnitePeriode.HEURES, 8.hours.decomposer())
    }

    @Test
    fun `une duree qui ne tombe juste dans aucune unite reste en heures`() {
        assertEquals(36L to UnitePeriode.HEURES, 36.hours.decomposer())
        assertEquals(50L to UnitePeriode.HEURES, 50.hours.decomposer())
    }

    /** Dix jours tombent juste en jours, mais pas en semaines : ce sont des jours. */
    @Test
    fun `faute de tomber sur des semaines, on retombe sur les jours`() {
        assertEquals(10L to UnitePeriode.JOURS, 10.days.decomposer())
    }

    @Test
    fun `une periode plus courte qu'une heure est ramenee a une heure`() {
        assertEquals(1L to UnitePeriode.HEURES, 30.minutes.decomposer())
    }

    @Test
    fun `decomposer puis recomposer rend la periode d'origine`() {
        listOf(8.hours, 3.days, 14.days, 36.hours, 1.days, 10.days).map(Periode::Duree)
            .plus(listOf(Periode.Mois(1), Periode.Mois(6)))
            .forEach { origine ->
                val (nombre, unite) = origine.decomposer()
                assertEquals(origine, unite.vers(nombre), "aller-retour sur $origine")
            }
    }

    @Test
    fun `chaque unite convertit correctement`() {
        assertEquals(Periode.Duree(5.hours), UnitePeriode.HEURES.vers(5))
        assertEquals(Periode.Duree(5.days), UnitePeriode.JOURS.vers(5))
        assertEquals(Periode.Duree(21.days), UnitePeriode.SEMAINES.vers(3))
        assertEquals(Periode.Mois(2), UnitePeriode.MOIS.vers(2))
    }

    /** Un mois ne se decompose jamais en jours : 30 jours restent 30 jours. */
    @Test
    fun `un mois reste un mois`() {
        assertEquals(1L to UnitePeriode.MOIS, Periode.Mois(1).decomposer())
        assertEquals(30L to UnitePeriode.JOURS, Periode.Duree(30.days).decomposer())
    }
}
