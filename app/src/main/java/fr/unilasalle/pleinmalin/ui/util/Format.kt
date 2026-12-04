package fr.unilasalle.pleinmalin.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import fr.unilasalle.pleinmalin.R
import java.text.NumberFormat
import java.time.Duration
import java.time.Instant
import java.util.Locale

/**
 * Formats numériques en français (virgule) : l'application n'existe qu'en français,
 * on évite ainsi un mélange "Consommation : 6.0" sur un téléphone réglé en anglais.
 */
private val FRENCH = Locale.FRANCE

fun formatDecimal(value: Double, decimals: Int, locale: Locale = FRENCH): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
    }.format(value)

/** Prix au litre, au millième comme sur les totems : "1,849 €". */
fun formatPricePerLiter(value: Double): String = "${formatDecimal(value, 3)} €"

/** Montant en euros : "97,45 €". */
fun formatEuros(value: Double): String = "${formatDecimal(value, 2)} €"

/** Distance lisible : "850 m" sous 1 km, sinon "1,3 km" (ou "12 km" au-delà de 10 km). */
fun formatDistance(km: Double): String = when {
    km < 1 -> "${(km * 1000).toInt().coerceAtLeast(10) / 10 * 10} m"
    km < 10 -> "${formatDecimal(km, 1)} km"
    else -> "${km.toInt()} km"
}

/** "il y a 5 min", "il y a 3 h", "il y a 2 jours" (pluriels gérés par les ressources). */
@Composable
fun relativeTime(from: Instant, now: Instant): String {
    val elapsed = Duration.between(from, now).coerceAtLeast(Duration.ZERO)
    return when {
        elapsed.toMinutes() < 60 -> {
            val minutes = elapsed.toMinutes().toInt().coerceAtLeast(1)
            pluralStringResource(R.plurals.time_minutes_ago, minutes, minutes)
        }
        elapsed.toHours() < 24 -> {
            val hours = elapsed.toHours().toInt()
            pluralStringResource(R.plurals.time_hours_ago, hours, hours)
        }
        else -> {
            val days = elapsed.toDays().toInt()
            pluralStringResource(R.plurals.time_days_ago, days, days)
        }
    }
}

/** Prix datant de plus de 2 jours : affiché en orange (peut-être plus à jour). */
fun isOutdated(from: Instant, now: Instant): Boolean = Duration.between(from, now).toDays() >= 2
