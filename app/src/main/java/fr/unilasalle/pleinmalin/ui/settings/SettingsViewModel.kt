package fr.unilasalle.pleinmalin.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingViewModel
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Paramètres : profil (prénom, enseigne favorite), rayon de recherche par défaut,
 * et relance de l'introduction. Chaque choix est enregistré immédiatement dans DataStore.
 */
class SettingsViewModel(
    private val profileRepository: ProfileRepository,
    vehicleRepository: VehicleRepository
) : ViewModel() {

    /** Saisie du prénom en cours ; null = pas encore modifiée (on affiche la valeur enregistrée). */
    private val nameDraft = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> =
        combine(profileRepository.observeProfile(), vehicleRepository.observeVehicles(), nameDraft) { profile, vehicles, draft ->
            val name = draft ?: profile.firstName
            SettingsUiState(
                isLoading = false,
                firstName = name,
                showNameError = name.isBlank(),
                favoriteBrand = KnownBrand.fromStoredName(profile.favoriteBrand),
                radiusKm = profile.searchRadiusKm,
                vehicleCount = vehicles.size
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onFirstNameChange(value: String) {
        val name = value.take(OnboardingViewModel.MAX_FIRST_NAME_LENGTH)
        nameDraft.value = name
        // Un prénom vide n'est pas enregistré : l'accueil garde l'ancien en attendant
        if (name.isNotBlank()) viewModelScope.launch { profileRepository.setFirstName(name) }
    }

    fun onBrandSelect(brand: KnownBrand?) {
        viewModelScope.launch { profileRepository.setFavoriteBrand(brand?.name) }
    }

    fun onRadiusSelect(radiusKm: Int) {
        viewModelScope.launch { profileRepository.setSearchRadiusKm(radiusKm) }
    }

    /**
     * Relance l'introduction : la racine de l'app l'affiche aussitôt,
     * pré-remplie avec le profil et le véhicule actuels (rien n'est perdu).
     */
    fun onReplayOnboarding() {
        viewModelScope.launch {
            // Prénom vide en cours de saisie : on remet le dernier prénom valide
            if (nameDraft.value?.isBlank() == true) nameDraft.value = profileRepository.observeProfile().first().firstName
            profileRepository.setOnboardingCompleted(false)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = pleinMalinApplication().container
                SettingsViewModel(container.profileRepository, container.vehicleRepository)
            }
        }
    }
}
