package fr.unilasalle.pleinmalin.data.geocoding.mapper

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.geocoding.model.City
import fr.unilasalle.pleinmalin.data.geocoding.remote.GeocodingFeatureDto

/** Résultat GeoJSON → commune ; null si incomplet. */
fun GeocodingFeatureDto.toCity(): City? {
    val longitude = geometry.coordinates.getOrNull(0) ?: return null
    val latitude = geometry.coordinates.getOrNull(1) ?: return null
    val name = properties.name?.takeIf { it.isNotBlank() } ?: return null
    return City(
        inseeCode = properties.citycode.orEmpty(),
        name = name,
        postalCode = properties.postcode.orEmpty(),
        context = properties.context.orEmpty(),
        location = GeoPoint(latitude, longitude)
    )
}
