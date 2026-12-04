package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.brand.model.Brand
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.model.FuelPrice
import fr.unilasalle.pleinmalin.data.station.model.OpeningHours
import fr.unilasalle.pleinmalin.data.station.model.Station
import java.time.Instant

/** Fabrique de stations de test lisibles. */
fun testStation(
    id: Long,
    latitude: Double = 49.89,
    longitude: Double = 2.29,
    prices: Map<FuelType, Double> = mapOf(FuelType.E10 to 1.85),
    shortages: Set<FuelType> = emptySet(),
    brand: String? = null,
    updatedAt: Instant = Instant.parse("2026-12-04T08:00:00Z")
) = Station(
    id = id,
    location = GeoPoint(latitude, longitude),
    address = "1 rue de test",
    city = "Amiens",
    postalCode = "80000",
    isHighway = false,
    brand = brand?.let { Brand(it, null) },
    prices = prices.mapValues { (_, price) -> FuelPrice(price, updatedAt) },
    shortages = shortages,
    services = emptyList(),
    openingHours = OpeningHours(automate24h = true, days = emptyMap()),
    isFavorite = false,
    fetchedAt = updatedAt
)
