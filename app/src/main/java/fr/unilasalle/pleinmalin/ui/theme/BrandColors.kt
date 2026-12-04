package fr.unilasalle.pleinmalin.ui.theme

import androidx.compose.ui.graphics.Color
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand

/**
 * Pastille d'enseigne : couleur dominante de la marque + court sigle.
 * Sert de logo de repli quand l'image officielle n'est pas disponible.
 */
data class BrandBadgeStyle(val container: Color, val content: Color, val label: String)

val KnownBrand.badgeStyle: BrandBadgeStyle
    get() = when (this) {
        KnownBrand.TOTALENERGIES -> BrandBadgeStyle(Color(0xFFED0000), Color.White, "TE")
        KnownBrand.LECLERC -> BrandBadgeStyle(Color(0xFF0066B3), Color.White, "E.L")
        KnownBrand.INTERMARCHE -> BrandBadgeStyle(Color(0xFFE2001A), Color.White, "IM")
        KnownBrand.CARREFOUR -> BrandBadgeStyle(Color(0xFF004E9F), Color.White, "C")
        KnownBrand.AUCHAN -> BrandBadgeStyle(Color(0xFFE30613), Color.White, "A")
        KnownBrand.SYSTEME_U -> BrandBadgeStyle(Color(0xFF1D428A), Color.White, "U")
        KnownBrand.ESSO -> BrandBadgeStyle(Color(0xFF0047BA), Color.White, "E")
        KnownBrand.BP -> BrandBadgeStyle(Color(0xFF009B3A), Color(0xFFFFE600), "bp")
        KnownBrand.SHELL -> BrandBadgeStyle(Color(0xFFFBCE07), Color(0xFFDD1D21), "S")
        KnownBrand.AVIA -> BrandBadgeStyle(Color(0xFFE2001A), Color.White, "AV")
        KnownBrand.ENI -> BrandBadgeStyle(Color(0xFFFFD200), Color(0xFF1A1A1A), "eni")
        KnownBrand.CASINO -> BrandBadgeStyle(Color(0xFF00A94F), Color.White, "CA")
        KnownBrand.DYNEFF -> BrandBadgeStyle(Color(0xFFE30613), Color.White, "D")
        KnownBrand.NETTO -> BrandBadgeStyle(Color(0xFFFFE500), Color(0xFF1A1A1A), "N")
        KnownBrand.ELAN -> BrandBadgeStyle(Color(0xFF00843D), Color.White, "EL")
    }

/** Enseigne inconnue ou indépendante. */
val UnknownBrandBadgeStyle = BrandBadgeStyle(Color(0xFF8E8E93), Color.White, "")
