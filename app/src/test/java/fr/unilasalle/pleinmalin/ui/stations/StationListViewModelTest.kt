package fr.unilasalle.pleinmalin.ui.stations

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.FakeLocationRepository
import fr.unilasalle.pleinmalin.fake.FakeProfileRepository
import fr.unilasalle.pleinmalin.fake.FakeStationRepository
import fr.unilasalle.pleinmalin.fake.FakeVehicleRepository
import fr.unilasalle.pleinmalin.fake.testStation
import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import java.io.IOException
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StationListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val user = GeoPoint(50.6292, 3.0573)
    private val near = testStation(1, latitude = 50.630, longitude = 3.058, prices = mapOf(FuelType.E10 to 1.95))
    private val at8km = testStation(2, latitude = 50.70, longitude = 3.06, prices = mapOf(FuelType.E10 to 1.79))
    private val profiles = FakeProfileRepository(UserProfile("Camille", null, searchRadiusKm = 10, onboardingCompleted = true))
    private val vehicles = FakeVehicleRepository(listOf(Vehicle(1, "Megane", listOf(FuelType.E10), 50, 6.0, isCurrent = true)))
    private val stations = FakeStationRepository().apply { serverStations = listOf(near, at8km) }
    private val location = FakeLocationRepository(location = user)

    private fun viewModel() = StationListViewModel(
        profiles, vehicles, stations, location, clock = { Instant.parse("2026-12-07T10:00:00Z") }, zone = ZoneOffset.UTC
    )

    @Test
    fun loadsStationsInTheRadiusFromSettings() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        val state = vm.uiState.value
        assertEquals(LocationStatus.AVAILABLE, state.locationStatus)
        assertEquals(10, state.radiusKm)
        assertEquals(listOf(2L, 1L), state.items.map { it.station.id })   // moins chère d'abord
        assertFalse(state.isRefreshing)
    }

    @Test
    fun smallerRadiusFiltersAndTriggersANewDownload() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onRadiusChange(5)
        assertEquals(5, vm.uiState.value.radiusKm)
        assertEquals(listOf(1L), vm.uiState.value.items.map { it.station.id })
        assertEquals(2, stations.refreshCount)
        assertEquals(10, profiles.profile.value.searchRadiusKm)   // les paramètres ne changent pas
    }

    @Test
    fun sortByDistanceAndFavorites() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onSortChange(StationSort.DISTANCE)
        assertEquals(listOf(1L, 2L), vm.uiState.value.items.map { it.station.id })

        stations.setFavorite(2, true)
        vm.onSortChange(StationSort.FAVORITES)
        assertEquals(listOf(2L), vm.uiState.value.items.map { it.station.id })
    }

    @Test
    fun favoriteBrandComesFromTheProfile() = runTest {
        profiles.profile.value = profiles.profile.value.copy(favoriteBrand = "ESSO")
        val vm = viewModel()
        collectInBackground(vm.uiState)
        assertEquals(fr.unilasalle.pleinmalin.data.brand.model.KnownBrand.ESSO, vm.uiState.value.favoriteBrand)
    }

    @Test
    fun deniedPermission() = runTest {
        location.permissionGranted = false
        val vm = viewModel()
        collectInBackground(vm.uiState)
        assertEquals(LocationStatus.PERMISSION_DENIED, vm.uiState.value.locationStatus)
        assertEquals(0, stations.refreshCount)
    }

    @Test
    fun networkErrorAfterLocationKeepsTheCache() = runTest {
        stations.cache.value = listOf(near)
        stations.refreshError = IOException("Pas de réseau")
        val vm = viewModel()
        collectInBackground(vm.uiState)
        assertEquals(R.string.error_network, vm.uiState.value.refreshError)
        assertEquals(listOf(1L), vm.uiState.value.items.map { it.station.id })
        assertTrue(vm.uiState.value.stationsLoaded)
    }
}
