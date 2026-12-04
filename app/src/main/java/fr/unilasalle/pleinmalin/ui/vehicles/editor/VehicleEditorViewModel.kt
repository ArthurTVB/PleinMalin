package fr.unilasalle.pleinmalin.ui.vehicles.editor

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import fr.unilasalle.pleinmalin.ui.navigation.Destination
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleFormState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Ajout ou modification d'un véhicule.
 * @param vehicleId reçu de l'écran "Mes véhicules" via la route de navigation (null = ajout)
 */
class VehicleEditorViewModel(
    private val vehicleId: Long?,
    private val repository: VehicleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VehicleEditorUiState(isEditing = vehicleId != null, isLoading = vehicleId != null))
    val uiState: StateFlow<VehicleEditorUiState> = _uiState.asStateFlow()

    // Channel : chaque événement n'est reçu qu'une fois (pas rejoué après rotation)
    private val _events = Channel<VehicleEditorEvent>(Channel.BUFFERED)
    val events: Flow<VehicleEditorEvent> = _events.receiveAsFlow()

    init {
        if (vehicleId != null) loadVehicle(vehicleId)
    }

    private fun loadVehicle(id: Long) {
        viewModelScope.launch {
            val vehicle = repository.getVehicle(id)
            if (vehicle == null) {
                _events.send(VehicleEditorEvent.NotFound)
            } else {
                _uiState.update { it.copy(isLoading = false, form = VehicleFormState.from(vehicle)) }
            }
        }
    }

    fun onNameChange(value: String) = updateForm { it.withName(value) }
    fun onFuelToggle(fuel: FuelType) = updateForm { it.toggleFuel(fuel) }
    fun onTankChange(value: String) = updateForm { it.withTankCapacity(value) }
    fun onConsumptionChange(value: String) = updateForm { it.withConsumption(value) }

    fun onMakeCurrentChange(value: Boolean) {
        _uiState.update { it.copy(makeCurrent = value) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isLoading) return
        val draft = state.form.toDraftOrNull()
        if (draft == null) {
            // Formulaire invalide : on affiche les erreurs, rien n'est enregistré
            updateForm { it.copy(showErrors = true) }
            return
        }
        _uiState.update { it.copy(isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                if (vehicleId != null) repository.update(vehicleId, draft)
                else repository.add(draft, makeCurrent = state.makeCurrent)
                _events.send(VehicleEditorEvent.Saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Enregistrement du véhicule impossible", e)
                _uiState.update { it.copy(isSaving = false, saveFailed = true) }
            }
        }
    }

    private fun updateForm(transform: (VehicleFormState) -> VehicleFormState) {
        _uiState.update { it.copy(form = transform(it.form)) }
    }

    companion object {
        private const val TAG = "VehicleEditorViewModel"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                // L'argument de navigation est lu ici : le ViewModel reste testable sans Android
                val route = createSavedStateHandle().toRoute<Destination.VehicleEditor>()
                VehicleEditorViewModel(route.vehicleId, pleinMalinApplication().container.vehicleRepository)
            }
        }
    }
}
