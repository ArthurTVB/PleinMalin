package fr.unilasalle.pleinmalin.data.geocoding.model

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint

/** Commune proposée par la recherche de la carte. */
data class City(
    val inseeCode: String,
    val name: String,
    val postalCode: String,
    /** Département et région, pour distinguer deux communes homonymes */
    val context: String,
    val location: GeoPoint
)
