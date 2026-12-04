package fr.unilasalle.pleinmalin.ui.map

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

/** Vue de départ : la France entière, avant de connaître la position de l'utilisateur. */
private val FRANCE = CameraPosition(center = Position(2.35, 46.6), zoom = 5.0)

@Composable
fun MapRoute(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = viewModel(factory = MapViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // État de la carte (caméra...) conservé lors d'une rotation ou d'un changement d'onglet
    val mapState = rememberMapState(baseStyle = BaseStyle.Uri(MAP_STYLE_URL), initialCameraPosition = FRANCE)
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants -> viewModel.onLocationPermissionResult(grants.values.any { it }) }

    // La carte signale chaque arrêt sur une nouvelle zone (pas pendant le déplacement)
    LaunchedEffect(mapState) {
        snapshotFlow { mapState.viewport.takeIf { !mapState.isCameraMoving } }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { viewport ->
                val bounds = viewport.visibleBounds
                viewModel.onViewportChanged(
                    MapViewport(
                        bounds = GeoBounds(
                            south = minOf(bounds.south, bounds.north),
                            west = minOf(bounds.west, bounds.east),
                            north = maxOf(bounds.south, bounds.north),
                            east = maxOf(bounds.west, bounds.east)
                        ),
                        zoom = viewport.cameraPosition.zoom
                    )
                )
            }
    }

    // Actions ponctuelles demandées par le ViewModel
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is MapEvent.MoveCamera -> launch {
                    mapState.animateCamera(CameraUpdate(center = event.target.toPosition(), zoom = event.zoom))
                }
                MapEvent.RequestLocationPermission -> permissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
                is MapEvent.ShowMessage -> Toast.makeText(context, event.messageRes, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Erreur de téléchargement : affichée une fois en Toast
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.onErrorShown()
        }
    }

    MapScreen(
        uiState = uiState,
        mapState = mapState,
        contentPadding = contentPadding,
        onMarkerClick = viewModel::onMarkerClick,
        onClusterClick = viewModel::onClusterClick,
        onSearchAreaClick = viewModel::onSearchAreaClick,
        onQueryChange = viewModel::onQueryChange,
        onCitySelected = viewModel::onCitySelected,
        onSearchClear = viewModel::onSearchClear,
        onFiltersChange = viewModel::onFiltersChange,
        onFavoritesOnlyToggle = viewModel::onFavoritesOnlyToggle,
        onRecenterClick = viewModel::onRecenterClick,
        onToggleFavorite = viewModel::onToggleFavorite,
        onStationDismiss = viewModel::onStationDismiss,
        modifier = modifier
    )
}
