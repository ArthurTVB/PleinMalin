package fr.unilasalle.pleinmalin.data.routing

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.routing.remote.OsrmApi
import fr.unilasalle.pleinmalin.data.routing.remote.OsrmResponseDto
import fr.unilasalle.pleinmalin.data.routing.remote.OsrmRouteDto
import fr.unilasalle.pleinmalin.data.routing.repository.OsrmRouteRepository
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OsrmRouteRepositoryTest {

    private val from = GeoPoint(49.8941, 2.2957)
    private val to = GeoPoint(49.898, 2.292)

    @Test
    fun usesTheRoadRouteWhenAvailable() = runTest {
        var requested = ""
        val api = object : OsrmApi {
            override suspend fun route(coordinates: String, overview: Boolean): OsrmResponseDto {
                requested = coordinates
                return OsrmResponseDto("Ok", listOf(OsrmRouteDto(distance = 791.7, duration = 142.1)))
            }
        }
        val estimate = OsrmRouteRepository(api).estimate(from, to)
        assertEquals("2.2957,49.8941;2.292,49.898", requested)   // OSRM attend longitude,latitude
        assertEquals(0.7917, estimate.distanceKm, 0.0001)
        assertEquals(2, estimate.durationMinutes)
        assertFalse(estimate.isApproximate)
    }

    @Test
    fun fallsBackToAnEstimateWithoutNetwork() = runTest {
        val api = object : OsrmApi {
            override suspend fun route(coordinates: String, overview: Boolean): OsrmResponseDto =
                throw IOException("Pas de réseau")
        }
        val estimate = OsrmRouteRepository(api).estimate(from, GeoPoint(48.8566, 2.3522))
        assertTrue(estimate.isApproximate)
        // 115 km × 1,3 ≈ 150 km ; à 50 km/h ≈ 3 h
        assertEquals(150.0, estimate.distanceKm, 3.0)
        assertEquals(180, estimate.durationMinutes, 5)
    }

    private fun assertEquals(expected: Int, actual: Int, delta: Int) =
        assertTrue("attendu $expected ± $delta, obtenu $actual", kotlin.math.abs(expected - actual) <= delta)
}
