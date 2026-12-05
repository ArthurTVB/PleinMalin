package fr.unilasalle.pleinmalin.ui.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.components.MessageCard
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.geocoding.model.City
import fr.unilasalle.pleinmalin.ui.components.GlassBackdrop
import fr.unilasalle.pleinmalin.ui.components.GlassIconButton
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton
import fr.unilasalle.pleinmalin.ui.components.knownBrand
import fr.unilasalle.pleinmalin.ui.map.components.ClusterBubble
import fr.unilasalle.pleinmalin.ui.map.components.FiltersSheet
import fr.unilasalle.pleinmalin.ui.map.components.MapSearchBar
import fr.unilasalle.pleinmalin.ui.map.components.StationPriceMarker
import fr.unilasalle.pleinmalin.ui.map.components.UserLocationDot
import fr.unilasalle.pleinmalin.ui.map.station.StationSheet
import fr.unilasalle.pleinmalin.ui.theme.Background
import org.maplibre.compose.map.AndroidRenderMode
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MapUiOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include
import org.maplibre.spatialk.geojson.Position

/** Style de carte OpenFreeMap "Positron" : très clair, il laisse ressortir les prix et le rouge. */
const val MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/positron"

/** GeoPoint (latitude, longitude) → Position MapLibre (longitude, latitude : ordre GeoJSON). */
fun GeoPoint.toPosition() = Position(longitude, latitude)

/**
 * Carte des stations : la carte MapLibre est la source du flou, les commandes en verre flottent dessus.
 * Les marqueurs sont des composables posés aux coordonnées des stations (placedAt).
 */
@Composable
fun MapScreen(
    uiState: MapUiState,
    mapState: MapState,
    contentPadding: PaddingValues,
    onMarkerClick: (Long) -> Unit,
    onClusterClick: (MapMarker.ClusterMarker) -> Unit,
    onSearchAreaClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCitySelected: (City) -> Unit,
    onSearchClear: () -> Unit,
    onFiltersChange: (MapFilters) -> Unit,
    onFavoritesOnlyToggle: () -> Unit,
    onRecenterClick: () -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onStationDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    mapSupported: Boolean = rememberMapSupported()
) {
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val layoutDirection = LocalLayoutDirection.current
    // Zone "utile" de la carte : sans la barre de navigation (bas ou gauche)
    val mapInsets = remember(contentPadding, layoutDirection) {
        PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding()
        )
    }
    val selectedId = uiState.selected?.station?.id

    GlassBackdrop(
        modifier = modifier,
        background = {
            if (!mapSupported) {
                MapUnsupported(Modifier.padding(mapInsets))
                return@GlassBackdrop
            }
            MaplibreMap(
                modifier = Modifier.fillMaxSize(),
                state = mapState,
                viewportInsets = mapInsets,
                // TextureView : la carte peut être floutée sous les commandes en verre
                uiOptions = MapUiOptions(MapUiOptions.Standard) {
                    renderMode = AndroidRenderMode.Texture
                    loadColor = Background
                }
            ) {
                uiState.userLocation?.let { UserLocationDot(Modifier.placedAt(it.toPosition())) }
                uiState.markers.forEach { marker ->
                    key(marker.key) {
                        when (marker) {
                            is MapMarker.StationMarker -> StationPriceMarker(
                                item = marker.item,
                                selected = marker.item.station.id == selectedId,
                                isFavoriteBrand = uiState.favoriteBrand != null && marker.item.station.knownBrand == uiState.favoriteBrand,
                                onClick = { onMarkerClick(marker.item.station.id) },
                                modifier = Modifier.placedAt(marker.position.toPosition(), Alignment.BottomCenter)
                            )
                            is MapMarker.ClusterMarker -> ClusterBubble(
                                cluster = marker,
                                onClick = { onClusterClick(marker) },
                                modifier = Modifier.placedAt(marker.position.toPosition())
                            )
                        }
                    }
                }
                // Logo et crédits OpenStreetMap / OpenFreeMap : exigés par la licence des données
                include(MapOverlay.AttributionOnly)
            }
        }
    ) {
        MapControls(
            uiState = uiState,
            contentPadding = mapInsets,
            onSearchAreaClick = onSearchAreaClick,
            onQueryChange = onQueryChange,
            onCitySelected = onCitySelected,
            onSearchClear = onSearchClear,
            onFiltersClick = { showFilters = true },
            onFavoritesOnlyToggle = onFavoritesOnlyToggle,
            onRecenterClick = onRecenterClick
        )
    }

    if (showFilters) {
        FiltersSheet(
            filters = uiState.filters,
            onApply = {
                onFiltersChange(it)
                showFilters = false
            },
            onDismiss = { showFilters = false }
        )
    }
    uiState.selected?.let { selected ->
        StationSheet(
            selected = selected,
            vehicle = uiState.vehicle,
            now = uiState.now,
            onToggleFavorite = { favorite -> onToggleFavorite(selected.station.id, favorite) },
            onDismiss = onStationDismiss
        )
    }
}

/** Commandes flottantes : recherche + filtres en haut, boutons ronds à droite, état du chargement. */
@Composable
private fun MapControls(
    uiState: MapUiState,
    contentPadding: PaddingValues,
    onSearchAreaClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCitySelected: (City) -> Unit,
    onSearchClear: () -> Unit,
    onFiltersClick: () -> Unit,
    onFavoritesOnlyToggle: () -> Unit,
    onRecenterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(contentPadding)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 560.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MapSearchBar(
                    state = uiState.search,
                    onQueryChange = onQueryChange,
                    onCitySelected = onCitySelected,
                    onClear = onSearchClear,
                    modifier = Modifier.weight(1f)
                )
                BadgedBox(badge = {
                    if (uiState.filters.activeCount > 0) Badge { Text(uiState.filters.activeCount.toString()) }
                }) {
                    GlassIconButton(
                        iconRes = R.drawable.ic_tune,
                        contentDescription = stringResource(R.string.map_filters_title),
                        onClick = onFiltersClick,
                        tint = if (uiState.filters.activeCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            // Un seul message à la fois, par ordre de priorité
            AnimatedVisibility(
                visible = uiState.search.suggestions.isEmpty(),
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                when {
                    uiState.isLoading -> InfoPill(stringResource(R.string.map_loading), showProgress = true)
                    uiState.zoomTooLow -> InfoPill(stringResource(R.string.map_zoom_in))
                    uiState.showSearchAreaButton -> PrimaryButton(
                        text = stringResource(R.string.map_search_area),
                        onClick = onSearchAreaClick,
                        iconRes = R.drawable.ic_refresh
                    )
                    uiState.favoritesOnly && uiState.markers.isEmpty() -> InfoPill(stringResource(R.string.map_no_favorites))
                    else -> Unit
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconButton(
                iconRes = if (uiState.favoritesOnly) R.drawable.ic_favorite else R.drawable.ic_favorite_border,
                contentDescription = stringResource(if (uiState.favoritesOnly) R.string.map_show_all else R.string.map_show_favorites),
                onClick = onFavoritesOnlyToggle,
                tint = MaterialTheme.colorScheme.primary,
                size = 52.dp
            )
            GlassIconButton(
                iconRes = R.drawable.ic_my_location,
                contentDescription = stringResource(R.string.map_recenter),
                onClick = onRecenterClick,
                tint = MaterialTheme.colorScheme.primary,
                size = 52.dp
            )
        }
    }
}

@Composable
private fun InfoPill(text: String, showProgress: Boolean = false) {
    GlassSurface(shape = CircleShape, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (showProgress) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Remplace la carte quand l'appareil ne peut pas l'afficher (OpenGL ES 3.0 absent). */
@Composable
private fun MapUnsupported(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        MessageCard(
            title = stringResource(R.string.map_unsupported_title),
            message = stringResource(R.string.map_unsupported_message)
        )
    }
}
