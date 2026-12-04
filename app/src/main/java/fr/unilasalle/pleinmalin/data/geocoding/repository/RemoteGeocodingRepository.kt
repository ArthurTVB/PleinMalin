package fr.unilasalle.pleinmalin.data.geocoding.repository

import fr.unilasalle.pleinmalin.data.geocoding.mapper.toCity
import fr.unilasalle.pleinmalin.data.geocoding.model.City
import fr.unilasalle.pleinmalin.data.geocoding.remote.GeocodingApi

class RemoteGeocodingRepository(private val api: GeocodingApi) : GeocodingRepository {

    override suspend fun searchCities(query: String): List<City> {
        val text = query.trim()
        // Le service exige au moins 3 caractères
        if (text.length < MIN_QUERY_LENGTH) return emptyList()
        return api.searchCities(text).features
            .mapNotNull { it.toCity() }
            .distinctBy { it.inseeCode to it.postalCode }
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
    }
}
