package fr.unilasalle.pleinmalin.ui.theme

import androidx.compose.ui.graphics.Color

// --- Identité PleinMalin : blanc dominant, touches de rouge ---
val BrandRed = Color(0xFFE30613)
val BrandRedDark = Color(0xFFB0000E)
val BrandRedLight = Color(0xFFFFE3E4)

// --- Neutres ---
val Background = Color(0xFFF5F5F7)   // gris très clair : fait ressortir les cartes blanches
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceVariant = Color(0xFFF0F0F3)
val TextPrimary = Color(0xFF1C1C1E)
val TextSecondary = Color(0xFF6E6E73)
val Outline = Color(0xFFD9D9DE)

// --- États ---
val SuccessGreen = Color(0xFF1E9E4A)   // station ouverte, prix bas
val WarningOrange = Color(0xFFF29100)  // prix ancien
val ErrorRed = Color(0xFFC62828)

// --- Effet verre : blanc translucide + liseré clair ---
val GlassWhite = Color(0xB3FFFFFF)        // 70 % d'opacité
val GlassWhiteStrong = Color(0xF5FFFFFF)  // 96 % : repli quand le flou n'est pas disponible (avant Android 12)
val GlassBorder = Color(0x99FFFFFF)
