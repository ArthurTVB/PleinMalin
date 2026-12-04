package fr.unilasalle.pleinmalin.data.station.remote

import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API officielle des prix des carburants (Ministère de l'Économie, data.economie.gouv.fr).
 * Gratuite, sans clé, mise à jour toutes les 10 minutes environ.
 * Documentation : https://data.economie.gouv.fr/explore/dataset/prix-des-carburants-en-france-flux-instantane-v2/api/
 */
interface FuelPriceApi {

    /**
     * @param where filtre géographique au format ODSQL (voir [whereInBounds], [whereAround])
     * @param limit 100 au maximum par page
     * @param offset décalage pour la pagination (offset + limit <= 10 000)
     */
    @GET("api/explore/v2.1/catalog/datasets/prix-des-carburants-en-france-flux-instantane-v2/records")
    suspend fun getStations(
        @Query("where") where: String,
        @Query("limit") limit: Int = PAGE_SIZE,
        @Query("offset") offset: Int = 0,
        @Query("select") select: String = SELECTED_FIELDS
    ): StationPageDto

    companion object {
        const val BASE_URL = "https://data.economie.gouv.fr/"
        const val PAGE_SIZE = 100
        const val MAX_RESULTS = 10_000

        /** On ne demande que les champs utiles : réponse plus légère. */
        private const val SELECTED_FIELDS =
            "id,geom,adresse,ville,cp,pop,horaires,horaires_automate_24_24,services_service," +
                "carburants_rupture_temporaire,gazole_prix,gazole_maj,sp95_prix,sp95_maj," +
                "sp98_prix,sp98_maj,e10_prix,e10_maj,e85_prix,e85_maj,gplc_prix,gplc_maj"

        // Double.toString() utilise toujours le point décimal, quelle que soit la langue du téléphone
        fun whereInBounds(bounds: GeoBounds): String =
            "in_bbox(geom, ${bounds.south}, ${bounds.west}, ${bounds.north}, ${bounds.east})"

        fun whereAround(center: GeoPoint, radiusKm: Int): String =
            "within_distance(geom, geom'POINT(${center.longitude} ${center.latitude})', ${radiusKm}km)"
    }
}
