package fr.unilasalle.pleinmalin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.ui.theme.Background
import fr.unilasalle.pleinmalin.ui.theme.BrandRed
import fr.unilasalle.pleinmalin.ui.theme.BrandRedLight

/**
 * Fond commun des écrans sans carte : dégradé blanc avec deux halos rouges très doux.
 * Les halos donnent de la matière au flou des surfaces "verre" posées dessus.
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    GlassBackdrop(
        modifier = modifier,
        background = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(BrandRedLight, Background, Background)))
            )
            Halo(Alignment.TopEnd, offsetX = 80, offsetY = -60)
            Halo(Alignment.CenterStart, offsetX = -120, offsetY = 40)
        },
        content = content
    )
}

@Composable
private fun BoxScope.Halo(alignment: Alignment, offsetX: Int, offsetY: Int) {
    Box(
        modifier = Modifier
            .align(alignment)
            .offset(offsetX.dp, offsetY.dp)
            .size(260.dp)
            .background(
                Brush.radialGradient(listOf(BrandRed.copy(alpha = 0.22f), BrandRed.copy(alpha = 0f))),
                CircleShape
            )
    )
}
