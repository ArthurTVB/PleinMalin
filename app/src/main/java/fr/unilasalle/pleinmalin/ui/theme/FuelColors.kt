package fr.unilasalle.pleinmalin.ui.theme

import androidx.compose.ui.graphics.Color
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType

/** Couleurs d'une étiquette carburant : fond + texte. */
data class FuelColors(val container: Color, val content: Color)

/**
 * Couleurs reprises des étiquettes des pompes françaises :
 * jaune pour le gazole, verts pour les essences, bleus pour l'éthanol et le GPL.
 * C'est un choix d'affichage : il reste dans la couche UI, pas dans l'enum.
 */
val FuelType.colors: FuelColors
    get() = when (this) {
        FuelType.GAZOLE -> FuelColors(Color(0xFFF6D20F), Color(0xFF1A1A1A))
        FuelType.SP95 -> FuelColors(Color(0xFF0B6A35), Color.White)
        FuelType.SP98 -> FuelColors(Color(0xFF12873F), Color.White)
        FuelType.E10 -> FuelColors(Color(0xFF3DB34A), Color.White)
        FuelType.E85 -> FuelColors(Color(0xFF1AA0DA), Color.White)
        FuelType.GPLC -> FuelColors(Color(0xFF1D4F9A), Color.White)
    }
