package io.github.ginkoaloe.ricochet.ui

import io.github.ginkoaloe.ricochet.R
import java.time.LocalTime

/**
 * La valeur du reglage du changement de jour, avec sa consequence : « Minuit », ou
 * « 3 h · avant, c'est encore la veille ».
 */
fun libelleChangementDeJour(t: Textes, changement: LocalTime): String =
    if (changement == LocalTime.MIDNIGHT) t.texte(R.string.minuit)
    else t.texte(R.string.changement_de_jour_valeur, libelleHeure(t, changement))
