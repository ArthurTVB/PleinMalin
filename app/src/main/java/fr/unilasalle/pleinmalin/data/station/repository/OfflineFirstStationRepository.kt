package fr.unilasalle.pleinmalin.data.station.repository

import android.util.Log
import fr.unilasalle.pleinmalin.data.brand.repository.BrandRepository
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.common.util.distanceKmTo
import fr.unilasalle.pleinmalin.data.station.local.FavoriteStationEntity
import fr.unilasalle.pleinmalin.data.station.local.StationDao
import fr.unilasalle.pleinmalin.data.station.mapper.toEntity
import fr.unilasalle.pleinmalin.data.station.mapper.toStation
import fr.unilasalle.pleinmalin.data.station.mapper.toStations
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.station.remote.FuelPriceApi
import fr.unilasalle.pleinmalin.data.station.remote.StationDto
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Stratégie "offline-first" :
 * 1. l'UI observe toujours Room (source de vérité) ;
 * 2. un rafraîchissement télécharge l'API des prix et met Room à jour → l'UI se met à jour seule ;
 * 3. les enseignes (Overpass, plus lent et moins fiable) sont cherchées ensuite dans [externalScope],
 *    sans faire attendre l'écran ; un échec n'empêche pas d'afficher les prix.
 */
class OfflineFirstStationRepository(
    private val api: FuelPriceApi,
    private val dao: StationDao,
    private val brandRepository: BrandRepository,
    private val externalScope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis
) : StationRepository {

    override fun observeStationsIn(bounds: GeoBounds): Flow<List<Station>> =
        dao.observeInBounds(bounds.south, bounds.west, bounds.north, bounds.east)
            .map { it.toStations() }

    override fun observeStationsAround(center: GeoPoint, radiusKm: Int): Flow<List<Station>> =
        observeStationsIn(GeoBounds.around(center, radiusKm.toDouble())).map { stations ->
            // Le rectangle déborde du cercle dans les coins : on filtre sur la vraie distance
            stations
                .map { it to center.distanceKmTo(it.location) }
                .filter { (_, distance) -> distance <= radiusKm }
                .sortedBy { (_, distance) -> distance }
                .map { (station, _) -> station }
        }

    override fun observeStation(id: Long): Flow<Station?> =
        dao.observeById(id).map { it?.toStation() }

    override fun observeFavorites(): Flow<List<Station>> =
        dao.observeFavorites().map { it.toStations() }

    override suspend fun refreshStationsIn(bounds: GeoBounds, maxResults: Int): Int =
        refresh(FuelPriceApi.whereInBounds(bounds), bounds, maxResults)

    override suspend fun refreshStationsAround(center: GeoPoint, radiusKm: Int): Int =
        refresh(
            where = FuelPriceApi.whereAround(center, radiusKm),
            bounds = GeoBounds.around(center, radiusKm.toDouble()),
            maxResults = StationRepository.DEFAULT_MAX_RESULTS
        )

    override suspend fun setFavorite(stationId: Long, favorite: Boolean) {
        if (favorite) {
            dao.addFavorite(FavoriteStationEntity(stationId, addedAt = clock()))
        } else {
            dao.removeFavorite(stationId)
        }
    }

    private suspend fun refresh(where: String, bounds: GeoBounds, maxResults: Int): Int {
        val now = clock()
        val entities = fetchAllPages(where, maxResults).mapNotNull { it.toEntity(fetchedAt = now) }
        dao.upsertAll(entities)
        dao.deleteStale(olderThan = now - CACHE_DURATION_MS)

        val stationIds = entities.map { it.id }
        externalScope.launch {
            try {
                brandRepository.fetchMissingBrands(bounds, stationIds)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Non bloquant : les stations restent affichées sans logo, on réessaiera plus tard
                Log.w(TAG, "Enseignes indisponibles pour cette zone", e)
            }
        }
        return entities.size
    }

    /**
     * L'API renvoie 100 stations par page : la 1re page donne le total,
     * les suivantes sont demandées en parallèle (dans la limite de [maxResults]).
     */
    private suspend fun fetchAllPages(where: String, maxResults: Int): List<StationDto> = coroutineScope {
        val pageSize = FuelPriceApi.PAGE_SIZE
        val firstPage = api.getStations(where = where, limit = pageSize, offset = 0)
        val total = minOf(firstPage.totalCount, maxResults, FuelPriceApi.MAX_RESULTS)
        val otherPages = (pageSize until total step pageSize).map { offset ->
            async { api.getStations(where = where, limit = pageSize, offset = offset).results }
        }
        firstPage.results + otherPages.awaitAll().flatten()
    }

    private companion object {
        const val TAG = "StationRepository"
        /** Au-delà de 7 jours, une station non favorite est retirée du cache. */
        val CACHE_DURATION_MS = TimeUnit.DAYS.toMillis(7)
    }
}
