package fr.unilasalle.pleinmalin.ui.map.station

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.model.DayHours
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.components.BrandBadge
import fr.unilasalle.pleinmalin.ui.components.StationBrandBadge
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.OpenStatusChip
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton
import fr.unilasalle.pleinmalin.ui.components.SecondaryButton
import fr.unilasalle.pleinmalin.ui.components.StatusChip
import fr.unilasalle.pleinmalin.ui.components.fullAddress
import fr.unilasalle.pleinmalin.ui.components.knownBrand
import fr.unilasalle.pleinmalin.ui.components.labelRes
import fr.unilasalle.pleinmalin.ui.components.stationTitle
import fr.unilasalle.pleinmalin.ui.map.SelectedStation
import fr.unilasalle.pleinmalin.ui.theme.ErrorRed
import fr.unilasalle.pleinmalin.ui.theme.PriceTextStyle
import fr.unilasalle.pleinmalin.ui.theme.TextSecondary
import fr.unilasalle.pleinmalin.ui.theme.WarningOrange
import fr.unilasalle.pleinmalin.ui.util.formatDistance
import fr.unilasalle.pleinmalin.ui.util.formatEuros
import fr.unilasalle.pleinmalin.ui.util.formatPricePerLiter
import fr.unilasalle.pleinmalin.ui.util.isOutdated
import fr.unilasalle.pleinmalin.ui.util.openNavigationApp
import fr.unilasalle.pleinmalin.ui.util.relativeTime
import java.time.DayOfWeek
import java.time.Instant
import java.time.format.TextStyle
import java.util.Locale

/** Fiche d'une station, en feuille glissante par-dessus la carte. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationSheet(
    selected: SelectedStation,
    vehicle: Vehicle?,
    now: Instant,
    onToggleFavorite: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        StationDetails(
            selected = selected,
            vehicle = vehicle,
            now = now,
            onToggleFavorite = onToggleFavorite,
            onClose = onDismiss,
            modifier = Modifier.navigationBarsPadding()
        )
    }
}

/**
 * Contenu de la fiche : en-tête, actions (y aller, favori), coûts pour le véhicule,
 * tous les prix, services et horaires.
 */
@Composable
fun StationDetails(
    selected: SelectedStation,
    vehicle: Vehicle?,
    now: Instant,
    onToggleFavorite: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val station = selected.station
    val context = LocalContext.current
    val title = stationTitle(station)
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Header(station, title, onClose)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OpenStatusChip(selected.openStatus)
            if (station.openingHours.automate24h) StatusChip(stringResource(R.string.station_automate), MaterialTheme.colorScheme.primary)
            if (station.isHighway) StatusChip(stringResource(R.string.station_highway), TextSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton(
                text = stringResource(R.string.map_go_there),
                onClick = { openNavigationApp(context, station.location, title) },
                iconRes = R.drawable.ic_directions,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = stringResource(if (station.isFavorite) R.string.map_favorite_remove else R.string.map_favorite_add),
                onClick = { onToggleFavorite(!station.isFavorite) },
                iconRes = if (station.isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border,
                modifier = Modifier.weight(1f)
            )
        }
        CostsCard(selected, vehicle)
        PricesCard(station, now)
        if (station.services.isNotEmpty()) ServicesCard(station.services)
        HoursCard(station)
    }
}

@Composable
private fun Header(station: Station, title: String, onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StationBrandBadge(station, size = 52.dp)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(station.fullAddress(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onClose) {
            Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.close))
        }
    }
}

/** Trajet et coûts calculés pour le véhicule actuel. */
@Composable
private fun CostsCard(selected: SelectedStation, vehicle: Vehicle?) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        CardTitle(stringResource(R.string.map_costs_title))
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            CostItem(
                label = stringResource(R.string.map_cost_distance),
                value = selected.route?.let { formatDistance(it.distanceKm) } ?: "—",
                detail = selected.route?.let { stringResource(R.string.map_cost_duration, it.durationMinutes) }
            )
            CostItem(
                label = stringResource(R.string.map_cost_trip),
                value = selected.tripCost?.let { formatEuros(it) } ?: "—",
                detail = stringResource(R.string.map_cost_trip_detail)
            )
            CostItem(
                label = stringResource(R.string.map_cost_full_tank),
                value = selected.fullTankCost?.let { formatEuros(it) } ?: "—",
                detail = vehicle?.let { stringResource(R.string.value_liters, it.tankCapacityLiters) }
            )
        }
        val hint = when {
            vehicle == null -> stringResource(R.string.map_costs_no_vehicle)
            selected.fuel == null -> stringResource(R.string.map_costs_no_fuel)
            selected.route == null -> stringResource(R.string.map_costs_no_location)
            selected.route.isApproximate -> stringResource(R.string.map_costs_approximate)
            else -> null
        }
        if (selected.fuel != null && selected.pricePerLiter != null) {
            Row(modifier = Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                FuelBadge(selected.fuel, size = 24.dp)
                Text(
                    text = stringResource(R.string.map_costs_based_on, stringResource(selected.fuel.labelRes), formatPricePerLiter(selected.pricePerLiter)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        hint?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = WarningOrange, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun CostItem(label: String, value: String, detail: String?) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = PriceTextStyle.copy(fontSize = PriceTextStyle.fontSize * 0.85f))
        detail?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Tous les carburants : prix, date de mise à jour, ou rupture. */
@Composable
private fun PricesCard(station: Station, now: Instant) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        CardTitle(stringResource(R.string.map_prices_title))
        val fuels = FuelType.entries.filter { it in station.prices || it in station.shortages }
        if (fuels.isEmpty()) {
            Text(stringResource(R.string.map_prices_none), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        }
        fuels.forEachIndexed { index, fuel ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            val price = station.prices[fuel]
            val shortage = fuel in station.shortages
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                FuelBadge(fuel, size = 40.dp)
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(stringResource(fuel.labelRes), style = MaterialTheme.typography.titleSmall)
                    if (price != null && !shortage) {
                        Text(
                            text = relativeTime(price.updatedAt, now),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOutdated(price.updatedAt, now)) WarningOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (shortage) {
                    Text(stringResource(R.string.map_shortage), color = ErrorRed, fontWeight = FontWeight.Bold)
                } else if (price != null) {
                    Text(formatPricePerLiter(price.pricePerLiter), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ServicesCard(services: List<String>) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        CardTitle(stringResource(R.string.map_services_title))
        FlowRow(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            services.forEach { StatusChip(it, MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** Horaires jour par jour (lundi → dimanche). */
@Composable
private fun HoursCard(station: Station) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_schedule), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            CardTitle(stringResource(R.string.map_hours_title), modifier = Modifier.padding(start = 8.dp))
        }
        if (station.openingHours.automate24h) {
            Text(
                text = stringResource(R.string.map_hours_automate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (station.openingHours.days.isEmpty()) {
            Text(stringResource(R.string.map_hours_unknown), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        }
        DayOfWeek.entries.forEach { day ->
            val hours = station.openingHours.days[day] ?: return@forEach
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(
                    text = day.getDisplayName(TextStyle.FULL, Locale.FRANCE).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(dayHoursText(hours), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun dayHoursText(hours: DayHours): String = when {
    hours.closed -> stringResource(R.string.map_hours_closed)
    hours.slots.isEmpty() -> stringResource(R.string.map_hours_not_set)
    else -> hours.slots.joinToString("  ·  ") { "%02d:%02d – %02d:%02d".format(it.open.hour, it.open.minute, it.close.hour, it.close.minute) }
}

@Composable
private fun CardTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = modifier)
}
