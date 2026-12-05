package fr.unilasalle.pleinmalin.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import fr.unilasalle.pleinmalin.ui.theme.Background
import fr.unilasalle.pleinmalin.ui.theme.GlassBorder
import fr.unilasalle.pleinmalin.ui.theme.GlassWhite
import fr.unilasalle.pleinmalin.ui.theme.GlassWhiteStrong

/**
 * Contenu flouté par les surfaces "verre" de l'écran (fond, carte...).
 * null = pas de source : les surfaces se rabattent sur un blanc presque opaque.
 */
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

/**
 * Le flou d'arrière-plan (RenderEffect) n'existe qu'à partir d'Android 12.
 * En dessous, le voile de repli de Haze laisse trop voir le contenu situé derrière les surfaces :
 * on n'utilise donc pas Haze et les surfaces prennent un blanc presque opaque.
 */
private val BlurSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * Style "verre dépoli" : on floute ce qui est derrière puis on le voile de blanc.
 * Avant Android 12, ce style n'est pas utilisé : voir [BlurSupported].
 */
private val GlassStyle = HazeBlurStyle {
    blurRadius(24.dp)
    backgroundColor(Background)
    colorEffects(listOf(HazeColorEffect.tint(GlassWhite)))
    noiseFactor(0.04f)
}

/**
 * Fond d'écran capable d'être flouté.
 * [background] (dégradé, carte...) est la source du flou ; [content] est dessiné par-dessus
 * et ses [GlassSurface] floutent ce fond. Les deux sont frères : Haze ne peut pas flouter un parent.
 */
@Composable
fun GlassBackdrop(
    background: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val hazeState = rememberHazeState()
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (BlurSupported) Modifier.hazeSource(hazeState) else Modifier),
            content = background
        )
        CompositionLocalProvider(LocalHazeState provides hazeState) {
            content()
        }
    }
}

/**
 * Surface translucide et arrondie : la brique visuelle de toute l'application.
 * Floute le fond fourni par [GlassBackdrop] ; ailleurs, simple blanc presque opaque.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    elevation: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val hazeState = LocalHazeState.current
    val glass = if (hazeState != null && BlurSupported) {
        Modifier.hazeBlur(input = HazeInput.Sources(hazeState), style = GlassStyle)
    } else {
        Modifier.background(GlassWhiteStrong)
    }
    Column(
        modifier = modifier
            // Ombre très légère et diffuse : la surface "flotte" au-dessus du fond
            .shadow(elevation, shape, ambientColor = ShadowColor, spotColor = ShadowColor)
            .clip(shape)
            .then(glass)
            .border(1.dp, GlassBorder, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}

private val ShadowColor = Color.Black.copy(alpha = 0.12f)
