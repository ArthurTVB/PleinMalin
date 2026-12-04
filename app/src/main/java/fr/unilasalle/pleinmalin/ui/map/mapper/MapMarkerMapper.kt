package fr.unilasalle.pleinmalin.ui.map.mapper

import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.util.preferredFuelAt
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.map.MapFilters
import fr.unilasalle.pleinmalin.ui.map.MapMarker
import fr.unilasalle.pleinmalin.ui.map.PriceLevel
import fr.unilasalle.pleinmalin.ui.map.PricedStation
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.tan

/**
 * Applique les filtres et choisit le prix affiché de chaque station :
 * carburant du filtre s'il y en a un, sinon carburant préféré du véhicule disponible dans la station.
 */
fun applyFilters(
    stations: List<Station>,
    filters: MapFilters,
    vehicle: Vehicle?,
    now: LocalDateTime
): List<PricedStation> = stations.mapNotNull { station ->
    val fuel = filters.fuel ?: vehicle?.preferredFuelAt(station)
    val price = fuel?.let { station.availablePrice(it)?.pricePerLiter }

    // Un carburant choisi dans les filtres doit être disponible dans la station
    if (filters.fuel != null && price == null) return@mapNotNull null
    if (filters.maxPrice != null && (price == null || price > filters.maxPrice)) return@mapNotNull null
    if (filters.openNowOnly && station.openingHours.statusAt(now) == OpenStatus.CLOSED) return@mapNotNull null
    if (!brandMatches(station, filters)) return@mapNotNull null

    PricedStation(station, fuel, price)
}

private fun brandMatches(station: Station, filters: MapFilters): Boolean {
    val brand = KnownBrand.fromName(station.brand?.name)
    return when {
        brand == null -> filters.includeOtherBrands
        filters.brands.isEmpty() -> true
        else -> brand in filters.brands
    }
}

/**
 * Répartit les prix affichés en trois tiers selon leur rang : le tiers le moins cher en vert,
 * le tiers du milieu en orange, le plus cher en rouge. Deux prix égaux ont toujours la même couleur.
 */
fun withPriceLevels(items: List<PricedStation>): List<PricedStation> {
    val prices = items.mapNotNull { it.price }.sorted()
    if (prices.isEmpty()) return items
    return items.map { item ->
        val price = item.price ?: return@map item.copy(level = PriceLevel.UNKNOWN)
        // Part des prix strictement inférieurs : 0 = le moins cher, proche de 1 = le plus cher
        val rank = prices.count { it < price }.toDouble() / prices.size
        val level = when {
            rank < 1.0 / 3 -> PriceLevel.LOW
            rank < 2.0 / 3 -> PriceLevel.MEDIUM
            else -> PriceLevel.HIGH
        }
        item.copy(level = level)
    }
}

/**
 * Regroupe les stations trop proches à l'écran (algorithme de grille).
 * Chaque station est projetée en "pixels monde" (projection Web Mercator, comme la carte) au zoom
 * actuel ; les stations d'une même case de [cellSizeDp] forment un groupe.
 * Au-delà de [CLUSTER_MAX_ZOOM], plus aucun regroupement : toutes les stations sont visibles.
 */
fun clusterStations(
    items: List<PricedStation>,
    zoom: Double,
    cellSizeDp: Double = DEFAULT_CELL_SIZE_DP
): List<MapMarker> {
    if (zoom >= CLUSTER_MAX_ZOOM) return items.map { MapMarker.StationMarker(it) }
    val worldSize = TILE_SIZE_DP * 2.0.pow(zoom)
    return items
        .groupBy { item ->
            val (x, y) = project(item.station.location, worldSize)
            floor(x / cellSizeDp).toLong() to floor(y / cellSizeDp).toLong()
        }
        .values
        .map { group ->
            if (group.size == 1) {
                MapMarker.StationMarker(group.single())
            } else {
                MapMarker.ClusterMarker(
                    position = GeoPoint(
                        group.map { it.station.location.latitude }.average(),
                        group.map { it.station.location.longitude }.average()
                    ),
                    count = group.size,
                    minPrice = group.mapNotNull { it.price }.minOrNull(),
                    stationIds = group.map { it.station.id }.sorted()
                )
            }
        }
}

/** Projection Web Mercator : coordonnées GPS → position en dp sur la carte du monde. */
internal fun project(point: GeoPoint, worldSize: Double): Pair<Double, Double> {
    val x = (point.longitude + 180.0) / 360.0 * worldSize
    val latRad = Math.toRadians(point.latitude.coerceIn(-85.0511, 85.0511))
    val y = (1.0 - ln(tan(latRad) + 1.0 / kotlin.math.cos(latRad)) / PI) / 2.0 * worldSize
    return x to y
}

/** Seules les stations de la zone visible sont dessinées (les autres restent préchargées). */
fun List<PricedStation>.visibleIn(bounds: GeoBounds): List<PricedStation> = filter { it.station.location in bounds }

/** Taille d'une tuile MapLibre en dp : le monde fait 512 × 2^zoom dp de large. */
private const val TILE_SIZE_DP = 512.0
private const val DEFAULT_CELL_SIZE_DP = 100.0   // ~ largeur d'une bulle : les groupes ne se chevauchent pas
const val CLUSTER_MAX_ZOOM = 13.5
