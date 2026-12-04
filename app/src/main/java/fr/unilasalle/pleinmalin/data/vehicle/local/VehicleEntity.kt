package fr.unilasalle.pleinmalin.data.vehicle.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType

/**
 * Table des véhicules de l'utilisateur.
 * fuels est ordonné par préférence (le 1er disponible en station est utilisé pour les calculs).
 * Un seul véhicule a isCurrent = true : c'est le référentiel du reste de l'application.
 */
@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val fuels: List<FuelType>,
    val tankCapacityLiters: Int,
    val consumptionLitersPer100Km: Double,
    val isCurrent: Boolean,
    val createdAt: Long
)
