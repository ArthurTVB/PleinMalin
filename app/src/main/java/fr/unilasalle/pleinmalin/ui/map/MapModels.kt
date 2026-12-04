package fr.unilasalle.pleinmalin.ui.map

import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.model.Station

/**
 * Filtres de la carte, indépendants du véhicule.
 * @param fuel carburant affiché ; null = carburant préféré du véhicule actuel dans chaque station
 * @param brands enseignes gardées ; vide = toutes. [includeOtherBrands] garde les indépendantes/inconnues
 * @param maxPrice prix maximal au litre du carburant affiché ; null = pas de limite
 */
data class MapFilters(
    val fuel: FuelType? = null,
    val brands: Set<KnownBrand> = emptySet(),
    val includeOtherBrands: Boolean = true,
    val maxPrice: Double? = null,
    val openNowOnly: Boolean = false
) {
    val activeCount: Int
        get() = listOf(fuel != null, brands.isNotEmpty() || !includeOtherBrands, maxPrice != null, openNowOnly).count { it }

    companion object {
        const val MIN_PRICE = 0.80
        const val MAX_PRICE = 2.60
    }
}

/** Position relative d'un prix parmi ceux affichés : vert, orange ou rouge sur la carte. */
enum class PriceLevel { LOW, MEDIUM, HIGH, UNKNOWN }

/** Station prête à être affichée : prix du carburant retenu et niveau de prix. */
data class PricedStation(
    val station: Station,
    val fuel: FuelType?,
    val price: Double?,
    val level: PriceLevel = PriceLevel.UNKNOWN
)

/** Ce que la carte dessine : une station ou un groupe de stations proches. */
sealed interface MapMarker {
    val position: GeoPoint
    val key: String

    data class StationMarker(val item: PricedStation) : MapMarker {
        override val position: GeoPoint get() = item.station.location
        override val key: String get() = "s${item.station.id}"
    }

    /** Groupe affiché quand la carte est dézoomée : nombre de stations et meilleur prix. */
    data class ClusterMarker(
        override val position: GeoPoint,
        val count: Int,
        val minPrice: Double?,
        val stationIds: List<Long>
    ) : MapMarker {
        override val key: String get() = "c${stationIds.first()}-$count"
    }
}

/** Zone et niveau de zoom affichés (envoyés par la carte quand elle s'arrête de bouger). */
data class MapViewport(val bounds: fr.unilasalle.pleinmalin.data.common.model.GeoBounds, val zoom: Double)
