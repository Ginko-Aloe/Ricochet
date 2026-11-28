package io.github.ginkoaloe.ricochet.domaine

import java.time.Instant

/**
 * Ce que l'historique d'un Rendez-vous a solde. **Jamais stocke** : on le recalcule
 * a partir de l'historique et du calendrier, si bien qu'une correction d'historique
 * reste juste sans rien de plus.
 *
 * Chaque *Fait*, dans l'ordre, solde une occurrence :
 * - par defaut, **la plus proche** — une fenetre d'une demi-intervalle de chaque cote,
 *   d'ou le loyer paye le 28 qui compte pour le 1er ; et si elle l'est deja, **la
 *   suivante**, pour qu'on puisse toujours faire en avance. Les occurrences sautees
 *   sont **absorbees** : deux mois manques, un seul *Fait* remet a jour ;
 * - avec « Tenir le compte des oublis », **la plus ancienne non soldee** : chaque
 *   oubli est une dette, rattrapee dans l'ordre.
 *
 * Les deux regles se disent d'un trait : le *Fait* solde la prochaine occurrence non
 * soldee, sauf qu'en mode absorbe il saute en avant jusqu'a la plus proche.
 *
 * **Le calendrier commence a sa reference** — sa premiere occurrence quand il a ete
 * cree ou modifie —, pas a la creation de la tache. Sans quoi un vieux Ricochet
 * devenu Rendez-vous, ou un *Fait* antidate qui fait reculer la creation, ferait
 * surgir des dizaines d'occurrences jamais soldees. Un *Fait* anterieur a la fenetre
 * de la premiere occurrence ne solde donc rien : il date d'avant ce calendrier.
 *
 * Une occurrence **sautee** est soldee sans *Fait* : aucun *Fait* ne la vise, et en
 * mode absorbe elle pardonne celles d'avant, comme le ferait un *Fait*.
 */
internal class Suivi(
    private val rendezVous: Rythme.RendezVous,
    creee: Instant,
    historique: List<Instant>,
    private val decalage: Decalage? = null,
    sauts: List<Instant> = emptyList(),
) {
    private val iterateur = rendezVous
        .occurrences(rendezVous.reference?.atStartOfDay(rendezVous.zone)?.toInstant() ?: creee)
        .iterator()
    private val vues = ArrayList<Instant>()

    /** La [rang]-ieme occurrence **du calendrier**, en partant de 0, sans decalage. */
    @Synchronized
    fun naturelle(rang: Int): Instant {
        while (vues.size <= rang) vues += iterateur.next()
        return vues[rang]
    }

    /**
     * La [rang]-ieme occurrence **telle qu'elle tombe** : a sa date du calendrier, ou a
     * celle ou on l'a decalee. Le decalage restant borne entre ses voisines, l'ordre des
     * occurrences ne change pas.
     */
    fun occurrence(rang: Int): Instant =
        naturelle(rang).let { if (it == decalage?.de) decalage.vers else it }

    /** Le rang de l'occurrence du calendrier qui tombe a [instant], s'il y en a une. */
    fun rangDe(instant: Instant): Int? {
        var k = 0
        while (naturelle(k).isBefore(instant)) k++
        return k.takeIf { naturelle(it) == instant }
    }

    /** Le rang de l'occurrence decalee, ou `null` s'il n'y en a pas, ou plus. */
    val rangDecale: Int? = decalage?.let { rangDe(it.de) }

    /** Les rangs des occurrences sautees que ce calendrier connait encore. */
    val sautes: Set<Int> = sauts.mapNotNull(::rangDe).toSet()

    /** Les rangs qui restent a solder, dans l'ordre : de [prochaine] en avant, sauts exclus. */
    fun aSolder(): Sequence<Int> = generateSequence(prochaine) { it + 1 }.filter { it !in sautes }

    /** Le premier rang a partir de [rang] qui n'a pas ete saute. */
    private fun horsSauts(rang: Int): Int {
        var k = rang
        while (k in sautes) k++
        return k
    }

    /**
     * Pour chaque accomplissement, dans l'ordre chronologique, le rang de l'occurrence
     * soldee — ou `null` s'il date d'avant ce calendrier.
     */
    val soldees: List<Pair<Instant, Int?>>

    /** Le rang de la premiere occurrence non soldee. */
    val prochaine: Int

    init {
        val debutFenetre = occurrence(0).minus(java.time.Duration.between(occurrence(0), occurrence(1)).dividedBy(2))
        var p = horsSauts(0)
        soldees = historique.sorted().map { quand ->
            if (quand.isBefore(debutFenetre)) return@map quand to null
            val proche = plusProche(quand)
            val soldee = if (!rendezVous.tenirLeCompteDesOublis && proche > p) proche else p
            p = horsSauts(soldee + 1)
            quand to soldee
        }
        if (!rendezVous.tenirLeCompteDesOublis) {
            // Sauter ou decaler une occurrence manquee, c'est passer a autre chose : en
            // mode absorbe, les oublis d'avant sont pardonnes, comme le ferait un Fait.
            sautes.maxOrNull()?.let { p = maxOf(p, horsSauts(it + 1)) }
            rangDecale?.let { p = maxOf(p, it) }
        }
        prochaine = p
    }

    /**
     * Le rang de l'occurrence la plus proche de [instant], hors occurrences sautees ; a
     * egalite, la suivante.
     */
    private fun plusProche(instant: Instant): Int {
        var k = 0
        while (occurrence(k).isBefore(instant)) k++
        val apres = horsSauts(k)
        val avant = (k - 1 downTo 0).firstOrNull { it !in sautes } ?: return apres
        val versAvant = java.time.Duration.between(occurrence(avant), instant)
        val versApres = java.time.Duration.between(instant, occurrence(apres))
        return if (versAvant < versApres) avant else apres
    }
}
