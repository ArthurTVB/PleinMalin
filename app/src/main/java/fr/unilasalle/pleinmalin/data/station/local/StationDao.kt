package fr.unilasalle.pleinmalin.data.station.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Colonnes communes : la station + son enseigne (si connue) + favori oui/non. */
private const val SELECT_ROWS = """
    SELECT s.*, b.name AS brandName, b.wikidataId AS brandWikidataId,
           (f.stationId IS NOT NULL) AS isFavorite
    FROM stations s
    LEFT JOIN brands b ON b.stationId = s.id
    LEFT JOIN favorite_stations f ON f.stationId = s.id
"""

@Dao
interface StationDao {

    @Query("$SELECT_ROWS WHERE s.latitude BETWEEN :south AND :north AND s.longitude BETWEEN :west AND :east")
    fun observeInBounds(south: Double, west: Double, north: Double, east: Double): Flow<List<StationRow>>

    @Query("$SELECT_ROWS WHERE s.id = :id")
    fun observeById(id: Long): Flow<StationRow?>

    @Query("$SELECT_ROWS WHERE f.stationId IS NOT NULL ORDER BY f.addedAt DESC")
    fun observeFavorites(): Flow<List<StationRow>>

    /** Insère ou remplace (même id) : le cache garde toujours la version la plus récente. */
    @Upsert
    suspend fun upsertAll(stations: List<StationEntity>)

    /** Nettoyage : stations anciennes et non favorites. */
    @Query("DELETE FROM stations WHERE fetchedAt < :olderThan AND id NOT IN (SELECT stationId FROM favorite_stations)")
    suspend fun deleteStale(olderThan: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoriteStationEntity)

    // :stationId est un paramètre lié par Room : pas d'injection SQL possible
    @Query("DELETE FROM favorite_stations WHERE stationId = :stationId")
    suspend fun removeFavorite(stationId: Long)
}
