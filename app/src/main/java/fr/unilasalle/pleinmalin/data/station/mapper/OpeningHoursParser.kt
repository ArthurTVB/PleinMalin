package fr.unilasalle.pleinmalin.data.station.mapper

import fr.unilasalle.pleinmalin.data.network.networkJson
import fr.unilasalle.pleinmalin.data.station.model.DayHours
import fr.unilasalle.pleinmalin.data.station.model.OpeningHours
import fr.unilasalle.pleinmalin.data.station.model.TimeSlot
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Lit le champ "horaires" de l'API, qui est un TEXTE contenant du JSON, par exemple :
 * {"@automate-24-24": "1", "jour": [{"@id": "1", "@nom": "Lundi", "@ferme": "",
 *   "horaire": {"@ouverture": "07.00", "@fermeture": "21.00"}}, ...]}
 * "horaire" peut être un objet (un créneau) ou une liste (plusieurs créneaux, ex. pause midi).
 * Toute donnée illisible est ignorée : on préfère "horaires inconnus" à un plantage.
 */
fun parseOpeningHours(raw: String?, automate24h: Boolean): OpeningHours {
    if (raw.isNullOrBlank()) return OpeningHours(automate24h, emptyMap())
    val root = runCatching { networkJson.parseToJsonElement(raw) as? JsonObject }.getOrNull()
        ?: return OpeningHours(automate24h, emptyMap())

    val days = root["jour"].asObjectList().mapNotNull { day ->
        val dayNumber = day.string("@id")?.toIntOrNull()?.takeIf { it in 1..7 } ?: return@mapNotNull null
        val closed = day.string("@ferme") == "1"
        val slots = day["horaire"].asObjectList().mapNotNull { it.toTimeSlot() }
        DayOfWeek.of(dayNumber) to DayHours(closed = closed, slots = slots)
    }.toMap()

    // "@automate-24-24" peut aussi être renseigné ici, en plus du champ dédié
    val automate = automate24h || root.string("@automate-24-24") == "1"
    return OpeningHours(automate24h = automate, days = days)
}

/** Objet seul → liste d'un élément ; liste → ses objets ; autre → vide. */
private fun JsonElement?.asObjectList(): List<JsonObject> = when (this) {
    is JsonObject -> listOf(this)
    is JsonArray -> filterIsInstance<JsonObject>()
    else -> emptyList()
}

private fun JsonObject.string(key: String): String? =
    runCatching { this[key]?.jsonPrimitive?.content }.getOrNull()

private fun JsonObject.toTimeSlot(): TimeSlot? {
    val open = string("@ouverture")?.toLocalTime() ?: return null
    val close = string("@fermeture")?.toLocalTime() ?: return null
    return TimeSlot(open, close)
}

/** "07.00" ou "07:00" → 07:00 ; null si le format est inattendu. */
private fun String.toLocalTime(): LocalTime? {
    val parts = replace(':', '.').split('.')
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return runCatching { LocalTime.of(hour, minute) }.getOrNull()
}
