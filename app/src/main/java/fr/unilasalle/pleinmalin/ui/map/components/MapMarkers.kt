package fr.unilasalle.pleinmalin.ui.map.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.components.BrandBadge
import fr.unilasalle.pleinmalin.ui.components.StationBrandBadge
import fr.unilasalle.pleinmalin.ui.components.knownBrand
import fr.unilasalle.pleinmalin.ui.components.stationTitle
import fr.unilasalle.pleinmalin.ui.map.MapMarker
import fr.unilasalle.pleinmalin.ui.map.PriceLevel
import fr.unilasalle.pleinmalin.ui.map.PricedStation
import fr.unilasalle.pleinmalin.ui.theme.BrandRed
import fr.unilasalle.pleinmalin.ui.theme.ErrorRed
import fr.unilasalle.pleinmalin.ui.theme.SuccessGreen
import fr.unilasalle.pleinmalin.ui.theme.TextSecondary
import fr.unilasalle.pleinmalin.ui.theme.WarningOrange
import fr.unilasalle.pleinmalin.ui.util.formatDecimal

/** Couleur du prix selon sa position parmi les prix affichés. */
fun PriceLevel.color(): Color = when (this) {
    PriceLevel.LOW -> SuccessGreen
    PriceLevel.MEDIUM -> WarningOrange
    PriceLevel.HIGH -> ErrorRed
    PriceLevel.UNKNOWN -> TextSecondary
}

/** Pointe sous la bulle : indique l'emplacement exact de la station. */
private val PointerShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width / 2, size.height)
    close()
}

/**
 * Marqueur d'une station : pastille d'enseigne + prix coloré, dans une bulle blanche.
 * Grossit et prend une bordure rouge quand la station est sélectionnée.
 */
@Composable
fun StationPriceMarker(
    item: PricedStation,
    selected: Boolean,
    isFavoriteBrand: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (selected) 1.15f else 1f, label = "markerScale")
    val title = stationTitle(item.station)
    val description = item.price?.let { stringResource(R.string.map_marker_description, title, formatDecimal(it, 3)) } ?: title
    Column(
        modifier = modifier
            .scale(scale)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .shadow(4.dp, CircleShape)
                .background(Color.White, CircleShape)
                // Sélection ou enseigne favorite : bordure rouge pour ressortir parmi les autres
                .border(
                    width = if (selected || isFavoriteBrand) 2.dp else 1.dp,
                    color = if (selected || isFavoriteBrand) BrandRed else item.level.color().copy(alpha = 0.6f),
                    shape = CircleShape
                )
                .clickable(onClick = onClick)
                .padding(start = 3.dp, end = if (item.price != null) 8.dp else 3.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StationBrandBadge(item.station, size = 24.dp, wideLogo = true)
            item.price?.let { price ->
                Text(
                    text = formatDecimal(price, 3),
                    color = item.level.color(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            if (item.station.isFavorite) {
                Icon(
                    painter = painterResource(R.drawable.ic_favorite),
                    contentDescription = null,
                    tint = BrandRed,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        Box(
            Modifier
                .size(width = 10.dp, height = 6.dp)
                .background(if (selected) BrandRed else Color.White, PointerShape)
        )
    }
}

/** Groupe de stations : nombre et meilleur prix ; toucher zoome dessus. */
@Composable
fun ClusterBubble(
    cluster: MapMarker.ClusterMarker,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.map_cluster_description, cluster.count)
    Column(
        modifier = modifier
            .shadow(6.dp, CircleShape)
            .background(Color.White, CircleShape)
            .border(2.dp, BrandRed, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(cluster.count.toString(), color = BrandRed, fontWeight = FontWeight.Black, fontSize = 15.sp)
        cluster.minPrice?.let {
            Text(
                text = stringResource(R.string.map_cluster_from, formatDecimal(it, 3)),
                color = SuccessGreen,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            )
        }
    }
}

/** Position de l'utilisateur : point bleu cerclé de blanc avec un halo. */
@Composable
fun UserLocationDot(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.map_your_position)
    Box(
        modifier = modifier
            .size(28.dp)
            .background(UserBlue.copy(alpha = 0.2f), CircleShape)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(14.dp)
                .shadow(2.dp, CircleShape)
                .background(UserBlue, CircleShape)
                .border(2.dp, Color.White, CircleShape)
        )
    }
}

private val UserBlue = Color(0xFF1A73E8)
