package fr.unilasalle.pleinmalin.data.vehicle.mapper

import fr.unilasalle.pleinmalin.data.vehicle.local.VehicleEntity
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft

fun VehicleEntity.toVehicle(): Vehicle = Vehicle(
    id = id,
    name = name,
    fuels = fuels,
    tankCapacityLiters = tankCapacityLiters,
    consumptionLitersPer100Km = consumptionLitersPer100Km,
    isCurrent = isCurrent
)

fun List<VehicleEntity>.toVehicles(): List<Vehicle> = map { it.toVehicle() }

/** Formulaire → nouvelle ligne (id généré par Room, nom nettoyé). */
fun VehicleDraft.toEntity(createdAt: Long): VehicleEntity = VehicleEntity(
    name = name.trim(),
    fuels = fuels.distinct(),
    tankCapacityLiters = tankCapacityLiters,
    consumptionLitersPer100Km = consumptionLitersPer100Km,
    isCurrent = false,
    createdAt = createdAt
)
