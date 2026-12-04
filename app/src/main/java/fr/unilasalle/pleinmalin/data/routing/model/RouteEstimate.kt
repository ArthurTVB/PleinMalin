package fr.unilasalle.pleinmalin.data.routing.model

/**
 * Trajet jusqu'à une station.
 * @param isApproximate vrai si l'itinéraire routier n'a pas pu être calculé (estimation à vol d'oiseau)
 */
data class RouteEstimate(
    val distanceKm: Double,
    val durationMinutes: Int,
    val isApproximate: Boolean
)
