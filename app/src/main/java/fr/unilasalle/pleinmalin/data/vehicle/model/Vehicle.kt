package fr.unilasalle.pleinmalin.data.vehicle.model

import fr.unilasalle.pleinmalin.data.fuel.model.FuelType

/** Véhicule de l'utilisateur, utilisé pour les prix affichés et les calculs de coût. */
data class Vehicle(
    val id: Long,
    val name: String,
    /** Carburants acceptés, par ordre de préférence */
    val fuels: List<FuelType>,
    val tankCapacityLiters: Int,
    val consumptionLitersPer100Km: Double,
    val isCurrent: Boolean
) {
    /** Autonomie théorique avec un plein, en km. */
    val rangeKm: Int get() = (tankCapacityLiters / consumptionLitersPer100Km * 100).toInt()
}

/** Données saisies dans le formulaire (pas encore d'id). */
data class VehicleDraft(
    val name: String,
    val fuels: List<FuelType>,
    val tankCapacityLiters: Int,
    val consumptionLitersPer100Km: Double
) {
    init {
        require(name.isNotBlank()) { "Le nom du véhicule est obligatoire" }
        require(fuels.isNotEmpty()) { "Au moins un carburant est obligatoire" }
        require(tankCapacityLiters in TANK_RANGE) { "Réservoir hors limites : $tankCapacityLiters L" }
        require(consumptionLitersPer100Km in CONSUMPTION_RANGE) { "Consommation hors limites : $consumptionLitersPer100Km" }
    }

    companion object {
        val TANK_RANGE = 10..200
        val CONSUMPTION_RANGE = 1.0..40.0
    }
}
