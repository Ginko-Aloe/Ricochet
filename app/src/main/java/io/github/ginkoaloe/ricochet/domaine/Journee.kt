package io.github.ginkoaloe.ricochet.domaine

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Le **changement de jour** de l'appareil : l'heure a laquelle une journee commence,
 * minuit par defaut. A 3 h, ce qui se passe avant 3 h appartient a la veille.
 *
 * Un reglage du telephone, comme son fuseau : global, il est pose au chargement des
 * taches (voir `donnees/Depots.kt`). Les fonctions qui decoupent le temps le prennent
 * en parametre, avec celui-ci par defaut ; les Rendez-vous le lisent au calcul de
 * leurs occurrences.
 */
object ChangementDeJour {
    @Volatile
    var heure: LocalTime = LocalTime.MIDNIGHT
}

/**
 * La meme tache, ses sauts et son decalage recales apres que le changement de jour est
 * passe de [ancien] a [nouveau].
 *
 * Un Rendez-vous dont l'heure passe d'un cote a l'autre du changement de jour voit ses
 * occurrences glisser d'un jour (ADR 0002). Sauts et decalage designent une occurrence
 * par son instant : ils glissent avec elle, sans quoi ils ne la retrouveraient plus et
 * un oubli saute redeviendrait a rattraper. Sans effet sur un Ricochet.
 */
fun Tache.suivreLeChangementDeJour(ancien: LocalTime, nouveau: LocalTime): Tache {
    val rdv = rythme as? Rythme.RendezVous ?: return this
    val avant = rdv.heure.isBefore(ancien)
    val apres = rdv.heure.isBefore(nouveau)
    if (avant == apres) return this
    val jours = if (apres) 1L else -1L
    fun glisser(instant: Instant) = instant.atZone(rdv.zone).plusDays(jours).toInstant()
    return copy(
        sauts = sauts.map(::glisser),
        decalage = decalage?.let { Decalage(glisser(it.de), glisser(it.vers)) },
    )
}

/**
 * La journee a laquelle appartient cet instant : sa date a l'horloge de [zone], moins
 * le [changement] de jour. Compte en heure locale, le passage a l'heure d'ete ne la
 * trouble pas.
 */
fun Instant.journee(zone: ZoneId, changement: LocalTime = ChangementDeJour.heure): LocalDate =
    atZone(zone).toLocalDateTime()
        .minusHours(changement.hour.toLong())
        .minusMinutes(changement.minute.toLong())
        .toLocalDate()

/** L'instant ou commence cette journee : a l'heure du [changement] de jour, ce jour-la. */
fun LocalDate.debut(zone: ZoneId, changement: LocalTime = ChangementDeJour.heure): Instant =
    atTime(changement).atZone(zone).toInstant()

/**
 * Ce que le rappel du matin annonce : les taches **en retard**, puis celles qui
 * tombent **d'ici la fin de la journee**, de la plus urgente a la moins urgente.
 */
fun List<Tache>.duJour(
    maintenant: Instant,
    zone: ZoneId,
    changement: LocalTime = ChangementDeJour.heure,
): List<Tache> {
    val fin = finDeJournee(maintenant, zone, changement)
    return filter { it.echeance.isBefore(fin) }.parUrgence(maintenant)
}

/**
 * Combien de fois cette tache tombe d'ici la fin de la journee, la prochaine comprise :
 * une pilule toutes les 2 heures, due a 14 h, tombe a 14 h, 16 h, 18 h, 20 h et 22 h —
 * 5 fois.
 *
 * Au-dela de la prochaine, ce sont des **projections**, comme au calendrier : la tache
 * supposee faite a l'heure, ou des maintenant si elle est en retard. Un Rendez-vous
 * compte ses occurrences du jour.
 */
fun Tache.foisAujourdhui(maintenant: Instant, zone: ZoneId, changement: LocalTime = ChangementDeJour.heure): Int {
    val fin = finDeJournee(maintenant, zone, changement)
    if (!echeance.isBefore(fin)) return 0
    val due = estDue(maintenant)
    val suivantes = when (val r = rythme) {
        is Rythme.Ricochet -> {
            fun suivante(apres: Instant) = r.periode.apres(apres, r.zone)
            generateSequence(suivante(if (due) maintenant else echeance), ::suivante)
                .takeWhile { it.isBefore(fin) }.count()
        }
        // Celles d'apres maintenant ; la prochaine en est, si la tache n'est pas due.
        is Rythme.RendezVous -> suivi!!.let { s ->
            s.aSolder().map(s::occurrence)
                .dropWhile { !it.isAfter(maintenant) }
                .takeWhile { it.isBefore(fin) }.count()
        }.let { if (due) it else it - 1 }
    }
    return 1 + suivantes
}

/**
 * La fin de la journee qu'annonce le rappel du matin : celle qui commence le jour meme,
 * a l'horloge, a l'heure du changement de jour. C'est la journee en cours si le
 * changement est passe ; sinon — changement a 9 h, rappel a 8 h —, la journee qui vient.
 */
private fun finDeJournee(maintenant: Instant, zone: ZoneId, changement: LocalTime): Instant =
    maintenant.atZone(zone).toLocalDate().plusDays(1).debut(zone, changement)

/**
 * Le prochain instant ou il est [heure] dans [zone], strictement apres [maintenant] :
 * aujourd'hui si l'heure n'est pas encore passee, demain sinon.
 *
 * Un jour de changement d'heure, une heure qui n'existe pas (2 h 30 au printemps)
 * glisse a la suivante, comme le fait `java.time`.
 */
fun prochaineFois(heure: LocalTime, maintenant: Instant, zone: ZoneId): Instant {
    val aujourdhui = maintenant.atZone(zone).toLocalDate()
    val ceJour = aujourdhui.atTime(heure).atZone(zone).toInstant()
    return if (ceJour.isAfter(maintenant)) ceJour
    else aujourdhui.plusDays(1).atTime(heure).atZone(zone).toInstant()
}
