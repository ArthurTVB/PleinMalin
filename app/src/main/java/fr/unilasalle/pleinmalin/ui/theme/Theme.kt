package fr.unilasalle.pleinmalin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Palette unique (claire) : blanc dominant, rouge pour les actions principales.
 * Pas de couleurs dynamiques Android 12+ : l'identité visuelle doit rester la même partout.
 */
private val LightColors = lightColorScheme(
    primary = BrandRed,
    onPrimary = Color.White,
    primaryContainer = BrandRedLight,
    onPrimaryContainer = BrandRedDark,
    secondary = TextPrimary,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariant,
    onSecondaryContainer = TextPrimary,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = Background,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceWhite,
    surfaceContainerHigh = SurfaceWhite,
    outline = Outline,
    outlineVariant = Outline,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun PleinMalinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = PleinMalinTypography,
        shapes = PleinMalinShapes,
        content = content
    )
}
