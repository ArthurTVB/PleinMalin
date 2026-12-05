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
import kotlinx.coroutines.delay

/**
 * Enseignes via Overpass (OpenStreetMap), mises en cache dans Room pendant 30 jours.
 * @param apis serveur principal puis miroirs, essayés dans l'ordre
 * @param logoRepository reçoit les identifiants Wikidata des marques trouvées (logos)
 * @param clock source de l'heure (remplaçable dans les tests)
 */
class OverpassBrandRepository(
    private val apis: List<OverpassApi>,
    private val dao: BrandDao,
    private val logoRepository: BrandLogoRepository? = null,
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

        // Logos des marques trouvées : bonus, un échec ne remet pas en cause les enseignes
        val wikidataIds = found.mapNotNull { it.wikidataId }.toSet()
        if (logoRepository != null && wikidataIds.isNotEmpty()) {
            try {
                logoRepository.fetchMissingLogos(wikidataIds)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Logos indisponibles", e)
            }
        }
    }

    override suspend fun getKnownBrandNames(): List<String> = dao.getAllBrandNames()

    /**
     * Essaie chaque serveur ; si tous échouent (serveurs saturés : erreur 502 fréquente),
     * recommence après une pause croissante. Relance la dernière erreur après le dernier essai.
     * Exécuté en arrière-plan : ces pauses ne bloquent jamais l'écran.
     */
    private suspend fun queryWithFallback(query: String): OverpassResponseDto {
        var lastError: Exception? = null
        RETRY_DELAYS_MS.forEachIndexed { round, pause ->
            if (pause > 0) delay(pause)
            for (api in apis) {
                try {
                    return api.query(query)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Serveur Overpass indisponible (essai ${round + 1}), passage au suivant", e)
                    lastError = e
                }
            }
        }
        throw lastError ?: IllegalStateException("Aucun serveur Overpass configuré")
    }

    private companion object {
        const val TAG = "OverpassBrandRepo"
        const val MAX_SPAN_DEGREES = 1.0
        /** Pause avant chaque série d'essais : immédiat, puis 5 s, puis 15 s. */
        val RETRY_DELAYS_MS = listOf(0L, 5_000L, 15_000L)
        val CACHE_DURATION_MS = TimeUnit.DAYS.toMillis(30)
    }
}
