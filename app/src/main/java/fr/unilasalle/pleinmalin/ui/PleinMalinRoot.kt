package fr.unilasalle.pleinmalin.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.LocalBrandLogos
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingRoute

/**
 * Racine : onboarding tant qu'il n'est pas terminé, puis l'application.
 * Relancer l'onboarding depuis les paramètres remet simplement le drapeau à faux.
 */
@Composable
fun PleinMalinRoot(viewModel: AppViewModel = viewModel(factory = AppViewModel.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val logoUrls by viewModel.logoUrls.collectAsStateWithLifecycle()
    // Les logos sont accessibles à toutes les pastilles d'enseigne de l'app, sans les passer d'écran en écran
    CompositionLocalProvider(LocalBrandLogos provides logoUrls) {
        Root(uiState)
    }
}

@Composable
private fun Root(uiState: AppUiState) {
    AnimatedContent(
        targetState = uiState,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "appRoot"
    ) { state ->
        when (state) {
            AppUiState.Loading -> AppBackground {}
            AppUiState.Onboarding -> OnboardingRoute()
            AppUiState.Ready -> PleinMalinApp()
        }
    }
}
