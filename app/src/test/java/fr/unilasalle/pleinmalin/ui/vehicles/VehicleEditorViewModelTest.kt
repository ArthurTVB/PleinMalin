package fr.unilasalle.pleinmalin.ui.vehicles

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.FakeVehicleRepository
import fr.unilasalle.pleinmalin.ui.vehicles.editor.VehicleEditorEvent
import fr.unilasalle.pleinmalin.ui.vehicles.editor.VehicleEditorViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VehicleEditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val megane = Vehicle(1, "Megane", listOf(FuelType.GAZOLE), 60, 5.0, isCurrent = true)

    @Test
    fun invalidFormIsNotSaved() = runTest {
        val repository = FakeVehicleRepository()
        val vm = VehicleEditorViewModel(vehicleId = null, repository = repository)
        val events = collectInBackground(vm.events)
        vm.save()
        assertTrue(vm.uiState.value.form.showErrors)
        assertTrue(repository.vehicles.value.isEmpty())
        assertTrue(events.isEmpty())
    }

    @Test
    fun addingAVehicleAsCurrent() = runTest {
        val repository = FakeVehicleRepository(listOf(megane))
        val vm = VehicleEditorViewModel(vehicleId = null, repository = repository)
        val events = collectInBackground(vm.events)
        vm.onNameChange("SUV")
        vm.onFuelToggle(FuelType.E10)
        vm.onMakeCurrentChange(true)
        vm.save()

        assertEquals(listOf(VehicleEditorEvent.Saved), events)
        assertEquals("SUV", repository.vehicles.value.single { it.isCurrent }.name)
    }

    @Test
    fun editingLoadsThenUpdatesTheVehicle() = runTest {
        val repository = FakeVehicleRepository(listOf(megane))
        val vm = VehicleEditorViewModel(vehicleId = 1, repository = repository)
        assertTrue(vm.uiState.value.isEditing)
        assertFalse(vm.uiState.value.isLoading)
        assertEquals("Megane", vm.uiState.value.form.name)

        vm.onTankChange("55")
        vm.save()
        assertEquals(55, repository.vehicles.value.single().tankCapacityLiters)
        assertTrue(repository.vehicles.value.single().isCurrent)   // statut conservé
    }

    @Test
    fun unknownVehicleSendsNotFound() = runTest {
        val vm = VehicleEditorViewModel(vehicleId = 42, repository = FakeVehicleRepository())
        val events = collectInBackground(vm.events)
        assertEquals(listOf(VehicleEditorEvent.NotFound), events)
    }

    @Test
    fun saveFailureIsShown() = runTest {
        val repository = FakeVehicleRepository(listOf(megane)).apply { failOnSave = true }
        val vm = VehicleEditorViewModel(vehicleId = 1, repository = repository)
        vm.save()
        assertTrue(vm.uiState.value.saveFailed)
        assertFalse(vm.uiState.value.isSaving)
    }
}
