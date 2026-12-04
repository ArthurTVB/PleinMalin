package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.common.util.distanceKmTo
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.station.repository.StationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Faux repository : [cache] joue le rôle de Room, [serverStations] celui de l'API.
 * Un rafraîchissement copie le "serveur" dans le "cache", ou échoue si [refreshError] est défini.
 */
class FakeStationRepository(initialCache: List<Station> = emptyList()) : StationRepository {

    val cache = MutableStateFlow(initialCache)
    var serverStations: List<Station> = initialCache
    var refreshError: Exception? = null
    var refreshCount = 0

    override fun observeStationsIn(bounds: GeoBounds): Flow<List<Station>> =
        cache.map { list -> list.filter { it.location in bounds } }

    override fun observeStationsAround(center: GeoPoint, radiusKm: Int): Flow<List<Station>> =
        cache.map { list ->
            list.filter { center.distanceKmTo(it.location) <= radiusKm }.sortedBy { center.distanceKmTo(it.location) }
        }

    override fun observeStation(id: Long): Flow<Station?> = cache.map { list -> list.firstOrNull { it.id == id } }

    override fun observeFavorites(): Flow<List<Station>> = cache.map { list -> list.filter { it.isFavorite } }

    override suspend fun refreshStationsIn(bounds: GeoBounds, maxResults: Int): Int = refresh()

    override suspend fun refreshStationsAround(center: GeoPoint, radiusKm: Int): Int = refresh()

    private fun refresh(): Int {
        refreshCount++
        refreshError?.let { throw it }
        cache.value = serverStations
        return serverStations.size
    }

    override suspend fun setFavorite(stationId: Long, favorite: Boolean) {
        cache.value = cache.value.map { if (it.id == stationId) it.copy(isFavorite = favorite) else it }
    }
}
