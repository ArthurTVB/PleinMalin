package fr.unilasalle.pleinmalin.data.station.mapper

import fr.unilasalle.pleinmalin.data.brand.mapper.brandOf
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.local.CachedPrice
import fr.unilasalle.pleinmalin.data.station.local.StationEntity
import fr.unilasalle.pleinmalin.data.station.local.StationRow
import fr.unilasalle.pleinmalin.data.station.model.FuelPrice
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.station.remote.StationDto
import java.time.Instant
import java.time.OffsetDateTime
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * JSON du serveur → ligne du cache.
 * Retourne null pour une station inutilisable (sans position) : elle ne peut pas aller sur la carte.
 */
fun StationDto.toEntity(fetchedAt: Long): StationEntity? {
    val position = geom ?: return null
    return StationEntity(
        id = id,
        latitude = position.lat,
        longitude = position.lon,
        address = adresse.orEmpty().trim(),
        city = ville.orEmpty().trim(),
        postalCode = cp.orEmpty().trim(),
        isHighway = pop == "A",
        prices = pricesFromDto(),
        shortages = temporaryShortage.orEmpty().split(';').mapNotNull { FuelType.fromApiName(it.trim()) },
        services = services.toStringList(),
        openingHoursRaw = horaires,
        automate24h = automate24h.equals("Oui", ignoreCase = true),
        fetchedAt = fetchedAt
    )
}

/** Les prix sont dans des colonnes séparées (gazole_prix, sp95_prix...) : on les regroupe. */
private fun StationDto.pricesFromDto(): List<CachedPrice> = listOfNotNull(
    cachedPrice(FuelType.GAZOLE, gazolePrice, gazoleUpdate),
    cachedPrice(FuelType.SP95, sp95Price, sp95Update),
    cachedPrice(FuelType.SP98, sp98Price, sp98Update),
    cachedPrice(FuelType.E10, e10Price, e10Update),
    cachedPrice(FuelType.E85, e85Price, e85Update),
    cachedPrice(FuelType.GPLC, gplcPrice, gplcUpdate)
)

/** Un prix n'est gardé que s'il est plausible (> 0) et daté. */
private fun cachedPrice(fuel: FuelType, price: Double?, updatedAt: String?): CachedPrice? {
    if (price == null || price <= 0.0) return null
    val date = updatedAt?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() } ?: return null
    return CachedPrice(fuel, price, date.toEpochMilli())
}

/** Liste JSON ["a","b"] ou texte simple "a" → liste de textes. */
private fun JsonElement?.toStringList(): List<String> = when (this) {
    is JsonArray -> mapNotNull { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull()?.trim() }
    is JsonPrimitive -> listOfNotNull(contentOrNull?.trim())
    else -> emptyList()
}.filter { it.isNotEmpty() }

/** Ligne du cache (avec enseigne et favori) → modèle utilisé par l'UI. */
fun StationRow.toStation(): Station = Station(
    id = station.id,
    location = GeoPoint(station.latitude, station.longitude),
    address = station.address,
    city = station.city,
    postalCode = station.postalCode,
    isHighway = station.isHighway,
    brand = brandOf(brandName, brandWikidataId),
    prices = station.prices.associate { it.fuel to FuelPrice(it.price, Instant.ofEpochMilli(it.updatedAt)) },
    shortages = station.shortages.toSet(),
    services = station.services,
    openingHours = parseOpeningHours(station.openingHoursRaw, station.automate24h),
    isFavorite = isFavorite,
    fetchedAt = Instant.ofEpochMilli(station.fetchedAt)
)

fun List<StationRow>.toStations(): List<Station> = map { it.toStation() }
