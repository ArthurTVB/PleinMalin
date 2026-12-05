package fr.unilasalle.pleinmalin.data.brand.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandLogoDao {

    @Query("SELECT * FROM brand_logos WHERE fileName IS NOT NULL")
    fun observeLogos(): Flow<List<BrandLogoEntity>>

    @Query("SELECT wikidataId FROM brand_logos WHERE wikidataId IN (:ids)")
    suspend fun getKnownIds(ids: List<String>): List<String>

    @Upsert
    suspend fun upsertAll(logos: List<BrandLogoEntity>)

    /** Import des données embarquées : ne remplace jamais une donnée déjà présente. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoringExisting(logos: List<BrandLogoEntity>)
}
