package fr.unilasalle.pleinmalin.ui.home.mapper

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.common.util.distanceKmTo
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.fuel.util.FuelCost
import fr.unilasalle.pleinmalin.data.fuel.util.preferredFuelAt
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.home.FuelPriceSummary
import fr.unilasalle.pleinmalin.ui.home.NearestStation
import java.time.Instant
import java.time.ZoneId

/** Carburants mis en avant sans véhicule : les plus courants. */
val DEFAULT_FUELS = listOf(FuelType.GAZOLE, FuelType.E10, FuelType.SP98)

/**
 * Station la plus proche vendant (et pas en rupture) un carburant du véhicule.
 * Sans véhicule : la plus proche ayant au moins un prix.
 * @param stations déjà triées par distance croissante
 */
fun nearestCompatibleStation(stations: List<Station>, vehicle: Vehicle?): Station? =
    stations.firstOrNull { station ->
        if (vehicle != null) vehicle.preferredFuelAt(station) != null
        else station.prices.keys.any { station.availablePrice(it) != null }
    }

/** Synthèse par carburant (moins cher, moyenne) pour les carburants du véhicule. */
fun priceSummaries(stations: List<Station>, fuels: List<FuelType>): List<FuelPriceSummary> =
    fuels.mapNotNull { fuel ->
        val offers = stations.mapNotNull { station -> station.availablePrice(fuel)?.let { station to it.pricePerLiter } }
        val cheapest = offers.minByOrNull { it.second } ?: return@mapNotNull null
        FuelPriceSummary(
            fuel = fuel,
            cheapestStation = cheapest.first,
            cheapestPrice = cheapest.second,
            averagePrice = offers.map { it.second }.average(),
            stationCount = offers.size
        )
    }

/** Assemble la tuile "station la plus proche" (calculs de coût compris). */
fun buildNearestStation(
    station: Station,
    userLocation: GeoPoint,
    vehicle: Vehicle?,
    route: RouteEstimate?,
    summaries: List<FuelPriceSummary>,
    now: Instant,
    zone: ZoneId = ZoneId.systemDefault()
): NearestStation {
    val fuel = vehicle?.preferredFuelAt(station)
    val price = fuel?.let { station.availablePrice(it) }
    val fullTank = if (vehicle != null && price != null) FuelCost.fullTank(price.pricePerLiter, vehicle.tankCapacityLiters) else null
    val cheapest = summaries.firstOrNull { it.fuel == fuel }?.cheapestPrice
    val saving = if (vehicle != null && price != null && cheapest != null) {
        FuelCost.fullTank(price.pricePerLiter - cheapest, vehicle.tankCapacityLiters).takeIf { it >= MIN_SAVING_EUROS }
    } else null
    return NearestStation(
        station = station,
        distanceKm = route?.distanceKm ?: userLocation.distanceKmTo(station.location),
        route = route,
        fuel = fuel,
        price = price,
        openStatus = station.openingHours.statusAt(now.atZone(zone).toLocalDateTime()),
        fullTankCost = fullTank,
        savingVsCheapest = saving
    )
}

/** En dessous de 50 centimes, l'économie ne vaut pas le détour : on ne l'affiche pas. */
private const val MIN_SAVING_EUROS = 0.5
