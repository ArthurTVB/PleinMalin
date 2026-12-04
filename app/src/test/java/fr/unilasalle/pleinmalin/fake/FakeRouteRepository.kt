package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.routing.repository.RouteRepository

/** Itinéraire fixe : 1,2 km en 4 min. */
class FakeRouteRepository : RouteRepository {
    var calls = 0
    override suspend fun estimate(from: GeoPoint, to: GeoPoint): RouteEstimate {
        calls++
        return RouteEstimate(distanceKm = 1.2, durationMinutes = 4, isApproximate = false)
    }
}
