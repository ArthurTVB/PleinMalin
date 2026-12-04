package fr.unilasalle.pleinmalin.ui.map

import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.testStation
import fr.unilasalle.pleinmalin.ui.map.mapper.applyFilters
import fr.unilasalle.pleinmalin.ui.map.mapper.clusterStations
import fr.unilasalle.pleinmalin.ui.map.mapper.withPriceLevels
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MapMarkerMapperTest {

    private val now = LocalDateTime.of(2026, 12, 7, 12, 0)
    private val vehicle = Vehicle(1, "Megane", listOf(FuelType.E10, FuelType.SP98), 50, 6.0, isCurrent = true)
    private val total = testStation(1, prices = mapOf(FuelType.E10 to 1.80, FuelType.GAZOLE to 1.95), brand = "Total Access")
    private val esso = testStation(2, prices = mapOf(FuelType.SP98 to 1.95), brand = "Esso")
    private val independent = testStation(3, prices = mapOf(FuelType.GAZOLE to 1.90), brand = null)

    @Test
    fun withoutFiltersThePriceIsTheVehiclePreferredFuel() {
        val items = applyFilters(listOf(total, esso, independent), MapFilters(), vehicle, now).associateBy { it.station.id }
        assertEquals(FuelType.E10, items.getValue(1).fuel)
        assertEquals(FuelType.SP98, items.getValue(2).fuel)       // pas d'E10 : 2e préférence
        assertEquals(null, items.getValue(3).price)                // aucun carburant du véhicule : affichée sans prix
    }

    @Test
    fun fuelFilterIsIndependentOfTheVehicle() {
        val items = applyFilters(listOf(total, esso, independent), MapFilters(fuel = FuelType.GAZOLE), vehicle, now)
        assertEquals(listOf(1L, 3L), items.map { it.station.id })
        assertTrue(items.all { it.fuel == FuelType.GAZOLE })
    }

    @Test
    fun maxPriceAndBrandFilters() {
        assertEquals(listOf(1L), applyFilters(listOf(total, esso), MapFilters(maxPrice = 1.85), vehicle, now).map { it.station.id })
        val onlyEsso = MapFilters(brands = setOf(KnownBrand.ESSO), includeOtherBrands = false)
        assertEquals(listOf(2L), applyFilters(listOf(total, esso, independent), onlyEsso, vehicle, now).map { it.station.id })
        val noIndependents = MapFilters(includeOtherBrands = false)
        assertEquals(listOf(1L, 2L), applyFilters(listOf(total, esso, independent), noIndependents, vehicle, now).map { it.station.id })
    }

    @Test
    fun pricesAreSplitIntoThreeLevels() {
        val items = listOf(1.70, 1.80, 1.90).mapIndexed { i, price -> PricedStation(testStation(i.toLong()), FuelType.E10, price) }
        assertEquals(listOf(PriceLevel.LOW, PriceLevel.MEDIUM, PriceLevel.HIGH), withPriceLevels(items).map { it.level })
        val samePrice = listOf(PricedStation(testStation(1), FuelType.E10, 1.8), PricedStation(testStation(2), FuelType.E10, 1.8))
        assertTrue(withPriceLevels(samePrice).all { it.level == PriceLevel.LOW })
    }

    @Test
    fun nearbyStationsAreGroupedWhenZoomedOut() {
        // Deux stations à ~150 m l'une de l'autre, une troisième à ~20 km
        val a = PricedStation(testStation(1, latitude = 49.8941, longitude = 2.2957), FuelType.E10, 1.85)
        val b = PricedStation(testStation(2, latitude = 49.8950, longitude = 2.2970), FuelType.E10, 1.80)
        val far = PricedStation(testStation(3, latitude = 50.07, longitude = 2.30), FuelType.E10, 1.90)

        val zoomedOut = clusterStations(listOf(a, b, far), zoom = 9.0)
        val cluster = zoomedOut.filterIsInstance<MapMarker.ClusterMarker>().single()
        assertEquals(2, cluster.count)
        assertEquals(1.80, cluster.minPrice!!, 0.0001)
        assertEquals(2, zoomedOut.size)

        // Très zoomé : plus aucun regroupement
        assertEquals(3, clusterStations(listOf(a, b, far), zoom = 15.0).filterIsInstance<MapMarker.StationMarker>().size)
    }
}
