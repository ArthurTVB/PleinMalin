package fr.unilasalle.pleinmalin.data.geocoding.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Service de géocodage de la Géoplateforme (IGN), gratuit et sans clé.
 * Transforme un nom de ville ou un code postal en coordonnées.
 */
interface GeocodingApi {

    @GET("geocodage/search")
    suspend fun searchCities(
        @Query("q") query: String,
        @Query("type") type: String = "municipality",
        @Query("autocomplete") autocomplete: Int = 1,
        @Query("limit") limit: Int = 6
    ): GeocodingResponseDto

    companion object {
        const val BASE_URL = "https://data.geopf.fr/"
    }
}
