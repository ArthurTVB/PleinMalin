package fr.unilasalle.pleinmalin.ui.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleFormState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Onboarding : prénom → véhicule → enseigne favorite → localisation.
 * Rien n'est enregistré avant la fin : quitter en cours de route ne laisse pas de données partielles.
 */
class OnboardingViewModel(
    private val profileRepository: ProfileRepository,
    private val vehicleRepository: VehicleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        prefillFromExistingData()
    }

    /**
     * Nouvel affichage de l'onboarding (ex. relancé depuis les paramètres).
     * Le ViewModel vit aussi longtemps que l'Activity : sans cette remise à zéro, il reprendrait
     * à la dernière page de la fois précédente, encore marqué "en cours d'enregistrement".
     */
    fun restart() {
        _uiState.value = OnboardingUiState()
        prefillFromExistingData()
    }

    /** Onboarding relancé depuis les paramètres : on repart des valeurs déjà enregistrées. */
    private fun prefillFromExistingData() {
        viewModelScope.launch {
            val profile = profileRepository.observeProfile().first()
            val vehicle = vehicleRepository.observeCurrentVehicle().first()
            _uiState.update { state ->
                state.copy(
                    firstName = state.firstName.ifEmpty { profile.firstName },
                    favoriteBrand = state.favoriteBrand ?: KnownBrand.fromStoredName(profile.favoriteBrand),
                    vehicleForm = vehicle?.let { VehicleFormState.from(it) } ?: state.vehicleForm,
                    existingVehicleId = vehicle?.id
                )
            }
        }
    }

    fun onFirstNameChange(value: String) {
        _uiState.update { it.copy(firstName = value.take(MAX_FIRST_NAME_LENGTH), showNameError = false) }
    }

    fun onVehicleNameChange(value: String) = updateForm { it.withName(value) }
    fun onFuelToggle(fuel: FuelType) = updateForm { it.toggleFuel(fuel) }
    fun onTankChange(value: String) = updateForm { it.withTankCapacity(value) }
    fun onConsumptionChange(value: String) = updateForm { it.withConsumption(value) }

    fun onBrandSelect(brand: KnownBrand?) {
        _uiState.update { it.copy(favoriteBrand = brand) }
    }

    /** Page suivante, seulement si la page actuelle est valide. */
    fun onNext() {
        val state = _uiState.value
        when (state.step) {
            OnboardingStep.WELCOME -> goTo(OnboardingStep.NAME)
            OnboardingStep.NAME ->
                if (state.firstName.isBlank()) _uiState.update { it.copy(showNameError = true) }
                else goTo(OnboardingStep.VEHICLE)
            OnboardingStep.VEHICLE ->
                if (state.vehicleForm.toDraftOrNull() == null) updateForm { it.copy(showErrors = true) }
                else goTo(OnboardingStep.BRAND)
            OnboardingStep.BRAND -> goTo(OnboardingStep.LOCATION)
            OnboardingStep.LOCATION -> finish()
        }
    }

    fun onBack() {
        val previous = OnboardingStep.entries.getOrNull(_uiState.value.stepIndex - 1) ?: return
        goTo(previous)
    }

    /**
     * Enregistre tout puis marque l'onboarding comme terminé.
     * La racine de l'app observe ce drapeau et affiche alors l'application.
     */
    fun finish() {
        val state = _uiState.value
        if (state.isSaving) return
        val draft = state.vehicleForm.toDraftOrNull() ?: return goTo(OnboardingStep.VEHICLE)
        _uiState.update { it.copy(isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                profileRepository.setFirstName(state.firstName)
                if (state.existingVehicleId != null) {
                    vehicleRepository.update(state.existingVehicleId, draft)
                } else {
                    vehicleRepository.add(draft, makeCurrent = true)
                }
                profileRepository.setFavoriteBrand(state.favoriteBrand?.name)
                profileRepository.setOnboardingCompleted(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Enregistrement de l'onboarding impossible", e)
                _uiState.update { it.copy(isSaving = false, saveFailed = true) }
            }
        }
    }

    private fun goTo(step: OnboardingStep) {
        _uiState.update { it.copy(step = step) }
    }

    private fun updateForm(transform: (VehicleFormState) -> VehicleFormState) {
        _uiState.update { it.copy(vehicleForm = transform(it.vehicleForm)) }
    }

    companion object {
        private const val TAG = "OnboardingViewModel"
        const val MAX_FIRST_NAME_LENGTH = 30

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = pleinMalinApplication().container
                OnboardingViewModel(container.profileRepository, container.vehicleRepository)
            }
        }
    }
}
