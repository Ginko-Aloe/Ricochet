package io.github.ginkoaloe.ricochet.donnees

import io.github.ginkoaloe.ricochet.domaine.Periode
import io.github.ginkoaloe.ricochet.domaine.Rythme
import io.github.ginkoaloe.ricochet.domaine.Tache
import io.github.ginkoaloe.ricochet.domaine.accomplissements
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.DurationUnit
import kotlin.time.toJavaDuration

/**
 * L'historique de toutes les taches en CSV, pour l'analyser ailleurs. L'archive zip
 * reste la sauvegarde ; ceci n'est qu'une lecture.
 *
 * CSV standard (RFC 4180) : virgule, point decimal, fins de ligne CRLF, dates ISO
 * 8601 en UTC. Un tableur francais le relira par son assistant d'import ; un script
 * ou Google Sheets, directement.
 *
 * Une ligne par accomplissement, triees par tache puis par date. `ecart_heures` est
 * positif en cas de retard ; pour un Ricochet il est calcule avec la periode
 * **actuelle**, pour un Rendez-vous il se mesure a l'occurrence soldee, que donne
 * `echeance_soldee`. Un Rendez-vous n'a pas de `periode_heures`, ni un Ricochet
 * mensuel : un mois n'a pas de nombre d'heures. `periode` dit la periode en ISO-8601
 * (`PT8H`, `P3D`, `P1M`) ; `evenement` vaut `fait`, ou `saute` pour une occurrence de
 * Rendez-vous sautee.
 *
 * Les colonnes ajoutees viennent toujours **a la fin**, pour qu'un tableur deja
 * branche sur les premieres continue de fonctionner.
 */
fun historiqueEnCsv(taches: List<Tache>): String = buildString {
    append("id,tache,date,ecart_heures,periode_heures,type,echeance_soldee,periode,evenement\r\n")
    for (tache in taches.sortedBy { it.nom.lowercase(Locale.ROOT) }) {
        val periode = (tache.rythme as? Rythme.Ricochet)?.periode
        val enHeures = (periode as? Periode.Duree)?.duree?.let(::heures).orEmpty()
        val type = if (tache.rythme is Rythme.Ricochet) "ricochet" else "rendez-vous"
        for (accompli in tache.accomplissements().asReversed()) {
            append(champ(tache.id)).append(',')
            append(champ(tache.nom)).append(',')
            append(accompli.quand).append(',')
            append(accompli.ecart?.let(::heures).orEmpty()).append(',')
            append(enHeures).append(',')
            append(type).append(',')
            append(accompli.pour?.toString().orEmpty()).append(',')
            append(periode?.let(::iso).orEmpty()).append(',')
            append(if (accompli.saute) "saute" else "fait").append("\r\n")
        }
    }
}

/**
 * La periode en ISO-8601, comme on la saisit : `P3D` plutot que `PT72H`, `P1M` pour un
 * mois, `PT8H` pour une periode infra-journaliere.
 */
private fun iso(periode: Periode): String = when (periode) {
    is Periode.Mois -> "P${periode.nombre}M"
    is Periode.Duree -> periode.duree.let {
        if (it == it.inWholeDays.days) "P${it.inWholeDays}D" else it.toJavaDuration().toString()
    }
}

private fun heures(d: Duration): String = String.format(Locale.ROOT, "%.2f", d.toDouble(DurationUnit.HOURS))

/** Entoure de guillemets ce qui romprait la ligne, en doublant ceux qu'il contient. */
private fun champ(texte: String): String =
    if (texte.any { it == ',' || it == '"' || it == '\r' || it == '\n' }) "\"${texte.replace("\"", "\"\"")}\""
    else texte
