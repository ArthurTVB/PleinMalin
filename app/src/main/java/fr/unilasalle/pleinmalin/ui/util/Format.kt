package fr.unilasalle.pleinmalin.ui.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Nombre décimal au format français (virgule) : l'application n'existe qu'en français,
 * on évite ainsi un mélange "Consommation : 6.0" sur un téléphone réglé en anglais.
 */
fun formatDecimal(value: Double, decimals: Int, locale: Locale = Locale.FRANCE): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
    }.format(value)
