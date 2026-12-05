package fr.unilasalle.pleinmalin.ui.stations

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.testStation
import fr.unilasalle.pleinmalin.ui.map.MapFilters
import fr.unilasalle.pleinmalin.ui.map.PriceLevel
import fr.unilasalle.pleinmalin.ui.stations.mapper.buildListItems
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class StationListMapperTest {

    private val now = LocalDateTime.of(2026, 12, 7, 12, 0)
    private val user = GeoPoint(50.6292, 3.0573)
    private val vehicle = Vehicle(1, "Megane", listOf(FuelType.E10), 50, 6.0, isCurrent = true)

    // Proche et chère / loin et pas chère / moyenne sans E10
    private val nearExpensive = testStation(1, latitude = 50.630, longitude = 3.058, prices = mapOf(FuelType.E10 to 1.95))
    private val farCheap = testStation(2, latitude = 50.70, longitude = 3.10, prices = mapOf(FuelType.E10 to 1.79))
    private val noE10 = testStation(3, latitude = 50.64, longitude = 3.06, prices = mapOf(FuelType.GAZOLE to 1.9))
    private val stations = listOf(nearExpensive, farCheap, noE10)

    @Test
    fun cheapestFirstWithStationsWithoutPriceAtTheEnd() {
        val items = buildListItems(stations, user, vehicle, MapFilters(), StationSort.PRICE, now)
        assertEquals(listOf(2L, 1L, 3L), items.map { it.station.id })
        assertEquals(PriceLevel.LOW, items.first().level)
        assertEquals(89.5, items.first().fullTankCost!!, 0.001)   // 50 L × 1,79 €
    }

    @Test
    fun nearestFirst() {
        val items = buildListItems(stations, user, vehicle, MapFilters(), StationSort.DISTANCE, now)
        assertEquals(listOf(1L, 3L, 2L), items.map { it.station.id })
        assertEquals(0.09, items.first().distanceKm!!, 0.02)
    }

    @Test
    fun filtersAreAppliedAsOnTheMap() {
        val items = buildListItems(stations, user, vehicle, MapFilters(maxPrice = 1.80), StationSort.PRICE, now)
        assertEquals(listOf(2L), items.map { it.station.id })
    }

    @Test
    fun unknownPositionKeepsTheListWithoutDistances() {
        val items = buildListItems(stations, null, vehicle, MapFilters(), StationSort.DISTANCE, now)
        assertEquals(3, items.size)
        assertEquals(null, items.first().distanceKm)
    }
}
