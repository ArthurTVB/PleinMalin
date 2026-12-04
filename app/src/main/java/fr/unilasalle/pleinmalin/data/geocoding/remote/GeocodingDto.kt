package fr.unilasalle.pleinmalin.data.geocoding.remote

import kotlinx.serialization.Serializable

/** Réponse GeoJSON du service de géocodage de l'IGN. */
@Serializable
data class GeocodingResponseDto(val features: List<GeocodingFeatureDto> = emptyList())

@Serializable
data class GeocodingFeatureDto(
    val geometry: GeocodingGeometryDto,
    val properties: GeocodingPropertiesDto
)

/** coordinates = [longitude, latitude] (ordre GeoJSON) */
@Serializable
data class GeocodingGeometryDto(val coordinates: List<Double> = emptyList())

@Serializable
data class GeocodingPropertiesDto(
    val name: String? = null,
    val postcode: String? = null,
    /** ex. "80, Somme, Hauts-de-France" */
    val context: String? = null,
    val citycode: String? = null
)
