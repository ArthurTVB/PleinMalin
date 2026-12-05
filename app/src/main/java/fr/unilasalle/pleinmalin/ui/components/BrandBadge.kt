package fr.unilasalle.pleinmalin.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.ui.theme.UnknownBrandBadgeStyle
import fr.unilasalle.pleinmalin.ui.theme.badgeStyle

/**
 * Logos connus : identifiant Wikidata de la marque → adresse de l'image.
 * Fourni une fois à la racine de l'app (PleinMalinRoot) ; vide dans les aperçus et les tests.
 */
val LocalBrandLogos = staticCompositionLocalOf<Map<String, String>> { emptyMap() }

/**
 * Pastille d'enseigne : le vrai logo dans un cercle blanc quand il est connu et chargé,
 * sinon le sigle sur la couleur de la marque, sinon une pompe (enseigne inconnue).
 * @param wikidataId identifiant de la marque donné par OpenStreetMap (utilisé si [brand] est null)
 * @param wideLogo logo dans une pastille arrondie plus large que haute (marqueurs de carte) :
 *   les logotypes en longueur (TotalEnergies, E.Leclerc) restent lisibles en petit
 */
@Composable
fun BrandBadge(
    brand: KnownBrand?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    wikidataId: String? = null,
    wideLogo: Boolean = false
) {
    // Pour une grande enseigne, son identifiant vérifié prime sur celui saisi dans OpenStreetMap
    val logoId = brand?.wikidataId ?: wikidataId
    val logoUrl = logoId?.let { LocalBrandLogos.current[it] }
    if (logoUrl == null) {
        FallbackBadge(brand, modifier, size)
        return
    }
    val painter = rememberAsyncImagePainter(logoUrl)
    val state by painter.state.collectAsState()
    if (state is AsyncImagePainter.State.Success) {
        val shape = if (wideLogo) RoundedCornerShape(size / 2) else CircleShape
        Box(
            modifier = modifier
                .size(width = if (wideLogo) size * WIDE_LOGO_RATIO else size, height = size)
                .clip(shape)
                .background(Color.White)
                .border(1.dp, MaterialTheme.colorScheme.outline, shape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painter,
                contentDescription = null,   // le nom de l'enseigne est toujours écrit à côté
                contentScale = ContentScale.Fit,
                // Marge réduite : les logos en longueur (TotalEnergies, E.Leclerc) restent lisibles
                modifier = Modifier.fillMaxSize().padding(horizontal = size * 0.12f, vertical = size * 0.06f)
            )
        }
    } else {
        // Chargement en cours ou image indisponible : la pastille de couleur reste lisible
        FallbackBadge(brand, modifier, size)
    }
}

/** Pastille de l'enseigne d'une station (enseigne reconnue ou simple identifiant Wikidata). */
@Composable
fun StationBrandBadge(station: Station, modifier: Modifier = Modifier, size: Dp = 40.dp, wideLogo: Boolean = true) {
    BrandBadge(
        brand = station.knownBrand,
        modifier = modifier,
        size = size,
        wikidataId = station.brand?.wikidataId,
        wideLogo = wideLogo
    )
}

/** Largeur / hauteur de la pastille "logo large". */
private const val WIDE_LOGO_RATIO = 1.9f

@Composable
private fun FallbackBadge(brand: KnownBrand?, modifier: Modifier, size: Dp) {
    val style = brand?.badgeStyle ?: UnknownBrandBadgeStyle
    Box(
        modifier = modifier
            .size(size)
            .background(style.container, CircleShape)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (brand == null) {
            Icon(
                painter = painterResource(R.drawable.ic_fuel),
                contentDescription = null,
                tint = style.content,
                modifier = Modifier.padding(size / 4)
            )
        } else {
            Text(
                text = style.label,
                color = style.content,
                fontWeight = FontWeight.Black,
                fontSize = (size.value * if (style.label.length > 2) 0.3f else 0.38f).sp
            )
        }
    }
}
