package io.github.ginkoaloe.ricochet.donnees

import io.github.ginkoaloe.ricochet.domaine.Calendrier
import io.github.ginkoaloe.ricochet.domaine.Periode
import io.github.ginkoaloe.ricochet.domaine.Rythme
import io.github.ginkoaloe.ricochet.domaine.Tache
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.toJavaDuration

class ExportCsvTest {

    private val creation: Instant = Instant.parse("2026-11-02T12:00:00Z")

    private fun apres(d: Duration): Instant = creation.plus(d.toJavaDuration())

    private fun lignes(csv: String) = csv.removeSuffix("\r\n").split("\r\n")

    @Test
    fun `sans historique, il ne reste que l'entete`() {
        assertEquals(
            "id,tache,date,ecart_heures,periode_heures,type,echeance_soldee,periode,evenement\r\n",
            historiqueEnCsv(listOf(Tache("Arroser", 3.days, creee = creation, id = "a"))),
        )
    }

    @Test
    fun `une ligne par accomplissement, du plus ancien au plus recent`() {
        val tache = Tache("Arroser", 3.days, listOf(apres(5.days), apres(7.days)), creee = creation, id = "a")
        assertEquals(
            listOf(
                "id,tache,date,ecart_heures,periode_heures,type,echeance_soldee,periode,evenement",
                "a,Arroser,2026-11-07T12:00:00Z,48.00,72.00,ricochet,,P3D,fait",
                "a,Arroser,2026-11-09T12:00:00Z,-24.00,72.00,ricochet,,P3D,fait",
            ),
            lignes(historiqueEnCsv(listOf(tache))),
        )
    }

    @Test
    fun `les taches sont triees par nom`() {
        val pilule = Tache("pilule", 8.hours, listOf(apres(8.hours)), creee = creation, id = "p")
        val arroser = Tache("Arroser", 3.days, listOf(apres(3.days)), creee = creation, id = "a")
        assertEquals(listOf("a", "p"), lignes(historiqueEnCsv(listOf(pilule, arroser))).drop(1).map { it.substringBefore(',') })
    }

    @Test
    fun `un nom avec virgule ou guillemet est protege`() {
        val tache = Tache("Pain, \"bio\"", 1.days, listOf(apres(1.days)), creee = creation, id = "b")
        assertEquals(
            "b,\"Pain, \"\"bio\"\"\",2026-11-03T12:00:00Z,0.00,24.00,ricochet,,P1D,fait",
            lignes(historiqueEnCsv(listOf(tache)))[1],
        )
    }

    /** Paye le 28 octobre a 18 h (Paris) pour le 1er novembre a 9 h. */
    @Test
    fun `un rendez-vous dit l'occurrence soldee, et n'a pas de periode`() {
        val loyer = Rythme.RendezVous(Calendrier.Mensuel(setOf(1)), zone = ZoneId.of("Europe/Paris"))
        val tache = Tache(
            "Loyer", loyer, listOf(Instant.parse("2026-10-28T17:00:00Z")),
            creee = Instant.parse("2026-10-10T10:00:00Z"), id = "l",
        )
        assertEquals(
            "l,Loyer,2026-10-28T17:00:00Z,-87.00,,rendez-vous,2026-11-01T08:00:00Z,,fait",
            lignes(historiqueEnCsv(listOf(tache)))[1],
        )
    }

    /** Un mois n'a pas de nombre d'heures : `periode_heures` reste vide, `periode` le dit. */
    @Test
    fun `une periode en mois s'ecrit en ISO-8601, sans heures`() {
        val paris = ZoneId.of("Europe/Paris")
        val tache = Tache(
            "Filtre", Rythme.Ricochet(Periode.Mois(3), paris), listOf(Instant.parse("2027-02-02T12:00:00Z")),
            creee = creation, id = "f",
        )
        assertEquals("f,Filtre,2027-02-02T12:00:00Z,0.00,,ricochet,,P3M,fait", lignes(historiqueEnCsv(listOf(tache)))[1])
    }

    /** Le loyer du 1er novembre saute : une ligne `saute`, a la date de l'occurrence, sans ecart. */
    @Test
    fun `une occurrence sautee a sa ligne`() {
        val loyer = Rythme.RendezVous(Calendrier.Mensuel(setOf(1)), zone = ZoneId.of("Europe/Paris"))
        val tache = Tache(
            "Loyer", loyer, creee = Instant.parse("2026-10-10T10:00:00Z"), id = "l",
            sauts = listOf(Instant.parse("2026-11-01T08:00:00Z")),
        )
        assertEquals(
            "l,Loyer,2026-11-01T08:00:00Z,,,rendez-vous,2026-11-01T08:00:00Z,,saute",
            lignes(historiqueEnCsv(listOf(tache)))[1],
        )
    }

    @Test
    fun `une periode en heures s'ecrit en ISO-8601`() {
        val tache = Tache("Pilule", 8.hours, listOf(apres(8.hours)), creee = creation, id = "p")
        assertEquals("p,Pilule,2026-11-02T20:00:00Z,0.00,8.00,ricochet,,PT8H,fait", lignes(historiqueEnCsv(listOf(tache)))[1])
    }
}
