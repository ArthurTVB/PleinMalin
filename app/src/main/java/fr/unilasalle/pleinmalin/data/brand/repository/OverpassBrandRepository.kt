package fr.unilasalle.pleinmalin.data.brand.repository

import android.util.Log
import fr.unilasalle.pleinmalin.data.brand.local.BrandDao
import fr.unilasalle.pleinmalin.data.brand.local.BrandEntity
import fr.unilasalle.pleinmalin.data.brand.mapper.toBrandEntities
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassApi
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassResponseDto
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException

/**
 * Enseignes via Overpass (OpenStreetMap), mises en cache dans Room pendant 30 jours.
 * @param apis serveur principal puis miroirs, essayés dans l'ordre
 * @param clock source de l'heure (remplaçable dans les tests)
 */
class OverpassBrandRepository(
    private val apis: List<OverpassApi>,
    private val dao: BrandDao,
    private val clock: () -> Long = System::currentTimeMillis
) : BrandRepository {

    override suspend fun fetchMissingBrands(bounds: GeoBounds, stationIds: List<Long>) {
        if (stationIds.isEmpty()) return
        // Zone trop grande : requête trop lourde pour Overpass, on attend que l'utilisateur zoome
        if (bounds.north - bounds.south > MAX_SPAN_DEGREES || bounds.east - bounds.west > MAX_SPAN_DEGREES) return

        val now = clock()
        val known = dao.getKnownStationIds(stationIds, since = now - CACHE_DURATION_MS).toSet()
        val missing = stationIds.filterNot { it in known }
        if (missing.isEmpty()) return

        val response = queryWithFallback(OverpassApi.fuelStationsQuery(bounds))
        val found = response.elements.flatMap { it.toBrandEntities(now) }
        val foundIds = found.map { it.stationId }.toSet()
        // Stations absentes d'OSM : mémorisées "sans enseigne" pour ne pas les redemander
        val notFound = missing.filterNot { it in foundIds }.map { BrandEntity(it, null, null, now) }
        dao.upsertAll(found + notFound)
    }

    override suspend fun getKnownBrandNames(): List<String> = dao.getAllBrandNames()

    /** Essaie chaque serveur ; relance la dernière erreur si tous échouent. */
    private suspend fun queryWithFallback(query: String): OverpassResponseDto {
        var lastError: Exception? = null
        for (api in apis) {
            try {
                return api.query(query)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Serveur Overpass indisponible, essai du suivant", e)
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("Aucun serveur Overpass configuré")
    }

    private companion object {
        const val TAG = "OverpassBrandRepo"
        const val MAX_SPAN_DEGREES = 1.0
        val CACHE_DURATION_MS = TimeUnit.DAYS.toMillis(30)
    }
}
