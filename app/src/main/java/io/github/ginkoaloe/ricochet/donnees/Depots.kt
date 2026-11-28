package io.github.ginkoaloe.ricochet.donnees

import android.content.Context
import io.github.ginkoaloe.ricochet.domaine.ChangementDeJour
import java.io.File

/**
 * Ou vivent les donnees, pour tout le monde — l'interface comme les recepteurs de
 * notification, qui tournent sans activite et doivent pouvoir lire et ecrire seuls.
 *
 * Tous passent par ici avant de lire les taches : c'est donc ici que le changement de
 * jour regle sur ce telephone est pose, avant qu'aucune echeance ne soit calculee.
 */
fun depotTaches(contexte: Context): DepotTaches {
    ChangementDeJour.heure = reglages(contexte).changementDeJour
    return DepotTaches(File(contexte.filesDir, "taches.json"))
}

fun depotImages(contexte: Context) = DepotImages(File(contexte.filesDir, "images"))

fun reglages(contexte: Context) = Reglages(contexte.getSharedPreferences("reglages", Context.MODE_PRIVATE))
