package fr.unilasalle.pleinmalin.ui.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeRoute(
    onSettingsClick: () -> Unit,
    onStationClick: (Long) -> Unit,
    onOpenMap: () -> Unit,
    onVehicleClick: () -> Unit,
    onAddVehicle: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants -> viewModel.onLocationPermissionResult(grants.values.any { it }) }

    // Au retour sur l'écran (ex. depuis les réglages Android), on revérifie la permission
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }

    HomeScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onRetryLocation = viewModel::locate,
        onRequestPermission = {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        },
        onSettingsClick = onSettingsClick,
        onStationClick = onStationClick,
        onOpenMap = onOpenMap,
        onVehicleClick = onVehicleClick,
        onAddVehicle = onAddVehicle,
        contentPadding = contentPadding,
        modifier = modifier
    )
}
