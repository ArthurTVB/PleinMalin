package fr.unilasalle.pleinmalin.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.fuel.model.FuelFamily
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.theme.colors

/** Nom lisible du carburant (traduisible), distinct du code d'étiquette. */
@get:StringRes
val FuelType.labelRes: Int
    get() = when (this) {
        FuelType.GAZOLE -> R.string.fuel_gazole
        FuelType.SP95 -> R.string.fuel_sp95
        FuelType.SP98 -> R.string.fuel_sp98
        FuelType.E10 -> R.string.fuel_e10
        FuelType.E85 -> R.string.fuel_e85
        FuelType.GPLC -> R.string.fuel_gplc
    }

/**
 * Étiquette carburant façon pompe européenne :
 * rond pour l'essence, carré arrondi pour le gazole, losange pour le gaz.
 */
@Composable
fun FuelBadge(
    fuel: FuelType,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val colors = fuel.colors
    val description = stringResource(fuel.labelRes)
    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        // Le fond porte la forme ; le texte reste droit même pour le losange
        val shapeModifier = when (fuel.family) {
            FuelFamily.PETROL -> Modifier.background(colors.container, CircleShape)
            FuelFamily.DIESEL -> Modifier.background(colors.container, RoundedCornerShape(size / 5))
            FuelFamily.GAS -> Modifier
                .padding(size * 0.15f)
                .rotate(45f)
                .background(colors.container, RoundedCornerShape(size / 8))
        }
        Box(Modifier.fillMaxSize().then(shapeModifier))
        Text(
            // "E5 98" s'affiche sur deux lignes, comme sur les pompes
            text = fuel.euLabel.replace(' ', '\n'),
            color = colors.content,
            fontWeight = FontWeight.Black,
            fontSize = (size.value * if (fuel.euLabel.length > 3) 0.26f else 0.32f).sp,
            lineHeight = (size.value * 0.28f).sp,
            textAlign = TextAlign.Center
        )
    }
}
