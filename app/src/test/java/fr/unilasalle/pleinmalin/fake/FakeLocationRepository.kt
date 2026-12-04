package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.location.model.LocationPermissionException
import fr.unilasalle.pleinmalin.data.location.model.LocationUnavailableException
import fr.unilasalle.pleinmalin.data.location.repository.LocationRepository

class FakeLocationRepository(
    var location: GeoPoint? = GeoPoint(49.8941, 2.2957),
    var permissionGranted: Boolean = true
) : LocationRepository {
    override fun hasPermission() = permissionGranted
    override suspend fun getCurrentLocation(): GeoPoint {
        if (!permissionGranted) throw LocationPermissionException()
        return location ?: throw LocationUnavailableException()
    }
}
