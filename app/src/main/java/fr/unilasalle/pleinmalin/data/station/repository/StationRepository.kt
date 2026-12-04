package fr.unilasalle.pleinmalin.data.station.repository

import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.station.model.Station
import kotlinx.coroutines.flow.Flow

/**
 * Contrat d'accès aux stations.
 * Les écrans OBSERVENT le cache local (Flow) et demandent un RAFRAÎCHISSEMENT réseau à part :
 * sans réseau, les dernières données connues restent affichées.
 */
interface StationRepository {
    fun observeStationsIn(bounds: GeoBounds): Flow<List<Station>>

    /** Stations à moins de [radiusKm] de [center], triées de la plus proche à la plus éloignée. */
    fun observeStationsAround(center: GeoPoint, radiusKm: Int): Flow<List<Station>>

    fun observeStation(id: Long): Flow<Station?>

    fun observeFavorites(): Flow<List<Station>>

    /** Télécharge les stations de la zone (prix) ; l'enseigne arrive ensuite en arrière-plan. */
    suspend fun refreshStationsIn(bounds: GeoBounds, maxResults: Int = DEFAULT_MAX_RESULTS): Int

    suspend fun refreshStationsAround(center: GeoPoint, radiusKm: Int): Int

    suspend fun setFavorite(stationId: Long, favorite: Boolean)

    companion object {
        const val DEFAULT_MAX_RESULTS = 1_000
    }
}
