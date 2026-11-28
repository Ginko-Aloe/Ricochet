package io.github.ginkoaloe.ricochet.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.ginkoaloe.ricochet.R
import io.github.ginkoaloe.ricochet.domaine.Tache
import io.github.ginkoaloe.ricochet.domaine.decaler
import io.github.ginkoaloe.ricochet.domaine.uniteDeDecalage
import java.time.Instant
import java.time.ZoneId

/**
 * Decaler l'echeance d'une tache : « Plus tot » et « Plus tard » par heures ou par
 * jours, et l'apercu de la nouvelle echeance.
 *
 * Rien n'est enregistre avant *Valider*. Le pas se compte depuis la tache telle
 * qu'elle est a l'ouverture : on essaie, on revient, sans cumuler par megarde.
 *
 * @param pied ce que la saisie offre en plus, sous l'apercu : « Sauter cette fois »
 *   pour un Rendez-vous.
 */
@Composable
fun DialogueDecalage(
    tache: Tache,
    maintenant: Instant,
    onValider: (Tache) -> Unit,
    onAbandon: () -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
    pied: @Composable () -> Unit = {},
) {
    val t = rememberTextes()
    var pas by remember(tache.id) { mutableIntStateOf(0) }
    val unite = tache.uniteDeDecalage
    val decalee = tache.decaler(pas, maintenant, zone)
    val plusTot = tache.decaler(pas - 1, maintenant, zone) != null
    val plusTard = tache.decaler(pas + 1, maintenant, zone) != null

    AlertDialog(
        onDismissRequest = onAbandon,
        title = { Text(stringResource(R.string.decaler_titre)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    libellePas(t, pas, unite),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                // Deux boutons de meme largeur, sous le pas : cote a cote avec lui, « Plus
                // tard » sortait de la boite de dialogue.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = { pas-- }, enabled = plusTot, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.plus_tot), maxLines = 1)
                    }
                    OutlinedButton(onClick = { pas++ }, enabled = plusTard, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.plus_tard), maxLines = 1)
                    }
                }
                // Sans decalage, il n'y a pas de nouvelle echeance a annoncer.
                if (pas != 0 && decalee != null) {
                    Text(
                        text = libelleNouvelleEcheance(t, decalee.echeance, zone),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (!plusTard || !plusTot) {
                    Text(
                        text = stringResource(R.string.decalage_impossible),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                pied()
            }
        },
        confirmButton = {
            TextButton(onClick = { decalee?.let(onValider) }, enabled = pas != 0 && decalee != null) {
                Text(stringResource(R.string.valider))
            }
        },
        dismissButton = { TextButton(onClick = onAbandon) { Text(stringResource(R.string.annuler)) } },
    )
}
