package fr.unilasalle.pleinmalin.ui.map

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.FakeGeocodingRepository
import fr.unilasalle.pleinmalin.fake.FakeLocationRepository
import fr.unilasalle.pleinmalin.fake.FakeProfileRepository
import fr.unilasalle.pleinmalin.fake.FakeRouteRepository
import fr.unilasalle.pleinmalin.fake.FakeStationRepository
import fr.unilasalle.pleinmalin.fake.FakeVehicleRepository
import fr.unilasalle.pleinmalin.fake.testStation
import java.io.IOException
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val station = testStation(1, latitude = 49.8941, longitude = 2.2957, prices = mapOf(FuelType.E10 to 1.849))
    private val stations = FakeStationRepository().apply { serverStations = listOf(station) }
    private val vehicles = FakeVehicleRepository(listOf(Vehicle(1, "Megane", listOf(FuelType.E10), 50, 6.0, isCurrent = true)))
    private val location = FakeLocationRepository()
    private val geocoding = FakeGeocodingRepository()
    private val profiles = FakeProfileRepository()

    private val amiensView = MapViewport(GeoBounds(49.85, 2.25, 49.94, 2.34), zoom = 13.0)

    private fun viewModel(initialStationId: Long? = null) = MapViewModel(
        initialStationId, stations, vehicles, location, geocoding, FakeRouteRepository(), profiles,
        clock = { Instant.parse("2026-12-07T10:00:00Z") }, zone = ZoneOffset.UTC
    )

    @Test
    fun firstViewportDownloadsTheAreaAndShowsMarkers() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onViewportChanged(amiensView)

        assertEquals(1, stations.refreshCount)
        val marker = vm.uiState.value.markers.single() as MapMarker.StationMarker
        assertEquals(1.849, marker.item.price!!, 0.0001)
        assertFalse(vm.uiState.value.showSearchAreaButton)
    }

    @Test
    fun leavingTheLoadedAreaOffersToSearchItWithoutAutomaticCall() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onViewportChanged(amiensView)
        vm.onViewportChanged(MapViewport(GeoBounds(50.60, 3.00, 50.66, 3.10), zoom = 13.0))   // Lille

        assertEquals(1, stations.refreshCount)                 // pas de nouvel appel automatique
        assertTrue(vm.uiState.value.showSearchAreaButton)

        vm.onSearchAreaClick()
        assertEquals(2, stations.refreshCount)
        assertFalse(vm.uiState.value.showSearchAreaButton)
    }

    @Test
    fun tooLowZoomDoesNotDownload() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onViewportChanged(MapViewport(GeoBounds(42.0, -4.0, 51.0, 8.0), zoom = 5.0))
        assertEquals(0, stations.refreshCount)
        assertTrue(vm.uiState.value.zoomTooLow)
        assertFalse(vm.uiState.value.showSearchAreaButton)
    }

    @Test
    fun downloadErrorIsReported() = runTest {
        stations.refreshError = IOException("Pas de réseau")
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onViewportChanged(amiensView)
        assertEquals(R.string.error_network, vm.uiState.value.error)
        vm.onErrorShown()
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun choosingACityMovesTheMapAndDownloadsOnArrival() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        val events = collectInBackground(vm.events)
        vm.onViewportChanged(amiensView)

        vm.onQueryChange("Lil")
        advanceTimeBy(500)   // délai anti-rebond de la recherche
        assertEquals(listOf("Lille"), vm.uiState.value.search.suggestions.map { it.name })

        vm.onCitySelected(geocoding.lille)
        assertEquals(MapEvent.MoveCamera(geocoding.lille.location, MapViewModel.CITY_ZOOM), events.last())
        assertTrue(vm.uiState.value.search.suggestions.isEmpty())

        vm.onViewportChanged(MapViewport(GeoBounds(50.60, 3.00, 50.66, 3.10), zoom = 12.0))
        assertEquals(2, stations.refreshCount)   // téléchargement automatique à l'arrivée
    }

    @Test
    fun shortQueryDoesNotSearch() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onQueryChange("Li")
        advanceTimeBy(500)
        assertTrue(vm.uiState.value.search.suggestions.isEmpty())
        assertFalse(vm.uiState.value.search.noResult)
    }

    @Test
    fun favoritesOnlyShowsFavoritesEvenOutsideTheArea() = runTest {
        val farFavorite = testStation(2, latitude = 43.3, longitude = 5.37, prices = mapOf(FuelType.E10 to 1.7)).copy(isFavorite = true)
        stations.serverStations = listOf(station, farFavorite)
        stations.cache.value = stations.serverStations
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onViewportChanged(amiensView)   // la carte est sur Amiens, le favori est à Marseille
        vm.onFavoritesOnlyToggle()
        val ids = vm.uiState.value.markers.filterIsInstance<MapMarker.StationMarker>().map { it.item.station.id }
        assertEquals(listOf(2L), ids)
    }

    @Test
    fun selectedStationGetsTripAndCosts() = runTest {
        val vm = viewModel()
        collectInBackground(vm.uiState)
        vm.onViewportChanged(amiensView)
        vm.onMarkerClick(1)

        val selected = assertNotNullAndGet(vm.uiState.value.selected)
        assertEquals(92.45, selected.fullTankCost!!, 0.001)              // 50 L × 1,849 €
        assertEquals(1.2 * 6.0 / 100 * 1.849, selected.tripCost!!, 0.0001) // 1,2 km à 6 L/100
        vm.onToggleFavorite(1, favorite = true)
        assertTrue(vm.uiState.value.selected!!.station.isFavorite)
        vm.onStationDismiss()
        assertNull(vm.uiState.value.selected)
    }

    @Test
    fun stationPassedByNavigationIsOpenedOnArrival() = runTest {
        stations.cache.value = listOf(station)
        val vm = viewModel(initialStationId = 1)
        val events = collectInBackground(vm.events)
        collectInBackground(vm.uiState)
        assertEquals(1L, vm.uiState.value.selected?.station?.id)
        assertTrue(events.any { it == MapEvent.MoveCamera(station.location, MapViewModel.STATION_ZOOM) })
    }

    @Test
    fun recenterWithoutPermissionAsksForIt() = runTest {
        location.permissionGranted = false
        val vm = viewModel()
        val events = collectInBackground(vm.events)
        vm.onRecenterClick()
        assertEquals(MapEvent.RequestLocationPermission, events.last())
    }

    private fun <T : Any> assertNotNullAndGet(value: T?): T {
        assertNotNull(value)
        return value!!
    }
}
