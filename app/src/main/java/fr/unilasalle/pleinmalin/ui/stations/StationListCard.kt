package fr.unilasalle.pleinmalin.ui.stations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.ui.components.BrandBadge
import fr.unilasalle.pleinmalin.ui.components.StationBrandBadge
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.OpenStatusChip
import fr.unilasalle.pleinmalin.ui.components.StatusChip
import fr.unilasalle.pleinmalin.ui.components.knownBrand
import fr.unilasalle.pleinmalin.ui.components.stationTitle
import fr.unilasalle.pleinmalin.ui.map.components.color
import fr.unilasalle.pleinmalin.ui.theme.BrandRed
import fr.unilasalle.pleinmalin.ui.theme.WarningOrange
import fr.unilasalle.pleinmalin.ui.util.formatDistance
import fr.unilasalle.pleinmalin.ui.util.formatEuros
import fr.unilasalle.pleinmalin.ui.util.formatPricePerLiter
import fr.unilasalle.pleinmalin.ui.util.isOutdated
import fr.unilasalle.pleinmalin.ui.util.openNavigationApp
import fr.unilasalle.pleinmalin.ui.util.relativeTime
import java.time.Instant

/**
 * Carte d'une station dans la liste : enseigne et ville, puis un bandeau avec
 * prix (coloré), coût du plein, distance et bouton d'itinéraire.
 * Toucher la carte ouvre la station sur la carte (fiche détaillée).
 */
@Composable
fun StationListCard(
    item: StationListItem,
    now: Instant,
    isFavoriteBrand: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val station = item.station
    val title = stationTitle(station)
    GlassSurface(modifier = modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        Row(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            StationBrandBadge(station, size = 40.dp)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = listOf(station.address, station.city).filter { it.isNotBlank() }.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (station.isFavorite) {
                Icon(
                    painter = painterResource(R.drawable.ic_favorite),
                    contentDescription = stringResource(R.string.list_favorite),
                    tint = BrandRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        // Bandeau d'informations synthétisées (fond teinté de la couleur du prix)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(item.level.color().copy(alpha = 0.10f))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (item.fuel != null && item.price != null) {
                FuelBadge(item.fuel, size = 34.dp)
                Column(modifier = Modifier.weight(1.3f)) {
                    Text(
                        text = formatPricePerLiter(item.price),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = item.level.color()
                    )
                    station.prices[item.fuel]?.let { price ->
                        Text(
                            text = relativeTime(price.updatedAt, now),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOutdated(price.updatedAt, now)) WarningOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.list_no_vehicle_fuel),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.3f)
                )
            }
            Info(label = stringResource(R.string.list_full_tank), value = item.fullTankCost?.let { formatEuros(it) } ?: "—", modifier = Modifier.weight(1f))
            Info(label = stringResource(R.string.list_distance), value = item.distanceKm?.let { formatDistance(it) } ?: "—", modifier = Modifier.weight(0.9f))
            FilledIconButton(
                onClick = { openNavigationApp(context, station.location, title) },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(painterResource(R.drawable.ic_directions), contentDescription = stringResource(R.string.list_go_there, title))
            }
        }
        if (item.openStatus != OpenStatus.UNKNOWN || isFavoriteBrand) {
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OpenStatusChip(item.openStatus)
                if (isFavoriteBrand) StatusChip(stringResource(R.string.list_favorite_brand), BrandRed)
            }
        }
    }
}

@Composable
private fun Info(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
