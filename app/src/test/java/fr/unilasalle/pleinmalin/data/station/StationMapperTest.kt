package fr.unilasalle.pleinmalin.data.station

import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.network.networkJson
import fr.unilasalle.pleinmalin.data.station.local.StationRow
import fr.unilasalle.pleinmalin.data.station.mapper.toEntity
import fr.unilasalle.pleinmalin.data.station.mapper.toStation
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.data.station.remote.GeomDto
import fr.unilasalle.pleinmalin.data.station.remote.StationDto
import fr.unilasalle.pleinmalin.data.station.remote.StationPageDto
import fr.unilasalle.pleinmalin.readResource
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lecture d'une vraie réponse de l'API des prix (3 stations d'Amiens enregistrées). */
class StationMapperTest {

    private val page = networkJson.decodeFromString<StationPageDto>(readResource("stations_amiens.json"))
    private val stations = page.results.mapNotNull { it.toEntity(fetchedAt = 0L) }
        .associateBy { it.id }
        .mapValues { (_, entity) ->
            StationRow(entity, brandName = "Total Access", brandWikidataId = null, isFavorite = true).toStation()
        }

    @Test
    fun parsesAllStations() {
        assertEquals(3, page.totalCount)
        assertEquals(setOf(80000008L, 80440003L, 80000013L), stations.keys)
    }

    @Test
    fun groupsPricesByFuel() {
        val station = stations.getValue(80000013L)
        assertEquals(1.949, station.prices.getValue(FuelType.GAZOLE).pricePerLiter, 0.0001)
        assertEquals(0.916, station.prices.getValue(FuelType.E85).pricePerLiter, 0.0001)
        assertNull(station.prices[FuelType.SP95])   // pas vendu dans cette station
        assertEquals("Total Access", station.brand?.name)
        assertTrue(station.isFavorite)
    }

    @Test
    fun readsTemporaryShortages() {
        val station = stations.getValue(80000008L)
        assertEquals(setOf(FuelType.E85, FuelType.GPLC), station.shortages)
        assertNull(station.availablePrice(FuelType.E85))
        assertEquals(2.071, station.availablePrice(FuelType.GAZOLE)!!.pricePerLiter, 0.0001)
    }

    @Test
    fun readsServicesAndAutomate() {
        val station = stations.getValue(80440003L)
        assertEquals(16, station.services.size)
        assertTrue(station.openingHours.automate24h)
        assertTrue(stations.getValue(80000008L).services.isEmpty())   // champ null dans l'API
    }

    @Test
    fun readsOpeningHoursFromEmbeddedJson() {
        val station = stations.getValue(80000013L)
        // Automate 24/24 : toujours ouvert pour le carburant
        assertEquals(OpenStatus.OPEN, station.openingHours.statusAt(LocalDateTime.of(2026, 12, 7, 3, 0)))
        val slot = station.openingHours.days.values.first().slots.single()
        assertEquals(7, slot.open.hour)
        assertEquals(21, slot.close.hour)
    }

    @Test
    fun stationWithoutPositionIsDropped() {
        assertNull(StationDto(id = 1, geom = null).toEntity(fetchedAt = 0L))
    }

    @Test
    fun highwayFlagAndInvalidPricesAreHandled() {
        val entity = StationDto(
            id = 2,
            geom = GeomDto(lat = 49.0, lon = 2.0),
            pop = "A",
            gazolePrice = 0.0,                          // prix aberrant : ignoré
            gazoleUpdate = "2026-12-04T07:31:00+00:00",
            e10Price = 1.8,
            e10Update = "pas une date"                  // date illisible : ignoré
        ).toEntity(fetchedAt = 0L)!!
        assertTrue(entity.isHighway)
        assertTrue(entity.prices.isEmpty())
        assertFalse(entity.automate24h)
    }
}
