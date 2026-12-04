package fr.unilasalle.pleinmalin.data.station.model

import fr.unilasalle.pleinmalin.data.brand.model.Brand
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import java.time.Instant

/** Station-service telle qu'utilisée par l'application (fusion API prix + enseigne + favoris). */
data class Station(
    val id: Long,
    val location: GeoPoint,
    val address: String,
    val city: String,
    val postalCode: String,
    val isHighway: Boolean,
    /** null tant que l'enseigne n'est pas connue (OpenStreetMap pas encore interrogé ou station absente) */
    val brand: Brand?,
    val prices: Map<FuelType, FuelPrice>,
    /** Carburants habituellement vendus mais en rupture temporaire */
    val shortages: Set<FuelType>,
    val services: List<String>,
    val openingHours: OpeningHours,
    val isFavorite: Boolean,
    /** Date à laquelle ces données ont été téléchargées (affichage "hors-ligne") */
    val fetchedAt: Instant
) {
    /** Prix d'un carburant s'il est vendu et pas en rupture. */
    fun availablePrice(fuel: FuelType): FuelPrice? = prices[fuel]?.takeIf { fuel !in shortages }
}

/** Prix d'un carburant et date de sa dernière mise à jour par la station. */
data class FuelPrice(val pricePerLiter: Double, val updatedAt: Instant)
