package io.github.ginkoaloe.ricochet.ui

import io.github.ginkoaloe.ricochet.R
import io.github.ginkoaloe.ricochet.domaine.UniteDeDecalage
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.absoluteValue

/** Les mots du decalage d'une echeance, en Kotlin pur comme les autres libelles. */

/** « +2 jours », « −3 heures », « Sans décalage ». */
fun libellePas(t: Textes, pas: Int, unite: UniteDeDecalage): String {
    if (pas == 0) return t.texte(R.string.sans_decalage)
    val n = pas.absoluteValue
    val quantite = when (unite) {
        UniteDeDecalage.HEURES -> t.pluriel(R.plurals.duree_heures, n, n)
        UniteDeDecalage.JOURS -> t.pluriel(R.plurals.duree_jours, n, n)
    }
    return t.texte(if (pas > 0) R.string.pas_plus else R.string.pas_moins, quantite)
}

/** « Décalée au samedi 7 nov. à 18 h » : ce que dit le detail d'une echeance deplacee. */
fun libelleDecalee(t: Textes, vers: Instant, zone: ZoneId): String =
    t.texte(R.string.decalee_au, dateEtHeure(t, vers, zone))

/** « Nouvelle échéance : dimanche 1er nov. à 9 h 30 » : l'apercu de la saisie. */
fun libelleNouvelleEcheance(t: Textes, echeance: Instant, zone: ZoneId): String =
    t.texte(R.string.nouvelle_echeance, dateEtHeure(t, echeance, zone))

/**
 * La valeur du reglage, avec sa consequence : « Minuit », ou « 3 h · avant, c'est
 * encore la veille ».
 */
fun libelleChangementDeJour(t: Textes, changement: LocalTime): String =
    if (changement == LocalTime.MIDNIGHT) t.texte(R.string.minuit)
    else t.texte(R.string.changement_de_jour_valeur, libelleHeure(t, changement))

private fun dateEtHeure(t: Textes, instant: Instant, zone: ZoneId): String = t.texte(
    R.string.date_et_heure,
    dateCourte(t, instant, zone, avecJourDeSemaine = true),
    libelleHeure(t, instant.atZone(zone).toLocalTime()),
)
