package fr.unilasalle.pleinmalin.ui.settings

import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand

/**
 * État des paramètres.
 * @param firstName saisie en cours (enregistrée dès qu'elle est valide)
 * @param showNameError prénom vide : il n'est pas enregistré
 */
data class SettingsUiState(
    val isLoading: Boolean = true,
    val firstName: String = "",
    val showNameError: Boolean = false,
    val favoriteBrand: KnownBrand? = null,
    val radiusKm: Int = 10,
    val vehicleCount: Int = 0
)
