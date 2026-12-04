package fr.unilasalle.pleinmalin.data.brand.remote

import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Overpass API : interroge la base OpenStreetMap.
 * L'API officielle des prix ne donne pas l'enseigne ; dans OSM, les stations portent le tag
 * "ref:FR:prix-carburants" (= id de l'API officielle) et le tag "brand" (= enseigne).
 * Serveurs communautaires parfois saturés : on essaie le principal puis les miroirs.
 */
interface OverpassApi {

    @GET("api/interpreter")
    suspend fun query(@Query("data") query: String): OverpassResponseDto

    companion object {
        /** Serveur principal puis miroirs, essayés dans cet ordre. */
        val SERVER_URLS = listOf(
            "https://overpass-api.de/",
            "https://overpass.kumi.systems/",
            "https://overpass.private.coffee/"
        )

        /** Stations-service OSM reliées à l'API officielle dans la zone (tags seulement, sans géométrie). */
        fun fuelStationsQuery(bounds: GeoBounds): String =
            "[out:json][timeout:25];" +
                "nwr[\"amenity\"=\"fuel\"][\"ref:FR:prix-carburants\"]" +
                "(${bounds.south},${bounds.west},${bounds.north},${bounds.east});" +
                "out tags;"
    }
}
