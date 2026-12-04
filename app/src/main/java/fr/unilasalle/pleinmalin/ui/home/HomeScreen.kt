package fr.unilasalle.pleinmalin.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.GlassIconButton
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.InfoBanner
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton
import fr.unilasalle.pleinmalin.ui.components.SecondaryButton

/** Largeur à partir de laquelle l'accueil passe sur deux colonnes (tablette). */
private val TwoColumnsMinWidth = 840.dp

/**
 * Accueil : salutation, station la plus proche, prix autour de soi et tuiles du véhicule.
 * Tirer vers le bas relance la localisation et le téléchargement des prix.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onRetryLocation: () -> Unit,
    onRequestPermission: () -> Unit,
    onSettingsClick: () -> Unit,
    onStationClick: (Long) -> Unit,
    onOpenMap: () -> Unit,
    onVehicleClick: () -> Unit,
    onAddVehicle: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    AppBackground(modifier = modifier) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val twoColumns = maxWidth >= TwoColumnsMinWidth
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(contentPadding)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = if (twoColumns) 1100.dp else 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Header(firstName = uiState.firstName, onSettingsClick = onSettingsClick)
                        uiState.refreshError?.let { error ->
                            InfoBanner(
                                message = stringResource(
                                    if (uiState.stationsLoaded) R.string.home_offline_banner else error
                                ),
                                iconRes = R.drawable.ic_cloud_off,
                                actionLabel = stringResource(R.string.retry),
                                onAction = onRefresh
                            )
                        }
                        if (twoColumns) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    StationsSection(uiState, onRetryLocation, onRequestPermission, onStationClick, onOpenMap)
                                }
                                Column(Modifier.weight(1f)) {
                                    VehicleTiles(uiState.vehicle, uiState.nearest, onVehicleClick, onAddVehicle)
                                }
                            }
                        } else {
                            StationsSection(uiState, onRetryLocation, onRequestPermission, onStationClick, onOpenMap)
                            VehicleTiles(uiState.vehicle, uiState.nearest, onVehicleClick, onAddVehicle)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(firstName: String, onSettingsClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (firstName.isBlank()) stringResource(R.string.home_greeting_anonymous)
                else stringResource(R.string.home_greeting, firstName),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        GlassIconButton(
            iconRes = R.drawable.ic_settings,
            contentDescription = stringResource(R.string.settings_title),
            onClick = onSettingsClick
        )
    }
}

/** Partie "stations" de l'accueil, selon l'état de la localisation et du chargement. */
@Composable
private fun ColumnScope.StationsSection(
    uiState: HomeUiState,
    onRetryLocation: () -> Unit,
    onRequestPermission: () -> Unit,
    onStationClick: (Long) -> Unit,
    onOpenMap: () -> Unit
) {
    when (uiState.locationStatus) {
        LocationStatus.LOADING -> LoadingCard(stringResource(R.string.home_locating))
        LocationStatus.PERMISSION_DENIED -> MessageCard(
            title = stringResource(R.string.home_permission_title),
            message = stringResource(R.string.home_permission_message),
            primaryLabel = stringResource(R.string.onboarding_location_allow),
            onPrimary = onRequestPermission,
            secondaryLabel = stringResource(R.string.home_search_on_map),
            onSecondary = onOpenMap
        )
        LocationStatus.UNAVAILABLE -> MessageCard(
            title = stringResource(R.string.home_location_unavailable_title),
            message = stringResource(R.string.home_location_unavailable_message),
            primaryLabel = stringResource(R.string.retry),
            onPrimary = onRetryLocation,
            secondaryLabel = stringResource(R.string.home_search_on_map),
            onSecondary = onOpenMap
        )
        LocationStatus.AVAILABLE -> when {
            uiState.nearest != null -> {
                NearestStationCard(
                    nearest = uiState.nearest,
                    now = uiState.now,
                    onClick = { onStationClick(uiState.nearest.station.id) }
                )
                FuelPricesCard(uiState.priceSummaries, uiState.radiusKm, onStationClick)
            }
            uiState.noStationNearby -> MessageCard(
                title = stringResource(R.string.home_no_station_title),
                message = stringResource(R.string.home_no_station_message, uiState.radiusKm),
                primaryLabel = stringResource(R.string.home_search_on_map),
                onPrimary = onOpenMap
            )
            // Pas encore de données : premier téléchargement en cours
            uiState.refreshError == null -> LoadingCard(stringResource(R.string.home_loading_stations))
            else -> Unit   // échec sans cache : le bandeau d'erreur suffit
        }
    }
}

@Composable
private fun LoadingCard(message: String) {
    GlassSurface(modifier = Modifier.fillMaxWidth().height(160.dp)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
            Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun MessageCard(
    title: String,
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: () -> Unit = {}
) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        // FlowRow : les boutons passent à la ligne s'ils ne tiennent pas côte à côte
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton(text = primaryLabel, onClick = onPrimary)
            if (secondaryLabel != null) SecondaryButton(text = secondaryLabel, onClick = onSecondary)
        }
    }
}
