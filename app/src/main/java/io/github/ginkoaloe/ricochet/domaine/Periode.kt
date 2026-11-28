package io.github.ginkoaloe.ricochet.domaine

import java.time.Instant
import java.time.ZoneId
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.toJavaDuration

/**
 * L'ecart entre un accomplissement et l'echeance suivante d'un Ricochet.
 *
 * Une **duree** fixe (heures, jours, semaines), ou un nombre de **mois du
 * calendrier** : un mois n'est pas une duree, il fait de 28 a 31 jours. Voir
 * `docs/adr/0001-periode-en-mois-du-calendrier.md`.
 */
sealed interface Periode {

    /** L'instant une periode apres [depuis], le mois se comptant dans [zone]. */
    fun apres(depuis: Instant, zone: ZoneId): Instant

    /**
     * Une duree representative, pour ce qui ne demande qu'un ordre de grandeur : un
     * report proportionne, le seuil des projections au calendrier. Exacte pour une
     * duree ; un mois moyen sinon.
     */
    val dureeTypique: Duration

    data class Duree(val duree: Duration) : Periode {
        init {
            require(duree.isPositive()) { "La periode doit etre strictement positive, recu : $duree" }
        }

        override fun apres(depuis: Instant, zone: ZoneId): Instant = depuis.plus(duree.toJavaDuration())
        override val dureeTypique: Duration get() = duree
    }

    /**
     * Un mois du calendrier : fait le 31 janvier, du le dernier jour de fevrier, comme
     * le « dernier jour » des Rendez-vous.
     */
    data class Mois(val nombre: Int) : Periode {
        init {
            require(nombre > 0) { "Le nombre de mois doit etre strictement positif, recu : $nombre" }
        }

        override fun apres(depuis: Instant, zone: ZoneId): Instant =
            depuis.atZone(zone).plusMonths(nombre.toLong()).toInstant()

        override val dureeTypique: Duration get() = MOIS_MOYEN * nombre
    }
}

/** 365,2425 jours / 12 : le mois de l'annee gregorienne moyenne. */
private val MOIS_MOYEN: Duration = 30.436875.days
