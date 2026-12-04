package fr.unilasalle.pleinmalin.data.station.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Page de résultats de l'API (format Opendatasoft "records"). */
@Serializable
data class StationPageDto(
    @SerialName("total_count") val totalCount: Int = 0,
    val results: List<StationDto> = emptyList()
)

/**
 * DTO : reproduit le JSON du jeu de données "prix des carburants en France - flux instantané v2".
 * Tous les champs sauf l'id peuvent manquer : le serveur n'est pas une source de confiance.
 * Certains champs ont un format variable (liste ou texte) : on les lit en JsonElement.
 */
@Serializable
data class StationDto(
    val id: Long,
    val geom: GeomDto? = null,
    val adresse: String? = null,
    val ville: String? = null,
    val cp: String? = null,
    /** "R" = route, "A" = autoroute */
    val pop: String? = null,
    /** Horaires : texte contenant lui-même du JSON (voir OpeningHoursParser) */
    val horaires: String? = null,
    @SerialName("horaires_automate_24_24") val automate24h: String? = null,
    @SerialName("services_service") val services: JsonElement? = null,
    @SerialName("carburants_rupture_temporaire") val temporaryShortage: String? = null,
    @SerialName("gazole_prix") val gazolePrice: Double? = null,
    @SerialName("gazole_maj") val gazoleUpdate: String? = null,
    @SerialName("sp95_prix") val sp95Price: Double? = null,
    @SerialName("sp95_maj") val sp95Update: String? = null,
    @SerialName("sp98_prix") val sp98Price: Double? = null,
    @SerialName("sp98_maj") val sp98Update: String? = null,
    @SerialName("e10_prix") val e10Price: Double? = null,
    @SerialName("e10_maj") val e10Update: String? = null,
    @SerialName("e85_prix") val e85Price: Double? = null,
    @SerialName("e85_maj") val e85Update: String? = null,
    @SerialName("gplc_prix") val gplcPrice: Double? = null,
    @SerialName("gplc_maj") val gplcUpdate: String? = null
)

@Serializable
data class GeomDto(val lat: Double, val lon: Double)
