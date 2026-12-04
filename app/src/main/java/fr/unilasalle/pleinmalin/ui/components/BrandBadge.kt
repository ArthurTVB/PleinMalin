package fr.unilasalle.pleinmalin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.ui.theme.UnknownBrandBadgeStyle
import fr.unilasalle.pleinmalin.ui.theme.badgeStyle

/** Pastille ronde d'enseigne (sigle sur la couleur de la marque, pompe si inconnue). */
@Composable
fun BrandBadge(
    brand: KnownBrand?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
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
