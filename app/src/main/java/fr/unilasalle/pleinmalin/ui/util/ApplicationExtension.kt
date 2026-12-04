package fr.unilasalle.pleinmalin.ui.util

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import fr.unilasalle.pleinmalin.PleinMalinApplication

/** Récupère notre classe Application depuis les "extras" fournis à la Factory d'un ViewModel. */
fun CreationExtras.pleinMalinApplication(): PleinMalinApplication =
    this[APPLICATION_KEY] as PleinMalinApplication
