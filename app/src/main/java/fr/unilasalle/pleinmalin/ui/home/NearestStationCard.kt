package fr.unilasalle.pleinmalin.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.components.BrandBadge
import fr.unilasalle.pleinmalin.ui.components.StationBrandBadge
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.OpenStatusChip
import fr.unilasalle.pleinmalin.ui.components.fullAddress
import fr.unilasalle.pleinmalin.ui.components.knownBrand
import fr.unilasalle.pleinmalin.ui.components.stationTitle
import fr.unilasalle.pleinmalin.ui.theme.PriceTextStyle
import fr.unilasalle.pleinmalin.ui.theme.WarningOrange
import fr.unilasalle.pleinmalin.ui.util.formatDistance
import fr.unilasalle.pleinmalin.ui.util.formatPricePerLiter
import fr.unilasalle.pleinmalin.ui.util.isOutdated
import fr.unilasalle.pleinmalin.ui.util.relativeTime
import java.time.Instant

/**
 * Tuile "station la plus proche" : enseigne, adresse, distance et durée, ouverture,
 * prix du carburant préféré du véhicule. Toucher la tuile ouvre la station sur la carte.
 */
@Composable
fun NearestStationCard(
    nearest: NearestStation,
    now: Instant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val station = nearest.station
    GlassSurface(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Text(
            text = stringResource(R.string.home_nearest_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier.padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StationBrandBadge(station, size = 48.dp)
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(stationTitle(station), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = station.fullAddress(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = stringResource(R.string.home_open_on_map),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.ic_location), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = nearest.route?.let {
                    stringResource(R.string.home_distance_duration, formatDistance(nearest.distanceKm), it.durationMinutes)
                } ?: formatDistance(nearest.distanceKm),
                style = MaterialTheme.typography.titleSmall
            )
            OpenStatusChip(nearest.openStatus)
        }

        if (nearest.fuel != null && nearest.price != null) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                FuelBadge(fuel = nearest.fuel, size = 40.dp)
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(formatPricePerLiter(nearest.price.pricePerLiter), style = PriceTextStyle)
                    val outdated = isOutdated(nearest.price.updatedAt, now)
                    Text(
                        text = stringResource(R.string.price_updated, relativeTime(nearest.price.updatedAt, now)),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (outdated) WarningOrange else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
