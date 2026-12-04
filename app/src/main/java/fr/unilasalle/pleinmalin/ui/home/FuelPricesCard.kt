package fr.unilasalle.pleinmalin.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.stationTitle
import fr.unilasalle.pleinmalin.ui.theme.SuccessGreen
import fr.unilasalle.pleinmalin.ui.util.formatPricePerLiter

/**
 * Tuile des prix autour de soi : pour chaque carburant du véhicule,
 * le moins cher (avec sa station) et la moyenne du rayon.
 */
@Composable
fun FuelPricesCard(
    summaries: List<FuelPriceSummary>,
    radiusKm: Int,
    onStationClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_prices_title, radiusKm),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        if (summaries.isEmpty()) {
            Text(
                text = stringResource(R.string.home_prices_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Column(modifier = Modifier.padding(top = 4.dp)) {
            summaries.forEach { summary ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onStationClick(summary.cheapestStation.id) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FuelBadge(fuel = summary.fuel, size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatPricePerLiter(summary.cheapestPrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                        Text(
                            text = stringResource(R.string.home_prices_cheapest_at, stationTitle(summary.cheapestStation), summary.cheapestStation.city),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatPricePerLiter(summary.averagePrice), style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = stringResource(R.string.home_prices_average, summary.stationCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
