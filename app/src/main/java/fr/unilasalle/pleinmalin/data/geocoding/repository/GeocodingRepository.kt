package fr.unilasalle.pleinmalin.data.geocoding.repository

import fr.unilasalle.pleinmalin.data.geocoding.model.City

interface GeocodingRepository {
    /** Communes correspondant à [query] (nom ou code postal) ; liste vide si moins de 3 caractères. */
    suspend fun searchCities(query: String): List<City>
}
