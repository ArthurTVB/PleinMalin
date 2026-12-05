package fr.unilasalle.pleinmalin.data.brand

import fr.unilasalle.pleinmalin.data.brand.local.BrandDao
import fr.unilasalle.pleinmalin.data.brand.local.BrandEntity
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassApi
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassElementDto
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassResponseDto
import fr.unilasalle.pleinmalin.data.brand.repository.OverpassBrandRepository
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OverpassBrandRepositoryTest {

    private val bounds = GeoBounds(49.88, 2.27, 49.91, 2.31)

    private class FakeBrandDao : BrandDao {
        val rows = mutableMapOf<Long, BrandEntity>()
        override suspend fun getKnownStationIds(stationIds: List<Long>, since: Long) =
            stationIds.filter { id -> rows[id]?.let { it.fetchedAt >= since } == true }
        override suspend fun upsertAll(brands: List<BrandEntity>) = brands.forEach { rows[it.stationId] = it }
        override suspend fun insertIgnoringExisting(brands: List<BrandEntity>) =
            brands.forEach { rows.putIfAbsent(it.stationId, it) }
        override suspend fun getAllBrandNames() = rows.values.mapNotNull { it.name }.distinct()
    }

    private class FakeApi(private val result: () -> OverpassResponseDto) : OverpassApi {
        var calls = 0
        override suspend fun query(query: String): OverpassResponseDto {
            calls++
            return result()
        }
    }

    private val esso = OverpassResponseDto(
        listOf(OverpassElementDto(1, mapOf("brand" to "Esso", "ref:FR:prix-carburants" to "10")))
    )

    @Test
    fun usesMirrorWhenMainServerFails() = runTest {
        val dao = FakeBrandDao()
        val main = FakeApi { throw IOException("502") }
        val mirror = FakeApi { esso }
        OverpassBrandRepository(listOf(main, mirror), dao, clock = { 1_000L })
            .fetchMissingBrands(bounds, listOf(10, 20))

        assertEquals(1, main.calls)
        assertEquals(1, mirror.calls)
        assertEquals("Esso", dao.rows.getValue(10).name)
        // Station 20 absente d'OSM : mémorisée sans enseigne pour ne pas la redemander
        assertNull(dao.rows.getValue(20).name)
    }

    @Test
    fun retriesLaterWhenEveryServerIsBusy() = runTest {
        var attempts = 0
        val flaky = FakeApi { if (++attempts < 3) throw IOException("502 at capacity") else esso }
        val dao = FakeBrandDao()
        OverpassBrandRepository(listOf(flaky), dao).fetchMissingBrands(bounds, listOf(10))
        assertEquals(3, flaky.calls)                     // 3 séries d'essais (pauses simulées par runTest)
        assertEquals("Esso", dao.rows.getValue(10).name)
    }

    @Test(expected = IOException::class)
    fun givesUpAfterTheLastRound() = runTest {
        val down = FakeApi { throw IOException("502") }
        OverpassBrandRepository(listOf(down), FakeBrandDao()).fetchMissingBrands(bounds, listOf(10))
    }

    @Test
    fun foundBrandsTriggerTheirLogoLookup() = runTest {
        val logos = fr.unilasalle.pleinmalin.fake.FakeBrandLogoRepository()
        val withWikidata = OverpassResponseDto(listOf(
            OverpassElementDto(1, mapOf("brand" to "Esso", "brand:wikidata" to "Q867662", "ref:FR:prix-carburants" to "10"))
        ))
        OverpassBrandRepository(listOf(FakeApi { withWikidata }), FakeBrandDao(), logoRepository = logos)
            .fetchMissingBrands(bounds, listOf(10))
        assertEquals(listOf(setOf("Q867662")), logos.requested)
    }

    @Test
    fun doesNotQueryAgainWhenEverythingIsKnown() = runTest {
        val dao = FakeBrandDao()
        val api = FakeApi { esso }
        val repository = OverpassBrandRepository(listOf(api), dao, clock = { 1_000L })
        repository.fetchMissingBrands(bounds, listOf(10))
        repository.fetchMissingBrands(bounds, listOf(10))
        assertEquals(1, api.calls)
    }

    @Test
    fun skipsTooLargeAreas() = runTest {
        val api = FakeApi { esso }
        OverpassBrandRepository(listOf(api), FakeBrandDao())
            .fetchMissingBrands(GeoBounds(42.0, -4.0, 51.0, 8.0), listOf(10))
        assertEquals(0, api.calls)
    }
}
