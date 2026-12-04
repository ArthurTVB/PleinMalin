package fr.unilasalle.pleinmalin.data.brand.remote

import kotlinx.serialization.Serializable

/** Réponse Overpass : liste d'éléments OpenStreetMap avec leurs tags. */
@Serializable
data class OverpassResponseDto(val elements: List<OverpassElementDto> = emptyList())

@Serializable
data class OverpassElementDto(
    val id: Long,
    val tags: Map<String, String> = emptyMap()
)
