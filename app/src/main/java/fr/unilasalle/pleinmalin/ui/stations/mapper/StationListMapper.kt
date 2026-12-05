package fr.unilasalle.pleinmalin.ui.stations.mapper

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.common.util.distanceKmTo
import fr.unilasalle.pleinmalin.data.fuel.util.FuelCost
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.map.MapFilters
import fr.unilasalle.pleinmalin.ui.map.mapper.applyFilters
import fr.unilasalle.pleinmalin.ui.map.mapper.withPriceLevels
import fr.unilasalle.pleinmalin.ui.stations.StationListItem
import fr.unilasalle.pleinmalin.ui.stations.StationSort
import java.time.LocalDateTime

/**
 * Stations → lignes de la liste : mêmes filtres et couleurs de prix que la carte, puis tri.
 * - PRICE : moins cher d'abord (stations sans prix à la fin), à prix égal la plus proche
 * - DISTANCE / FAVORITES : la plus proche d'abord
 */
fun buildListItems(
    stations: List<Station>,
    userLocation: GeoPoint?,
    vehicle: Vehicle?,
    filters: MapFilters,
    sort: StationSort,
    now: LocalDateTime
): List<StationListItem> {
    val items = withPriceLevels(applyFilters(stations, filters, vehicle, now)).map { priced ->
        StationListItem(
            station = priced.station,
            distanceKm = userLocation?.distanceKmTo(priced.station.location),
            fuel = priced.fuel,
            price = priced.price,
            level = priced.level,
            fullTankCost = if (vehicle != null && priced.price != null) FuelCost.fullTank(priced.price, vehicle.tankCapacityLiters) else null,
            openStatus = priced.station.openingHours.statusAt(now)
        )
    }
    val byDistance = compareBy<StationListItem, Double?>(nullsLast()) { it.distanceKm }
    return when (sort) {
        StationSort.PRICE -> items.sortedWith(compareBy<StationListItem, Double?>(nullsLast()) { it.price }.then(byDistance))
        StationSort.DISTANCE, StationSort.FAVORITES -> items.sortedWith(byDistance)
    }
}
