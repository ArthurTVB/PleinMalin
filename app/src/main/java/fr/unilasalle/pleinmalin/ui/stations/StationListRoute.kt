package fr.unilasalle.pleinmalin.ui.stations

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
fun StationListRoute(
    onStationClick: (Long) -> Unit,
    onOpenMap: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: StationListViewModel = viewModel(factory = StationListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants -> viewModel.onLocationPermissionResult(grants.values.any { it }) }

    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }

    StationListScreen(
        uiState = uiState,
        contentPadding = contentPadding,
        onRefresh = viewModel::refresh,
        onSortChange = viewModel::onSortChange,
        onRadiusChange = viewModel::onRadiusChange,
        onFiltersChange = viewModel::onFiltersChange,
        onStationClick = onStationClick,
        onRequestPermission = {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        },
        onOpenMap = onOpenMap,
        modifier = modifier
    )
}
