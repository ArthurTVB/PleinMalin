package fr.unilasalle.pleinmalin.data.station.model

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/** Créneau d'ouverture. Si close < open, le créneau passe minuit (ex. 22:00 → 02:00). */
data class TimeSlot(val open: LocalTime, val close: LocalTime) {
    fun contains(time: LocalTime): Boolean =
        if (close > open) time >= open && time <= close else time >= open || time <= close
}

/** Horaires d'une journée : fermée, ou une liste de créneaux (vide = non renseignée). */
data class DayHours(val closed: Boolean, val slots: List<TimeSlot>)

enum class OpenStatus { OPEN, CLOSED, UNKNOWN }

/**
 * Horaires d'une station.
 * @param automate24h un automate permet de payer et de se servir 24 h/24 même boutique fermée
 */
data class OpeningHours(
    val automate24h: Boolean,
    val days: Map<DayOfWeek, DayHours>
) {
    /** Ouvert / fermé à un instant donné (calculé à partir des horaires déclarés). */
    fun statusAt(dateTime: LocalDateTime): OpenStatus {
        if (automate24h) return OpenStatus.OPEN
        val day = days[dateTime.dayOfWeek] ?: return OpenStatus.UNKNOWN
        return when {
            day.closed -> OpenStatus.CLOSED
            day.slots.isEmpty() -> OpenStatus.UNKNOWN
            day.slots.any { it.contains(dateTime.toLocalTime()) } -> OpenStatus.OPEN
            else -> OpenStatus.CLOSED
        }
    }

    companion object {
        val Unknown = OpeningHours(automate24h = false, days = emptyMap())
    }
}
