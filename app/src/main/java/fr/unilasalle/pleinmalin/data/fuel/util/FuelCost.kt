package fr.unilasalle.pleinmalin.data.fuel.util

import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle

/** Calculs de coût, purs et sans dépendance Android : faciles à tester. */
object FuelCost {

    /** Prix d'un plein complet (réservoir vide). */
    fun fullTank(pricePerLiter: Double, tankCapacityLiters: Int): Double =
        pricePerLiter * tankCapacityLiters

    /** Litres consommés pour parcourir [distanceKm]. */
    fun litersFor(distanceKm: Double, consumptionLitersPer100Km: Double): Double =
        distanceKm * consumptionLitersPer100Km / 100

    /** Coût en carburant d'un trajet. */
    fun trip(distanceKm: Double, consumptionLitersPer100Km: Double, pricePerLiter: Double): Double =
        litersFor(distanceKm, consumptionLitersPer100Km) * pricePerLiter
}

/**
 * Carburant à utiliser pour ce véhicule dans cette station :
 * le premier de ses carburants (ordre de préférence) vendu et pas en rupture.
 */
fun Vehicle.preferredFuelAt(station: Station): FuelType? =
    fuels.firstOrNull { station.availablePrice(it) != null }
