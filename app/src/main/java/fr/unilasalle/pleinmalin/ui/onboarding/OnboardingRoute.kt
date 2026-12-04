package fr.unilasalle.pleinmalin.ui.onboarding

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun OnboardingRoute(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = viewModel(factory = OnboardingViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Bouton retour du téléphone : page précédente (sur la 1re page, comportement normal : quitter)
    BackHandler(enabled = !uiState.isFirstStep, onBack = viewModel::onBack)

    // Demande de permission système : l'onboarding se termine quelle que soit la réponse
    // (sans position, l'app proposera la recherche par ville)
    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { viewModel.finish() }

    OnboardingScreen(
        uiState = uiState,
        onNext = viewModel::onNext,
        onBack = viewModel::onBack,
        onFirstNameChange = viewModel::onFirstNameChange,
        onVehicleNameChange = viewModel::onVehicleNameChange,
        onFuelToggle = viewModel::onFuelToggle,
        onTankChange = viewModel::onTankChange,
        onConsumptionChange = viewModel::onConsumptionChange,
        onBrandSelect = viewModel::onBrandSelect,
        onAllowLocation = {
            locationPermission.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        },
        onSkipLocation = viewModel::finish,
        modifier = modifier
    )
}
