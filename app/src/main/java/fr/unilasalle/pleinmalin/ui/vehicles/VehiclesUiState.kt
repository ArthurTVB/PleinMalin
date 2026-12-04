package fr.unilasalle.pleinmalin.ui.vehicles

import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle

/**
 * État de l'écran "Mes véhicules".
 * @param pendingDeletion véhicule dont la suppression attend une confirmation (boîte de dialogue)
 */
data class VehiclesUiState(
    val isLoading: Boolean = true,
    val vehicles: List<Vehicle> = emptyList(),
    val pendingDeletion: Vehicle? = null
)
