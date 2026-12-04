package fr.unilasalle.pleinmalin.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.unilasalle.pleinmalin.data.brand.local.BrandEntity
import fr.unilasalle.pleinmalin.data.database.PleinMalinDatabase
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.local.CachedPrice
import fr.unilasalle.pleinmalin.data.station.local.FavoriteStationEntity
import fr.unilasalle.pleinmalin.data.station.local.StationEntity
import fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft
import fr.unilasalle.pleinmalin.data.vehicle.repository.RoomVehicleRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Vraies requêtes SQL sur une base Room en mémoire (exécuté sur l'appareil). */
@RunWith(AndroidJUnit4::class)
class PleinMalinDatabaseTest {

    private lateinit var db: PleinMalinDatabase

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PleinMalinDatabase::class.java).build()
    }

    @After
    fun closeDb() = db.close()

    private fun draft(name: String) = VehicleDraft(name, listOf(FuelType.E10, FuelType.SP98), 50, 6.0)

    @Test
    fun firstVehicleBecomesCurrentAndOnlyOneIsCurrent() = runTest {
        var time = 0L
        val repository = RoomVehicleRepository(db.vehicleDao(), clock = { ++time })
        val megane = repository.add(draft("Megane"))
        val suv = repository.add(draft("SUV"))

        assertEquals(megane, repository.observeCurrentVehicle().first()?.id)
        repository.setCurrent(suv)
        val vehicles = repository.observeVehicles().first()
        assertEquals(listOf(false, true), vehicles.map { it.isCurrent })
        assertEquals(listOf(FuelType.E10, FuelType.SP98), vehicles.first().fuels)   // ordre conservé
    }

    @Test
    fun deletingCurrentVehiclePromotesAnother() = runTest {
        var time = 0L
        val repository = RoomVehicleRepository(db.vehicleDao(), clock = { ++time })
        val megane = repository.add(draft("Megane"))
        val suv = repository.add(draft("SUV"))
        repository.delete(megane)

        assertEquals(suv, repository.observeCurrentVehicle().first()?.id)
        repository.delete(suv)
        assertNull(repository.observeCurrentVehicle().first())
    }

    @Test
    fun stationQueryJoinsBrandAndFavoriteAndFiltersByArea() = runTest {
        val dao = db.stationDao()
        dao.upsertAll(listOf(station(1, 49.89, 2.29), station(2, 49.90, 2.30), station(3, 48.85, 2.35)))
        db.brandDao().upsertAll(listOf(BrandEntity(1, "Esso", "Q867662", 0)))
        dao.addFavorite(FavoriteStationEntity(2, addedAt = 0))

        val rows = dao.observeInBounds(49.8, 2.2, 50.0, 2.4).first().associateBy { it.station.id }
        assertEquals(setOf(1L, 2L), rows.keys)                     // station 3 (Paris) hors zone
        assertEquals("Esso", rows.getValue(1).brandName)
        assertFalse(rows.getValue(1).isFavorite)
        assertTrue(rows.getValue(2).isFavorite)
        assertEquals(1.849, rows.getValue(1).station.prices.single().price, 0.0001)   // converter JSON
        assertEquals(listOf(2L), dao.observeFavorites().first().map { it.station.id })
    }

    @Test
    fun staleCleanupKeepsFavorites() = runTest {
        val dao = db.stationDao()
        dao.upsertAll(listOf(station(1, 49.89, 2.29, fetchedAt = 0), station(2, 49.90, 2.30, fetchedAt = 0)))
        dao.addFavorite(FavoriteStationEntity(2, addedAt = 0))
        dao.deleteStale(olderThan = 100)
        assertEquals(listOf(2L), dao.observeInBounds(49.0, 2.0, 50.0, 3.0).first().map { it.station.id })
    }

    private fun station(id: Long, lat: Double, lon: Double, fetchedAt: Long = 1_000) = StationEntity(
        id = id, latitude = lat, longitude = lon, address = "", city = "Amiens", postalCode = "80000",
        isHighway = false, prices = listOf(CachedPrice(FuelType.E10, 1.849, 0)), shortages = emptyList(),
        services = listOf("Lavage"), openingHoursRaw = null, automate24h = true, fetchedAt = fetchedAt
    )
}
