package fr.unilasalle.pleinmalin.data.vehicle.repository

import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft
import kotlinx.coroutines.flow.Flow

/** Contrat d'accès aux véhicules de l'utilisateur. */
interface VehicleRepository {
    fun observeVehicles(): Flow<List<Vehicle>>

    /** Le véhicule de référence (null tant qu'aucun véhicule n'est enregistré). */
    fun observeCurrentVehicle(): Flow<Vehicle?>

    suspend fun getVehicle(id: Long): Vehicle?

    /** Ajoute un véhicule ; le premier devient automatiquement le véhicule actuel. */
    suspend fun add(draft: VehicleDraft, makeCurrent: Boolean = false): Long

    suspend fun update(id: Long, draft: VehicleDraft)

    suspend fun delete(id: Long)

    suspend fun setCurrent(id: Long)
}
