package fr.unilasalle.pleinmalin.data.vehicle.repository

import fr.unilasalle.pleinmalin.data.vehicle.local.VehicleDao
import fr.unilasalle.pleinmalin.data.vehicle.mapper.toEntity
import fr.unilasalle.pleinmalin.data.vehicle.mapper.toVehicle
import fr.unilasalle.pleinmalin.data.vehicle.mapper.toVehicles
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Implémentation Room : les véhicules restent sur le téléphone, sans compte ni réseau. */
class RoomVehicleRepository(
    private val dao: VehicleDao,
    private val clock: () -> Long = System::currentTimeMillis
) : VehicleRepository {

    override fun observeVehicles(): Flow<List<Vehicle>> = dao.observeAll().map { it.toVehicles() }

    override fun observeCurrentVehicle(): Flow<Vehicle?> = dao.observeCurrent().map { it?.toVehicle() }

    override suspend fun getVehicle(id: Long): Vehicle? = dao.getById(id)?.toVehicle()

    override suspend fun add(draft: VehicleDraft, makeCurrent: Boolean): Long =
        dao.insertWithCurrent(draft.toEntity(createdAt = clock()), makeCurrent)

    override suspend fun update(id: Long, draft: VehicleDraft) {
        val existing = dao.getById(id) ?: return
        // On garde l'id, la date de création et le statut "actuel"
        dao.update(
            draft.toEntity(createdAt = existing.createdAt).copy(id = id, isCurrent = existing.isCurrent)
        )
    }

    override suspend fun delete(id: Long) = dao.deleteKeepingACurrent(id)

    override suspend fun setCurrent(id: Long) = dao.markOnlyCurrent(id)
}
