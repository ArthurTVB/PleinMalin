package fr.unilasalle.pleinmalin.ui.stations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.GlassIconButton
import fr.unilasalle.pleinmalin.ui.components.InfoBanner
import fr.unilasalle.pleinmalin.ui.components.LoadingCard
import fr.unilasalle.pleinmalin.ui.components.MessageCard
import fr.unilasalle.pleinmalin.ui.components.knownBrand
import fr.unilasalle.pleinmalin.ui.map.MapFilters
import fr.unilasalle.pleinmalin.ui.map.components.FiltersSheet

/**
 * Liste des stations autour de soi : onglets de tri, rayon de recherche, filtres,
 * et une carte synthétique par station. Une colonne sur téléphone, plusieurs sur tablette.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationListScreen(
    uiState: StationListUiState,
    contentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onSortChange: (StationSort) -> Unit,
    onRadiusChange: (Int) -> Unit,
    onFiltersChange: (MapFilters) -> Unit,
    onStationClick: (Long) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val layoutDirection = LocalLayoutDirection.current
    AppBackground(modifier = modifier) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 360.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp + contentPadding.calculateStartPadding(layoutDirection),
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 16.dp + contentPadding.calculateBottomPadding()
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                fullWidth { Header(uiState.filters.activeCount, onFiltersClick = { showFilters = true }) }
                fullWidth { SortTabs(uiState.sort, onSortChange) }
                if (uiState.sort != StationSort.FAVORITES) {
                    fullWidth { RadiusChips(uiState.radiusKm, onRadiusChange) }
                }
                uiState.refreshError?.let { error ->
                    fullWidth {
                        InfoBanner(
                            message = stringResource(if (uiState.stationsLoaded) R.string.home_offline_banner else error),
                            iconRes = R.drawable.ic_cloud_off,
                            actionLabel = stringResource(R.string.retry),
                            onAction = onRefresh
                        )
                    }
                }
                stateMessage(uiState, onRequestPermission, onRefresh, onOpenMap)
                if (uiState.items.isNotEmpty()) {
                    fullWidth {
                        Text(
                            text = pluralStringResource(R.plurals.list_count, uiState.items.size, uiState.items.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(uiState.items, key = { it.station.id }) { item ->
                    StationListCard(
                        item = item,
                        now = uiState.now,
                        isFavoriteBrand = uiState.favoriteBrand != null && item.station.knownBrand == uiState.favoriteBrand,
                        onClick = { onStationClick(item.station.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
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
}

private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

/** Message à la place de la liste selon la situation (permission, chargement, liste vide). */
private fun LazyGridScope.stateMessage(
    uiState: StationListUiState,
    onRequestPermission: () -> Unit,
    onRetry: () -> Unit,
    onOpenMap: () -> Unit
) {
    val favorites = uiState.sort == StationSort.FAVORITES
    fullWidth {
        when {
            uiState.items.isNotEmpty() -> Unit
            favorites && uiState.stationsLoaded -> MessageCard(
                title = stringResource(R.string.list_no_favorites_title),
                message = stringResource(R.string.list_no_favorites_message),
                primaryLabel = stringResource(R.string.home_search_on_map),
                onPrimary = onOpenMap
            )
            !favorites && uiState.locationStatus == LocationStatus.PERMISSION_DENIED -> MessageCard(
                title = stringResource(R.string.home_permission_title),
                message = stringResource(R.string.list_permission_message),
                primaryLabel = stringResource(R.string.onboarding_location_allow),
                onPrimary = onRequestPermission,
                secondaryLabel = stringResource(R.string.home_search_on_map),
                onSecondary = onOpenMap
            )
            !favorites && uiState.locationStatus == LocationStatus.UNAVAILABLE -> MessageCard(
                title = stringResource(R.string.home_location_unavailable_title),
                message = stringResource(R.string.home_location_unavailable_message),
                primaryLabel = stringResource(R.string.retry),
                onPrimary = onRetry
            )
            uiState.stationsLoaded && !uiState.isRefreshing -> MessageCard(
                title = stringResource(R.string.list_empty_title),
                message = stringResource(
                    if (uiState.filters.activeCount > 0) R.string.list_empty_filtered else R.string.list_empty_message,
                    uiState.radiusKm
                )
            )
            uiState.refreshError == null -> LoadingCard(stringResource(R.string.home_loading_stations))
            else -> Unit
        }
    }
}

@Composable
private fun Header(activeFilters: Int, onFiltersClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.list_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f)
        )
        BadgedBox(badge = { if (activeFilters > 0) Badge { Text(activeFilters.toString()) } }) {
            GlassIconButton(
                iconRes = R.drawable.ic_tune,
                contentDescription = stringResource(R.string.map_filters_title),
                onClick = onFiltersClick,
                tint = if (activeFilters > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Onglets "Moins chères / Plus proches / Favoris" (boutons segmentés Material 3). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortTabs(selected: StationSort, onSortChange: (StationSort) -> Unit) {
    val labels = mapOf(
        StationSort.PRICE to R.string.list_sort_price,
        StationSort.DISTANCE to R.string.list_sort_distance,
        StationSort.FAVORITES to R.string.list_sort_favorites
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        StationSort.entries.forEachIndexed { index, sort ->
            SegmentedButton(
                selected = sort == selected,
                onClick = { onSortChange(sort) },
                shape = SegmentedButtonDefaults.itemShape(index, StationSort.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.primary
                ),
                label = { Text(stringResource(labels.getValue(sort)), maxLines = 1) }
            )
        }
    }
}

/** Choix du rayon de recherche autour de la position. */
@Composable
private fun RadiusChips(selected: Int, onRadiusChange: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(UserProfile.RADIUS_CHOICES_KM) { radius ->
            FilterChip(
                selected = radius == selected,
                onClick = { onRadiusChange(radius) },
                label = { Text(stringResource(R.string.value_km, radius)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
