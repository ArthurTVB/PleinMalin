package fr.unilasalle.pleinmalin.ui.home

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.testStation
import fr.unilasalle.pleinmalin.ui.home.mapper.buildNearestStation
import fr.unilasalle.pleinmalin.ui.home.mapper.nearestCompatibleStation
import fr.unilasalle.pleinmalin.ui.home.mapper.priceSummaries
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeUiMapperTest {

    private val diesel = Vehicle(1, "Megane", listOf(FuelType.GAZOLE), 60, 5.0, isCurrent = true)
    private val near = testStation(1, prices = mapOf(FuelType.E10 to 1.85))                       // pas de gazole
    private val middle = testStation(2, prices = mapOf(FuelType.GAZOLE to 1.95, FuelType.E10 to 1.80))
    private val far = testStation(3, prices = mapOf(FuelType.GAZOLE to 1.90))
    private val sortedByDistance = listOf(near, middle, far)

    @Test
    fun nearestStationMustSellAVehicleFuel() {
        assertEquals(2L, nearestCompatibleStation(sortedByDistance, diesel)?.id)
        // Sans véhicule : la plus proche ayant un prix
        assertEquals(1L, nearestCompatibleStation(sortedByDistance, vehicle = null)?.id)
        assertNull(nearestCompatibleStation(listOf(near), diesel))
    }

    @Test
    fun stationInShortageIsSkipped() {
        val shortage = testStation(4, prices = mapOf(FuelType.GAZOLE to 1.70), shortages = setOf(FuelType.GAZOLE))
        assertEquals(2L, nearestCompatibleStation(listOf(shortage, middle), diesel)?.id)
    }

    @Test
    fun summariesGiveCheapestAndAverage() {
        val summaries = priceSummaries(sortedByDistance, listOf(FuelType.GAZOLE, FuelType.E10, FuelType.E85))
        val gazole = summaries.first { it.fuel == FuelType.GAZOLE }
        assertEquals(3L, gazole.cheapestStation.id)
        assertEquals(1.90, gazole.cheapestPrice, 0.0001)
        assertEquals(1.925, gazole.averagePrice, 0.0001)
        assertEquals(2, gazole.stationCount)
        assertEquals(listOf(FuelType.GAZOLE, FuelType.E10), summaries.map { it.fuel })   // E85 introuvable : absent
    }

    @Test
    fun nearestTileComputesFullTankAndSaving() {
        val summaries = priceSummaries(sortedByDistance, diesel.fuels)
        val tile = buildNearestStation(
            station = middle, userLocation = GeoPoint(49.89, 2.29), vehicle = diesel, route = null,
            summaries = summaries, now = Instant.parse("2026-12-04T10:00:00Z"), zone = ZoneOffset.UTC
        )
        assertEquals(FuelType.GAZOLE, tile.fuel)
        assertEquals(117.0, tile.fullTankCost!!, 0.001)          // 60 L × 1,95 €
        assertEquals(3.0, tile.savingVsCheapest!!, 0.001)        // 60 L × (1,95 − 1,90)
    }

    @Test
    fun tinySavingIsNotShown() {
        val cheapestIsNearest = priceSummaries(listOf(far), diesel.fuels)
        val tile = buildNearestStation(far, GeoPoint(49.89, 2.29), diesel, null, cheapestIsNearest, Instant.EPOCH, ZoneOffset.UTC)
        assertNull(tile.savingVsCheapest)
    }
}
