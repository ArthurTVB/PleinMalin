package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.geocoding.model.City
import fr.unilasalle.pleinmalin.data.geocoding.repository.GeocodingRepository

class FakeGeocodingRepository : GeocodingRepository {
    val lille = City("59350", "Lille", "59000", "59, Nord, Hauts-de-France", GeoPoint(50.6292, 3.0573))
    var error: Exception? = null
    override suspend fun searchCities(query: String): List<City> {
        error?.let { throw it }
        return if (query.startsWith("Lil", ignoreCase = true)) listOf(lille) else emptyList()
    }
}
