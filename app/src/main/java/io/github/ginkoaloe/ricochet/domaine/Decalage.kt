package io.github.ginkoaloe.ricochet.domaine

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Une echeance deplacee a la main, plus tot ou plus tard, sans toucher a
 * l'historique : « j'arroserai samedi plutot que jeudi ».
 *
 * Il vise une echeance precise, celle que donnait le rythme : [de]. Tant que le
 * rythme donne cette echeance-la, c'est [vers] qui compte ; des qu'il en donne une
 * autre — la tache a ete faite, son rythme a change —, le decalage ne vaut plus rien.
 * C'est ce qui le fait durer « jusqu'au prochain Fait » sans qu'on ait a l'effacer.
 *
 * A ne pas confondre avec le **report** de la notification, qui redonne l'alarme
 * plus tard sans bouger l'echeance.
 */
data class Decalage(val de: Instant, val vers: Instant)

/** L'unite d'un decalage : l'heure pour une periode qui se dit en heures, le jour sinon. */
enum class UniteDeDecalage { HEURES, JOURS }

val Tache.uniteDeDecalage: UniteDeDecalage
    get() {
        val periode = (rythme as? Rythme.Ricochet)?.periode as? Periode.Duree
        return if (periode != null && periode.duree.inWholeHours % 24 != 0L) UniteDeDecalage.HEURES
        else UniteDeDecalage.JOURS
    }

/**
 * La tache, son echeance deplacee de [pas] unites ([uniteDeDecalage]) : en avant si
 * [pas] est positif, en arriere sinon. Le compte part de l'echeance, ou de
 * [maintenant] si elle est passee — une tache en retard de deux jours, decalee d'un
 * jour, est due demain. Un decalage s'ajoute au precedent.
 *
 * Un Rendez-vous ne deplace que sa prochaine occurrence, et pas au-dela de ses
 * voisines : `null` si [pas] l'y menerait. En mode absorbe, une tache en retard
 * deplace l'occurrence manquee la plus recente, et pardonne les precedentes.
 */
fun Tache.decaler(pas: Int, maintenant: Instant, zone: ZoneId = ZoneId.systemDefault()): Tache? {
    val suivi = suivi
    val rang: Int? = suivi?.let { s -> dueDepuis(maintenant)?.let { cibleEnRetard(s, it) } ?: s.prochaine }
    val actuelle = if (suivi != null) suivi.occurrence(rang!!) else echeance
    val de = if (suivi != null) suivi.naturelle(rang!!) else echeanceNaturelle

    val base = if (actuelle.isAfter(maintenant)) actuelle else maintenant
    val vers = when (uniteDeDecalage) {
        UniteDeDecalage.HEURES -> base.plus(pas.toLong(), ChronoUnit.HOURS)
        UniteDeDecalage.JOURS -> base.atZone(zone).plusDays(pas.toLong()).toInstant()
    }

    if (suivi != null) {
        val r = rang!!
        if (r > 0 && !vers.isAfter(suivi.naturelle(r - 1))) return null
        if (!vers.isBefore(suivi.naturelle(r + 1))) return null
    }
    return copy(decalage = if (vers == de) null else Decalage(de, vers))
}

/** Le rang de l'occurrence manquee que vise [due], l'instant ou la tache est due. */
private fun cibleEnRetard(suivi: Suivi, due: Instant): Int =
    generateSequence(suivi.prochaine) { it + 1 }.first { suivi.occurrence(it) == due }

/**
 * Le decalage qui deplace l'echeance actuelle, ou `null` s'il n'y en a pas : de quoi
 * dire « Decalee au samedi 7 ». Une date plutot qu'un nombre de jours : une tache en
 * retard se decale depuis maintenant, et l'ecart avec l'echeance d'origine ne dit
 * plus rien de ce qu'on a demande.
 */
val Tache.decalageActif: Decalage?
    get() {
        val d = decalage ?: return null
        val actif = when (val s = suivi) {
            null -> d.de == echeanceNaturelle
            else -> s.rangDecale == s.prochaine
        }
        return d.takeIf { actif }
    }

/** La tache rendue a son rythme. */
fun Tache.annulerDecalage(): Tache = copy(decalage = null)
