package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Faux repository en mémoire, avec les mêmes règles que Room (un seul véhicule actuel). */
class FakeVehicleRepository(initial: List<Vehicle> = emptyList()) : VehicleRepository {

    val vehicles = MutableStateFlow(initial)
    var failOnSave = false
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1

    override fun observeVehicles(): Flow<List<Vehicle>> = vehicles

    override fun observeCurrentVehicle(): Flow<Vehicle?> = vehicles.map { list -> list.firstOrNull { it.isCurrent } }

    override suspend fun getVehicle(id: Long): Vehicle? = vehicles.value.firstOrNull { it.id == id }

    override suspend fun add(draft: VehicleDraft, makeCurrent: Boolean): Long {
        if (failOnSave) error("Échec simulé")
        val id = nextId++
        val current = makeCurrent || vehicles.value.isEmpty()
        val vehicle = Vehicle(id, draft.name, draft.fuels, draft.tankCapacityLiters, draft.consumptionLitersPer100Km, current)
        vehicles.value = vehicles.value.map { if (current) it.copy(isCurrent = false) else it } + vehicle
        return id
    }

    override suspend fun update(id: Long, draft: VehicleDraft) {
        if (failOnSave) error("Échec simulé")
        vehicles.value = vehicles.value.map {
            if (it.id == id) it.copy(
                name = draft.name, fuels = draft.fuels,
                tankCapacityLiters = draft.tankCapacityLiters,
                consumptionLitersPer100Km = draft.consumptionLitersPer100Km
            ) else it
        }
    }

    override suspend fun delete(id: Long) {
        val wasCurrent = vehicles.value.firstOrNull { it.id == id }?.isCurrent == true
        val remaining = vehicles.value.filterNot { it.id == id }
        vehicles.value = if (wasCurrent && remaining.isNotEmpty()) {
            listOf(remaining.first().copy(isCurrent = true)) + remaining.drop(1)
        } else remaining
    }

    override suspend fun setCurrent(id: Long) {
        vehicles.value = vehicles.value.map { it.copy(isCurrent = it.id == id) }
    }
}
