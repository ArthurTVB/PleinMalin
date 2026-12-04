package fr.unilasalle.pleinmalin.data.vehicle.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {

    @Query("SELECT * FROM vehicles ORDER BY createdAt")
    fun observeAll(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE isCurrent = 1 LIMIT 1")
    fun observeCurrent(): Flow<VehicleEntity?>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun getById(id: Long): VehicleEntity?

    @Query("SELECT COUNT(*) FROM vehicles")
    suspend fun count(): Int

    @Insert
    suspend fun insert(vehicle: VehicleEntity): Long

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE vehicles SET isCurrent = (id = :id)")
    suspend fun markOnlyCurrent(id: Long)

    /** Le plus ancien véhicule restant devient le véhicule actuel (après une suppression). */
    @Query("UPDATE vehicles SET isCurrent = 1 WHERE id = (SELECT id FROM vehicles ORDER BY createdAt LIMIT 1)")
    suspend fun promoteOldest()

    /**
     * Suppression cohérente : si on supprime le véhicule actuel, un autre prend sa place.
     * @Transaction : les deux requêtes passent ensemble ou pas du tout.
     */
    @Transaction
    suspend fun deleteKeepingACurrent(id: Long) {
        val wasCurrent = getById(id)?.isCurrent == true
        deleteById(id)
        if (wasCurrent) promoteOldest()
    }

    /** Ajout cohérent : le premier véhicule (ou celui demandé) devient le véhicule actuel. */
    @Transaction
    suspend fun insertWithCurrent(vehicle: VehicleEntity, makeCurrent: Boolean): Long {
        val shouldBeCurrent = makeCurrent || count() == 0
        val id = insert(vehicle.copy(isCurrent = false))
        if (shouldBeCurrent) markOnlyCurrent(id)
        return id
    }
}
