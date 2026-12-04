package fr.unilasalle.pleinmalin.ui.onboarding

import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleFormState

/** Pages de l'onboarding, dans l'ordre. */
enum class OnboardingStep { WELCOME, NAME, VEHICLE, BRAND, LOCATION }

/**
 * État complet de l'onboarding (une seule source de vérité pour toutes les pages).
 * @param existingVehicleId véhicule déjà enregistré (onboarding relancé) : il sera modifié, pas dupliqué
 */
data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val firstName: String = "",
    val showNameError: Boolean = false,
    val vehicleForm: VehicleFormState = VehicleFormState(),
    val existingVehicleId: Long? = null,
    val favoriteBrand: KnownBrand? = null,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false
) {
    val stepIndex: Int get() = step.ordinal
    val stepCount: Int get() = OnboardingStep.entries.size
    val isFirstStep: Boolean get() = step == OnboardingStep.WELCOME
}
