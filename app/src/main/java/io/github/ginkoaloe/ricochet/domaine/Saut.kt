package io.github.ginkoaloe.ricochet.domaine

import java.time.Instant

/**
 * La tache, sa prochaine occurrence **sautee** : « pas d'encombrants cette fois, je
 * suis en vacances ». L'occurrence n'est pas due, ne compte pas comme oubli, et la
 * suivante devient l'echeance. Elle reste dans l'historique, retirable.
 *
 * Vise la meme occurrence qu'un decalage : la prochaine, ou en mode absorbe la plus
 * recente des manquees, qui pardonne les autres ; en tenant le compte des oublis, le
 * plus ancien, qu'elle solde sans *Fait*.
 *
 * `null` pour un Ricochet, qui n'a pas d'occurrence a sauter : on le decale.
 */
fun Tache.sauter(maintenant: Instant): Tache? {
    val suivi = suivi ?: return null
    val rang = rangVise(suivi, maintenant)
    return copy(sauts = (sauts + suivi.duCalendrier(rang)).distinct().sorted())
}

/** Rend son occurrence a un saut : elle redevient due a sa date. */
fun Tache.retirerSaut(occurrence: Instant): Tache = copy(sauts = sauts - occurrence)

/**
 * Le rang de l'occurrence que visent un decalage ou un saut a [maintenant] : celle
 * qui est due depuis [Tache.dueDepuis], ou la prochaine.
 */
internal fun Tache.rangVise(suivi: Suivi, maintenant: Instant): Int {
    val due = dueDepuis(maintenant) ?: return suivi.prochaine
    return suivi.aSolder().first { suivi.occurrence(it) == due }
}
