package fr.unilasalle.pleinmalin.ui.vehicles

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.FakeVehicleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VehiclesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val megane = Vehicle(1, "Megane", listOf(FuelType.GAZOLE), 60, 5.0, isCurrent = true)
    private val suv = Vehicle(2, "SUV", listOf(FuelType.E10), 45, 7.5, isCurrent = false)
    private val repository = FakeVehicleRepository(listOf(megane, suv))

    @Test
    fun startsLoadingThenShowsVehicles() = runTest {
        val vm = VehiclesViewModel(repository)
        val states = collectInBackground(vm.uiState)
        assertTrue(states.first().isLoading)
        assertFalse(states.last().isLoading)
        assertEquals(listOf("Megane", "SUV"), states.last().vehicles.map { it.name })
    }

    @Test
    fun deletionNeedsConfirmation() = runTest {
        val vm = VehiclesViewModel(repository)
        collectInBackground(vm.uiState)

        vm.onDeleteRequest(suv)
        assertEquals(suv, vm.uiState.value.pendingDeletion)
        assertEquals(2, repository.vehicles.value.size)   // pas encore supprimé

        vm.onDeleteConfirm()
        assertNull(vm.uiState.value.pendingDeletion)
        assertEquals(listOf("Megane"), vm.uiState.value.vehicles.map { it.name })
    }

    @Test
    fun dismissingTheDialogKeepsTheVehicle() = runTest {
        val vm = VehiclesViewModel(repository)
        collectInBackground(vm.uiState)
        vm.onDeleteRequest(megane)
        vm.onDeleteDismiss()
        vm.onDeleteConfirm()   // sans demande en attente : ne fait rien
        assertEquals(2, vm.uiState.value.vehicles.size)
    }

    @Test
    fun choosingTheCurrentVehicle() = runTest {
        val vm = VehiclesViewModel(repository)
        collectInBackground(vm.uiState)
        vm.onSetCurrent(suv.id)
        assertEquals(listOf(false, true), vm.uiState.value.vehicles.map { it.isCurrent })
    }
}
