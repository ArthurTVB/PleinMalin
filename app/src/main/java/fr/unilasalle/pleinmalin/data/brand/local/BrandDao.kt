package fr.unilasalle.pleinmalin.data.brand.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface BrandDao {

    /** Parmi ces stations, celles dont l'enseigne a déjà été cherchée récemment. */
    @Query("SELECT stationId FROM brands WHERE stationId IN (:stationIds) AND fetchedAt >= :since")
    suspend fun getKnownStationIds(stationIds: List<Long>, since: Long): List<Long>

    @Upsert
    suspend fun upsertAll(brands: List<BrandEntity>)

    /** Import des enseignes embarquées : une donnée plus récente venue d'Overpass est conservée. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoringExisting(brands: List<BrandEntity>)

    /** Toutes les enseignes connues, pour proposer les filtres et le choix d'enseigne favorite. */
    @Query("SELECT DISTINCT name FROM brands WHERE name IS NOT NULL ORDER BY name COLLATE NOCASE")
    suspend fun getAllBrandNames(): List<String>
}
