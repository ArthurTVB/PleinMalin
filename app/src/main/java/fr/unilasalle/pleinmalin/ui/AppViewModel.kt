package fr.unilasalle.pleinmalin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.unilasalle.pleinmalin.data.brand.repository.BrandLogoRepository
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Ce que la racine de l'app doit afficher. */
sealed interface AppUiState {
    /** Profil pas encore lu : on n'affiche rien pour éviter un flash de l'onboarding. */
    data object Loading : AppUiState
    data object Onboarding : AppUiState
    data object Ready : AppUiState
}

/**
 * Décide entre onboarding (premier lancement) et application principale,
 * et fournit à toute l'interface les logos d'enseignes connus.
 */
class AppViewModel(
    profileRepository: ProfileRepository,
    brandLogoRepository: BrandLogoRepository
) : ViewModel() {

    val uiState: StateFlow<AppUiState> = profileRepository.observeProfile()
        .map { if (it.onboardingCompleted) AppUiState.Ready else AppUiState.Onboarding }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppUiState.Loading)

    /** Identifiant Wikidata → adresse du logo ; se complète au fil des téléchargements. */
    val logoUrls: StateFlow<Map<String, String>> = brandLogoRepository.observeLogoUrls()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = pleinMalinApplication().container
                AppViewModel(container.profileRepository, container.brandLogoRepository)
            }
        }
    }
}
