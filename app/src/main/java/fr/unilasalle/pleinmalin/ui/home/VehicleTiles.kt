package fr.unilasalle.pleinmalin.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton
import fr.unilasalle.pleinmalin.ui.theme.PriceTextStyle
import fr.unilasalle.pleinmalin.ui.theme.SuccessGreen
import fr.unilasalle.pleinmalin.ui.util.formatDecimal
import fr.unilasalle.pleinmalin.ui.util.formatEuros

/**
 * Tuiles du véhicule actuel : véhicule, coût d'un plein, économie possible, autonomie, consommation.
 * Deux tuiles par ligne, de même hauteur.
 */
@Composable
fun VehicleTiles(
    vehicle: Vehicle?,
    nearest: NearestStation?,
    onVehicleClick: () -> Unit,
    onAddVehicle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.home_vehicle_section),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (vehicle == null) {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.home_no_vehicle), style = MaterialTheme.typography.bodyMedium)
                PrimaryButton(
                    text = stringResource(R.string.vehicles_add),
                    onClick = onAddVehicle,
                    iconRes = R.drawable.ic_add,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            return@Column
        }
        TileRow {
            Tile(
                label = stringResource(R.string.home_tile_vehicle),
                onClick = onVehicleClick,
                modifier = Modifier.weight(1f)
            ) {
                Text(vehicle.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                    vehicle.fuels.take(3).forEach { FuelBadge(it, size = 28.dp) }
                }
            }
            Tile(label = stringResource(R.string.home_tile_full_tank), modifier = Modifier.weight(1f)) {
                Text(
                    text = nearest?.fullTankCost?.let { formatEuros(it) } ?: "—",
                    style = PriceTextStyle
                )
                Text(
                    text = stringResource(R.string.home_tile_full_tank_detail, vehicle.tankCapacityLiters),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        TileRow {
            Tile(label = stringResource(R.string.home_tile_range), modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.value_km, vehicle.rangeKm), style = PriceTextStyle)
                Text(
                    text = stringResource(R.string.home_tile_consumption, formatDecimal(vehicle.consumptionLitersPer100Km, 1)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Tile(label = stringResource(R.string.home_tile_saving), modifier = Modifier.weight(1f)) {
                val saving = nearest?.savingVsCheapest
                when {
                    // Pas encore de station connue : rien à comparer
                    nearest?.fullTankCost == null -> Text("—", style = PriceTextStyle)
                    saving != null -> {
                        Text(formatEuros(saving), style = PriceTextStyle, color = SuccessGreen)
                        TileDetail(stringResource(R.string.home_tile_saving_detail))
                    }
                    else -> {
                        Text(stringResource(R.string.home_tile_saving_none), style = MaterialTheme.typography.titleMedium)
                        TileDetail(stringResource(R.string.home_tile_saving_none_detail))
                    }
                }
            }
        }
    }
}

@Composable
private fun TileDetail(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Ligne de tuiles de même hauteur (la plus haute impose sa taille). */
@Composable
private fun TileRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun Tile(
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    GlassSurface(modifier = modifier.fillMaxHeight(), onClick = onClick) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.padding(top = 6.dp), horizontalAlignment = Alignment.Start) { content() }
    }
}
