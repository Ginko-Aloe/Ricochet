package io.github.ginkoaloe.ricochet.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.ginkoaloe.ricochet.R
import java.time.Instant
import java.time.LocalTime

/** Le depot public : son code source, et sa licence. */
private const val DEPOT = "https://github.com/Ginko-Aloe/Ricochet"

/**
 * Les reglages, par sections : la journee, les donnees, et ce qu'est l'application.
 *
 * Remplace le menu « Données » de la liste, devenu trop long a mesure que les reglages
 * s'y rangeaient.
 *
 * @param rappelDuMatin l'heure du rappel du matin, ou `null` s'il est coupe.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranReglages(
    rappelDuMatin: LocalTime?,
    onRappelDuMatin: () -> Unit,
    onExporter: () -> Unit,
    onImporter: () -> Unit,
    onExporterCsv: () -> Unit,
    dernierImport: Instant?,
    onAnnulerImport: () -> Unit,
    onRetour: () -> Unit,
    modifier: Modifier = Modifier,
    journee: @Composable () -> Unit = {},
) {
    val t = rememberTextes()
    val liens = LocalUriHandler.current
    val contexte = LocalContext.current
    val version = remember {
        runCatching { contexte.packageManager.getPackageInfo(contexte.packageName, 0).versionName }.getOrNull()
    }
    var confirmerAnnulationImport by remember { mutableStateOf(false) }

    // Revenir avant l'import ecrase ce qui a ete fait depuis : on le dit, et on demande.
    if (confirmerAnnulationImport && dernierImport != null) {
        AlertDialog(
            onDismissRequest = { confirmerAnnulationImport = false },
            title = { Text(stringResource(R.string.annuler_import_titre)) },
            text = {
                Text(
                    stringResource(
                        R.string.annuler_import_texte,
                        libelleDate(t, dernierImport).replaceFirstChar { it.lowercase(t.locale) },
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmerAnnulationImport = false; onAnnulerImport() }) {
                    Text(stringResource(R.string.revenir_en_arriere))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmerAnnulationImport = false }) { Text(stringResource(R.string.garder)) }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.reglages)) },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(painterResource(R.drawable.ic_retour), stringResource(R.string.retour))
                    }
                },
            )
        },
    ) { interieur ->
        Column(
            Modifier
                .padding(interieur)
                .verticalScroll(rememberScrollState())
        ) {
            Section(stringResource(R.string.section_journee))
            journee()
            Ligne(
                titre = stringResource(R.string.rappel_du_matin),
                valeur = rappelDuMatin?.let { t.texte(R.string.a_heure, libelleHeure(t, it)) }
                    ?: stringResource(R.string.coupe),
                onClick = onRappelDuMatin,
            )

            Section(stringResource(R.string.donnees))
            Ligne(stringResource(R.string.exporter), onClick = onExporter)
            Ligne(stringResource(R.string.importer), onClick = onImporter)
            Ligne(stringResource(R.string.exporter_csv), onClick = onExporterCsv)
            // Seulement s'il reste un import a annuler.
            if (dernierImport != null) {
                Ligne(stringResource(R.string.annuler_import), onClick = { confirmerAnnulationImport = true })
            }

            Section(stringResource(R.string.section_a_propos))
            Ligne(stringResource(R.string.version), valeur = version.orEmpty())
            Ligne(stringResource(R.string.code_source), valeur = DEPOT.removePrefix("https://"), onClick = { liens.openUri(DEPOT) })
            Ligne(
                stringResource(R.string.licence),
                valeur = stringResource(R.string.licence_valeur),
                onClick = { liens.openUri("$DEPOT/blob/main/LICENSE") },
            )
        }
    }
}

/** « Changement de jour : 3 h · avant, c'est encore la veille ». */
@Composable
fun LigneChangementDeJour(changement: LocalTime, onClick: () -> Unit) {
    val t = rememberTextes()
    Ligne(
        titre = stringResource(R.string.changement_de_jour),
        valeur = libelleChangementDeJour(t, changement),
        onClick = onClick,
    )
}

/** Le titre d'une section : un intercalaire plutot qu'un cadre. */
@Composable
private fun Section(titre: String) {
    HorizontalDivider(Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
    Text(
        text = titre,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

/** Une ligne de reglage : son nom, sa valeur s'il en a une, et ce qu'elle ouvre. */
@Composable
internal fun Ligne(titre: String, valeur: String? = null, onClick: (() -> Unit)? = null) {
    ListItem(
        headlineContent = { Text(titre) },
        supportingContent = valeur?.takeIf { it.isNotEmpty() }?.let { { Text(it) } },
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    )
}
