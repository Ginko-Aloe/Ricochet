package io.github.ginkoaloe.ricochet.donnees

import android.content.SharedPreferences
import io.github.ginkoaloe.ricochet.domaine.ChangementDeJour
import java.time.LocalTime

/**
 * Les reglages de l'application.
 *
 * Dans les preferences, hors de `taches.json` : ce sont des choix propres a ce
 * telephone, pas des donnees. Ils n'entrent donc pas dans l'archive d'export.
 */
class Reglages(private val preferences: SharedPreferences) {

    /** Le rappel du matin, qui annonce les taches de la journee. Coupe par defaut. */
    var rappelDuMatin: Boolean
        get() = preferences.getBoolean(RAPPEL_DU_MATIN, false)
        set(actif) = preferences.edit().putBoolean(RAPPEL_DU_MATIN, actif).apply()

    /**
     * Son heure, 8 h par defaut. Gardee meme rappel coupe : on la retrouve en le
     * reactivant. Conservee en minutes depuis minuit.
     */
    var heureDuMatin: LocalTime
        get() = preferences.getInt(HEURE_DU_MATIN, 8 * 60).let { LocalTime.of(it / 60, it % 60) }
        set(heure) = preferences.edit().putInt(HEURE_DU_MATIN, heure.hour * 60 + heure.minute).apply()

    /**
     * L'heure a laquelle une journee commence, minuit par defaut. En minutes depuis
     * minuit, comme l'heure du matin.
     *
     * L'ecrire la pose aussitot dans [ChangementDeJour], que le domaine lit : sans quoi
     * le nouveau reglage n'aurait d'effet qu'au prochain chargement des taches.
     */
    var changementDeJour: LocalTime
        get() = preferences.getInt(CHANGEMENT_DE_JOUR, 0).let { LocalTime.of(it / 60, it % 60) }
        set(heure) {
            preferences.edit().putInt(CHANGEMENT_DE_JOUR, heure.hour * 60 + heure.minute).apply()
            ChangementDeJour.heure = heure
        }

    private companion object {
        const val RAPPEL_DU_MATIN = "rappel_du_matin"
        const val HEURE_DU_MATIN = "heure_du_matin"
        const val CHANGEMENT_DE_JOUR = "changement_de_jour"
    }
}
