package fr.unilasalle.pleinmalin.data.fuel

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.fuel.util.FuelCost
import fr.unilasalle.pleinmalin.data.fuel.util.preferredFuelAt
import fr.unilasalle.pleinmalin.data.station.model.FuelPrice
import fr.unilasalle.pleinmalin.data.station.model.OpeningHours
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FuelCostTest {

    @Test
    fun fullTank() {
        assertEquals(116.94, FuelCost.fullTank(pricePerLiter = 1.949, tankCapacityLiters = 60), 0.001)
    }

    @Test
    fun tripCost() {
        // 12 km à 5 L/100 = 0,6 L ; à 1,949 €/L ≈ 1,17 €
        assertEquals(0.6, FuelCost.litersFor(12.0, 5.0), 0.0001)
        assertEquals(1.1694, FuelCost.trip(12.0, 5.0, 1.949), 0.0001)
    }

    @Test
    fun preferredFuelIsTheFirstAvailableInPreferenceOrder() {
        val vehicle = Vehicle(1, "Megane", listOf(FuelType.SP98, FuelType.E10, FuelType.E85), 50, 6.0, true)
        val price = FuelPrice(1.9, Instant.EPOCH)

        val noSp98 = station(prices = mapOf(FuelType.E10 to price, FuelType.E85 to price))
        assertEquals(FuelType.E10, vehicle.preferredFuelAt(noSp98))

        val e10Shortage = station(prices = mapOf(FuelType.E10 to price, FuelType.E85 to price), shortages = setOf(FuelType.E10))
        assertEquals(FuelType.E85, vehicle.preferredFuelAt(e10Shortage))

        assertNull(vehicle.preferredFuelAt(station(prices = mapOf(FuelType.GAZOLE to price))))
    }

    @Test
    fun vehicleRange() {
        assertEquals(1200, Vehicle(1, "Megane", listOf(FuelType.GAZOLE), 60, 5.0, true).rangeKm)
    }

    private fun station(prices: Map<FuelType, FuelPrice>, shortages: Set<FuelType> = emptySet()) = Station(
        id = 1, location = GeoPoint(0.0, 0.0), address = "", city = "", postalCode = "", isHighway = false,
        brand = null, prices = prices, shortages = shortages, services = emptyList(),
        openingHours = OpeningHours.Unknown, isFavorite = false, fetchedAt = Instant.EPOCH
    )
}
