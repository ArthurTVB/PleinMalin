package fr.unilasalle.pleinmalin.data.routing.repository

import android.util.Log
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.common.util.distanceKmTo
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.routing.remote.OsrmApi
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException

/**
 * Itinéraire OSRM, avec repli : si le serveur ne répond pas, on estime à partir de la distance
 * à vol d'oiseau (× 1,3 pour les détours) et d'une vitesse moyenne de 50 km/h.
 */
class OsrmRouteRepository(private val api: OsrmApi) : RouteRepository {

    override suspend fun estimate(from: GeoPoint, to: GeoPoint): RouteEstimate = try {
        val coordinates = "${from.longitude},${from.latitude};${to.longitude},${to.latitude}"
        val route = api.route(coordinates).takeIf { it.code == "Ok" }?.routes?.firstOrNull()
            ?: error("Aucun itinéraire trouvé")
        RouteEstimate(
            distanceKm = route.distance / 1000,
            durationMinutes = (route.duration / 60).roundToInt().coerceAtLeast(1),
            isApproximate = false
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Itinéraire indisponible, estimation à vol d'oiseau", e)
        approximate(from, to)
    }

    companion object {
        private const val TAG = "OsrmRouteRepository"
        private const val DETOUR_FACTOR = 1.3
        private const val AVERAGE_SPEED_KMH = 50.0

        /** Estimation sans réseau (publique pour être testée). */
        fun approximate(from: GeoPoint, to: GeoPoint): RouteEstimate {
            val distance = from.distanceKmTo(to) * DETOUR_FACTOR
            return RouteEstimate(
                distanceKm = distance,
                durationMinutes = (distance / AVERAGE_SPEED_KMH * 60).roundToInt().coerceAtLeast(1),
                isApproximate = true
            )
        }
    }
}
