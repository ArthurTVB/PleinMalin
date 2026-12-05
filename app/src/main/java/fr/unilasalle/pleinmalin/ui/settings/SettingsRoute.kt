package fr.unilasalle.pleinmalin.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SettingsRoute(
    onBackClick: () -> Unit,
    onManageVehicles: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onFirstNameChange = viewModel::onFirstNameChange,
        onBrandSelect = viewModel::onBrandSelect,
        onRadiusSelect = viewModel::onRadiusSelect,
        onManageVehicles = onManageVehicles,
        onReplayOnboarding = viewModel::onReplayOnboarding,
        modifier = modifier
    )
}
