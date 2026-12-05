package fr.unilasalle.pleinmalin.ui.home

import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.FakeLocationRepository
import fr.unilasalle.pleinmalin.fake.FakeProfileRepository
import fr.unilasalle.pleinmalin.fake.FakeRouteRepository
import fr.unilasalle.pleinmalin.fake.FakeStationRepository
import fr.unilasalle.pleinmalin.fake.FakeVehicleRepository
import fr.unilasalle.pleinmalin.fake.testStation
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profiles = FakeProfileRepository(UserProfile("Camille", null, 10, onboardingCompleted = true))
    private val vehicles = FakeVehicleRepository(listOf(Vehicle(1, "Megane", listOf(FuelType.E10), 50, 6.0, isCurrent = true)))
    private val stations = FakeStationRepository()
    private val location = FakeLocationRepository()
    private val routes = FakeRouteRepository()

    private fun viewModel() = HomeViewModel(
        profiles, vehicles, stations, location, routes, clock = { Instant.parse("2026-12-04T10:00:00Z") }
    )

    @Test
    fun locatesThenShowsNearestStationWithRoute() = runTest {
        stations.serverStations = listOf(testStation(1, prices = mapOf(FuelType.E10 to 1.849)))
        val vm = viewModel()
        collectInBackground(vm.uiState)

        val state = vm.uiState.value
        assertEquals("Camille", state.firstName)
        assertEquals(LocationStatus.AVAILABLE, state.locationStatus)
        assertEquals(1, stations.refreshCount)
        assertEquals(1L, state.nearest?.station?.id)
        assertEquals(4, state.nearest?.route?.durationMinutes)
        assertEquals(1.2, state.nearest!!.distanceKm, 0.0001)       // distance routière, pas à vol d'oiseau
        assertEquals(92.45, state.nearest!!.fullTankCost!!, 0.001)   // 50 L × 1,849 €
        assertFalse(state.isRefreshing)
    }

    @Test
    fun deniedPermissionIsReportedWithoutNetworkCall() = runTest {
        location.permissionGranted = false
        val vm = viewModel()
        collectInBackground(vm.uiState)
        assertEquals(LocationStatus.PERMISSION_DENIED, vm.uiState.value.locationStatus)
        assertEquals(0, stations.refreshCount)

        // L'utilisateur accorde la permission
        location.permissionGranted = true
        vm.onLocationPermissionResult(granted = true)
        assertEquals(LocationStatus.AVAILABLE, vm.uiState.value.locationStatus)
        assertEquals(1, stations.refreshCount)
    }

    @Test
    fun permissionGrantedInSystemSettingsIsDetectedOnResume() = runTest {
        location.permissionGranted = false
        val vm = viewModel()
        collectInBackground(vm.uiState)
        location.permissionGranted = true
        vm.onResume()
        assertEquals(LocationStatus.AVAILABLE, vm.uiState.value.locationStatus)
    }

    @Test
    fun unavailableLocation() = runTest {
        location.location = null
        val vm = viewModel()
        collectInBackground(vm.uiState)
        assertEquals(LocationStatus.UNAVAILABLE, vm.uiState.value.locationStatus)
    }

    @Test
    fun networkErrorKeepsCachedStationsAndShowsAnError() = runTest {
        stations.cache.value = listOf(testStation(1))   // données d'une session précédente
        stations.refreshError = IOException("Pas de réseau")
        val vm = viewModel()
        collectInBackground(vm.uiState)

        val state = vm.uiState.value
        assertEquals(R.string.error_network, state.refreshError)
        assertEquals(1L, state.nearest?.station?.id)     // le cache reste affiché
        assertTrue(state.stationsLoaded)
    }

    @Test
    fun noCompatibleStationNearby() = runTest {
        stations.serverStations = listOf(testStation(1, prices = mapOf(FuelType.GAZOLE to 1.9)))   // pas d'E10
        val vm = viewModel()
        collectInBackground(vm.uiState)
        assertNull(vm.uiState.value.nearest)
        assertTrue(vm.uiState.value.noStationNearby)
    }

    @Test
    fun changingTheCurrentVehicleUpdatesTheHome() = runTest {
        stations.serverStations = listOf(
            testStation(1, prices = mapOf(FuelType.E10 to 1.85)),
            testStation(2, latitude = 49.90, prices = mapOf(FuelType.GAZOLE to 1.95))
        )
        val vm = viewModel()
        collectInBackground(vm.uiState)
        assertEquals(1L, vm.uiState.value.nearest?.station?.id)

        vehicles.add(
            fr.unilasalle.pleinmalin.data.vehicle.model.VehicleDraft("Diesel", listOf(FuelType.GAZOLE), 60, 5.0),
            makeCurrent = true
        )
        assertEquals(2L, vm.uiState.value.nearest?.station?.id)
        assertEquals(listOf(FuelType.GAZOLE), vm.uiState.value.priceSummaries.map { it.fuel })
    }

    @Test
    fun refreshKeepsContentVisible() = runTest {
        stations.serverStations = listOf(testStation(1))
        val vm = viewModel()
        val states = collectInBackground(vm.uiState)
        val before = states.size
        vm.refresh()
        // Pendant le rafraîchissement, on ne repasse jamais par "recherche de position"
        assertTrue(states.drop(before).none { it.locationStatus == LocationStatus.LOADING })
        assertEquals(2, stations.refreshCount)
    }
}
