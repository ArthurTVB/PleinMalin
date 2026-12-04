package fr.unilasalle.pleinmalin.data.station

import fr.unilasalle.pleinmalin.data.brand.repository.BrandRepository
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.station.local.FavoriteStationEntity
import fr.unilasalle.pleinmalin.data.station.local.StationDao
import fr.unilasalle.pleinmalin.data.station.local.StationEntity
import fr.unilasalle.pleinmalin.data.station.local.StationRow
import fr.unilasalle.pleinmalin.data.station.remote.FuelPriceApi
import fr.unilasalle.pleinmalin.data.station.remote.GeomDto
import fr.unilasalle.pleinmalin.data.station.remote.StationDto
import fr.unilasalle.pleinmalin.data.station.remote.StationPageDto
import fr.unilasalle.pleinmalin.data.station.repository.OfflineFirstStationRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineFirstStationRepositoryTest {

    private val bounds = GeoBounds(49.0, 2.0, 50.0, 3.0)

    /** Faux serveur : [total] stations réparties en pages de 100. */
    private class FakeApi(private val total: Int) : FuelPriceApi {
        val offsets = mutableListOf<Int>()
        override suspend fun getStations(where: String, limit: Int, offset: Int, select: String): StationPageDto {
            synchronized(offsets) { offsets += offset }
            val ids = (offset until minOf(offset + limit, total))
            return StationPageDto(total, ids.map { StationDto(id = it.toLong(), geom = GeomDto(49.5, 2.5)) })
        }
    }

    private class FakeStationDao : StationDao {
        val saved = mutableListOf<StationEntity>()
        override fun observeInBounds(south: Double, west: Double, north: Double, east: Double): Flow<List<StationRow>> = emptyFlow()
        override fun observeById(id: Long): Flow<StationRow?> = emptyFlow()
        override fun observeFavorites(): Flow<List<StationRow>> = emptyFlow()
        override suspend fun upsertAll(stations: List<StationEntity>) { saved += stations }
        override suspend fun deleteStale(olderThan: Long) = Unit
        override suspend fun addFavorite(favorite: FavoriteStationEntity) = Unit
        override suspend fun removeFavorite(stationId: Long) = Unit
    }

    private class FakeBrandRepository : BrandRepository {
        var requestedIds: List<Long> = emptyList()
        override suspend fun fetchMissingBrands(bounds: GeoBounds, stationIds: List<Long>) { requestedIds = stationIds }
        override suspend fun getKnownBrandNames() = emptyList<String>()
    }

    @Test
    fun downloadsEveryPageThenAsksForBrands() = runTest {
        val api = FakeApi(total = 250)
        val dao = FakeStationDao()
        val brands = FakeBrandRepository()
        val count = OfflineFirstStationRepository(api, dao, brands, externalScope = this).refreshStationsIn(bounds)
        testScheduler.advanceUntilIdle()

        assertEquals(250, count)
        assertEquals(listOf(0, 100, 200), api.offsets.sorted())
        assertEquals(250, dao.saved.distinctBy { it.id }.size)
        assertEquals(250, brands.requestedIds.size)
    }

    @Test
    fun respectsTheMaximumNumberOfResults() = runTest {
        val api = FakeApi(total = 5_000)
        OfflineFirstStationRepository(api, FakeStationDao(), FakeBrandRepository(), externalScope = this)
            .refreshStationsIn(bounds, maxResults = 300)
        assertEquals(listOf(0, 100, 200), api.offsets.sorted())
    }

    @Test
    fun brandFailureDoesNotBreakTheRefresh() = runTest {
        val failingBrands = object : BrandRepository {
            override suspend fun fetchMissingBrands(bounds: GeoBounds, stationIds: List<Long>) = throw IOException("Overpass saturé")
            override suspend fun getKnownBrandNames() = emptyList<String>()
        }
        val dao = FakeStationDao()
        OfflineFirstStationRepository(FakeApi(10), dao, failingBrands, externalScope = this).refreshStationsIn(bounds)
        testScheduler.advanceUntilIdle()
        assertTrue(dao.saved.size == 10)
    }
}
