package fr.unilasalle.pleinmalin.data.routing.repository

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate

interface RouteRepository {
    /** Distance et durée en voiture ; ne lève pas d'erreur (repli sur une estimation). */
    suspend fun estimate(from: GeoPoint, to: GeoPoint): RouteEstimate
}
