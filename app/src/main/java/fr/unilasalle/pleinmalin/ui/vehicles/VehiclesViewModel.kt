package fr.unilasalle.pleinmalin.ui.vehicles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VehiclesViewModel(private val repository: VehicleRepository) : ViewModel() {

    private val pendingDeletion = MutableStateFlow<Vehicle?>(null)

    // combine : liste Room + suppression en attente → un seul état pour l'écran.
    // Toute modification en base (ajout, suppression, véhicule actuel) se répercute seule.
    val uiState: StateFlow<VehiclesUiState> =
        combine(repository.observeVehicles(), pendingDeletion) { vehicles, pending ->
            VehiclesUiState(isLoading = false, vehicles = vehicles, pendingDeletion = pending)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VehiclesUiState())

    fun onSetCurrent(vehicleId: Long) {
        viewModelScope.launch { repository.setCurrent(vehicleId) }
    }

    /** Première étape : on demande confirmation avant de supprimer. */
    fun onDeleteRequest(vehicle: Vehicle) {
        pendingDeletion.value = vehicle
    }

    fun onDeleteDismiss() {
        pendingDeletion.value = null
    }

    fun onDeleteConfirm() {
        val vehicle = pendingDeletion.value ?: return
        pendingDeletion.value = null
        viewModelScope.launch { repository.delete(vehicle.id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { VehiclesViewModel(pleinMalinApplication().container.vehicleRepository) }
        }
    }
}
