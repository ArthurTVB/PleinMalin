package fr.unilasalle.pleinmalin.data.brand.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Service de requêtes SPARQL de Wikidata (gratuit, sans clé).
 * Sert à trouver le logo (propriété P154) d'une marque à partir de son identifiant Wikidata,
 * fourni par OpenStreetMap (tag "brand:wikidata").
 */
interface WikidataApi {

    @GET("sparql")
    suspend fun query(
        @Query("query") sparql: String,
        @Query("format") format: String = "json"
    ): SparqlResponseDto

    companion object {
        const val BASE_URL = "https://query.wikidata.org/"

        /** Logos de plusieurs marques en une seule requête. */
        fun logosQuery(wikidataIds: Collection<String>): String =
            "SELECT ?item ?logo WHERE { VALUES ?item { ${wikidataIds.joinToString(" ") { "wd:$it" }} } ?item wdt:P154 ?logo }"
    }
}

@Serializable
data class SparqlResponseDto(val results: SparqlResultsDto = SparqlResultsDto())

@Serializable
data class SparqlResultsDto(val bindings: List<Map<String, SparqlValueDto>> = emptyList())

@Serializable
data class SparqlValueDto(val value: String)
