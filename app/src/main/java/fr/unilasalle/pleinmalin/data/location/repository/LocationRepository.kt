package fr.unilasalle.pleinmalin.data.location.repository

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint

interface LocationRepository {
    fun hasPermission(): Boolean

    /**
     * Position actuelle de l'utilisateur.
     * @throws fr.unilasalle.pleinmalin.data.location.model.LocationPermissionException
     * @throws fr.unilasalle.pleinmalin.data.location.model.LocationUnavailableException
     */
    suspend fun getCurrentLocation(): GeoPoint
}
