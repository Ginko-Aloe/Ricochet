package io.github.ginkoaloe.ricochet.domaine

import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals

class PeriodeMoisTest {

    private val paris: ZoneId = ZoneId.of("Europe/Paris")

    private fun le(texte: String): Instant = LocalDateTime.parse(texte).atZone(paris).toInstant()

    private fun tousLes(mois: Int, fait: String) =
        Tache("Filtre", Rythme.Ricochet(Periode.Mois(mois), paris), listOf(le(fait)), creee = le("2026-01-01T08:00"))

    @Test
    fun `un Ricochet mensuel est du le meme jour du mois suivant, a la meme heure`() {
        assertEquals(le("2026-04-12T18:00"), tousLes(1, fait = "2026-03-12T18:00").echeance)
    }

    @Test
    fun `fait un 31 janvier, il est du le dernier jour de fevrier`() {
        assertEquals(le("2026-02-28T09:00"), tousLes(1, fait = "2026-01-31T09:00").echeance)
        assertEquals(le("2028-02-29T09:00"), tousLes(1, fait = "2028-01-31T09:00").echeance)
    }

    @Test
    fun `tous les 3 mois`() {
        assertEquals(le("2027-02-15T10:00"), tousLes(3, fait = "2026-11-15T10:00").echeance)
    }

    /** L'heure reste celle de l'horloge, de part et d'autre du passage a l'heure d'ete. */
    @Test
    fun `l'heure tient au changement d'heure`() {
        assertEquals(le("2026-04-10T09:00"), tousLes(1, fait = "2026-03-10T09:00").echeance)
    }

    @Test
    fun `l'ecart de l'historique se mesure au mois du calendrier`() {
        val tache = Tache(
            "Filtre", Rythme.Ricochet(Periode.Mois(1), paris),
            listOf(le("2026-03-12T18:00"), le("2026-04-14T18:00")), creee = le("2026-02-12T18:00"),
        )

        assertEquals(listOf(48, 0), tache.accomplissements().map { it.ecart!!.inWholeHours.toInt() })
    }
}
