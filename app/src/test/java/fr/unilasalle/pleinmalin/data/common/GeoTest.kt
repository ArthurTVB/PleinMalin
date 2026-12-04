package fr.unilasalle.pleinmalin.data.common

import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.common.util.distanceKmTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoTest {

    private val amiens = GeoPoint(49.8941, 2.2957)
    private val paris = GeoPoint(48.8566, 2.3522)

    @Test
    fun distanceAmiensParis() {
        // ~115 km à vol d'oiseau
        assertEquals(115.5, amiens.distanceKmTo(paris), 1.5)
        assertEquals(0.0, amiens.distanceKmTo(amiens), 0.0001)
    }

    @Test
    fun boundsAroundAPointContainItAndHaveTheRightSize() {
        val bounds = GeoBounds.around(amiens, radiusKm = 10.0)
        assertTrue(amiens in bounds)
        assertEquals(10.0, amiens.distanceKmTo(GeoPoint(bounds.north, amiens.longitude)), 0.05)
        assertEquals(10.0, amiens.distanceKmTo(GeoPoint(amiens.latitude, bounds.east)), 0.05)
        assertFalse(paris in bounds)
    }

    @Test
    fun expandedBoundsContainTheOriginal() {
        val screen = GeoBounds(49.88, 2.27, 49.91, 2.31)
        val preload = screen.expandedBy(10.0)
        assertTrue(preload.contains(screen))
        assertFalse(screen.contains(preload))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invertedBoundsAreRejected() {
        GeoBounds(south = 50.0, west = 2.0, north = 49.0, east = 3.0)
    }
}
