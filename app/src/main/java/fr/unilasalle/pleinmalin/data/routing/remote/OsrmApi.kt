package fr.unilasalle.pleinmalin.data.routing.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * OSRM (Open Source Routing Machine) : calcule un itinéraire routier sur les données OpenStreetMap.
 * On ne récupère que la distance et la durée (overview=false) : le tracé n'est pas affiché,
 * le guidage est délégué à l'application GPS du téléphone.
 */
interface OsrmApi {

    /** @param coordinates "lon1,lat1;lon2,lat2" (encoded = true : le ";" ne doit pas être échappé) */
    @GET("route/v1/driving/{coordinates}")
    suspend fun route(
        @Path("coordinates", encoded = true) coordinates: String,
        @Query("overview") overview: Boolean = false
    ): OsrmResponseDto

    companion object {
        const val BASE_URL = "https://router.project-osrm.org/"
    }
}

@Serializable
data class OsrmResponseDto(val code: String, val routes: List<OsrmRouteDto> = emptyList())

/** distance en mètres, duration en secondes */
@Serializable
data class OsrmRouteDto(val distance: Double, val duration: Double)
