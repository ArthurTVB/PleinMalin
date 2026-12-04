package fr.unilasalle.pleinmalin.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Default = Typography()

/** Typographie Material 3 avec des titres plus marqués et des prix bien lisibles. */
val PleinMalinTypography = Typography(
    displaySmall = Default.displaySmall.copy(fontWeight = FontWeight.Bold),
    headlineLarge = Default.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = Default.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = Default.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = Default.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Default.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Default.labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

/** Style dédié aux prix (ex. 1,849 €) : chiffres à largeur fixe pour qu'ils s'alignent. */
val PriceTextStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    fontFeatureSettings = "tnum"
)
