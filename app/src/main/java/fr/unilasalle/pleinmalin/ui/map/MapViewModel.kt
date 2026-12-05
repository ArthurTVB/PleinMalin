package fr.unilasalle.pleinmalin.ui.map

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.common.model.GeoBounds
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.util.FuelCost
import fr.unilasalle.pleinmalin.data.fuel.util.preferredFuelAt
import fr.unilasalle.pleinmalin.data.geocoding.model.City
import fr.unilasalle.pleinmalin.data.geocoding.repository.GeocodingRepository
import fr.unilasalle.pleinmalin.data.location.repository.LocationRepository
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.routing.repository.RouteRepository
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.station.repository.StationRepository
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import fr.unilasalle.pleinmalin.ui.error.toMessageRes
import fr.unilasalle.pleinmalin.ui.map.mapper.applyFilters
import fr.unilasalle.pleinmalin.ui.map.mapper.clusterStations
import fr.unilasalle.pleinmalin.ui.map.mapper.visibleIn
import fr.unilasalle.pleinmalin.ui.map.mapper.withPriceLevels
import fr.unilasalle.pleinmalin.ui.navigation.Destination
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Téléchargement en cours / dernier échec. */
private data class LoadStatus(val isLoading: Boolean = false, val errorRes: Int? = null)

/**
 * Carte des stations.
 * - Affichage : stations du cache Room dans la zone visible + [PRELOAD_KM] km autour (préchargement),
 *   filtrées, colorées selon le prix, regroupées quand on dézoome.
 * - Réseau : la zone est téléchargée au premier affichage et après une recherche de ville ; ensuite
 *   l'utilisateur relance l'appel avec "Rechercher dans cette zone" quand il sort de la zone chargée.
 * @param initialStationId station à ouvrir à l'arrivée (depuis l'accueil ou la liste)
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModel(
    private val initialStationId: Long?,
    private val stationRepository: StationRepository,
    vehicleRepository: VehicleRepository,
    private val locationRepository: LocationRepository,
    private val geocodingRepository: GeocodingRepository,
    private val routeRepository: RouteRepository,
    profileRepository: ProfileRepository,
    private val clock: () -> Instant = Instant::now,
    private val zone: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val viewport = MutableStateFlow<MapViewport?>(null)
    private val loadedArea = MutableStateFlow<GeoBounds?>(null)
    private val loadStatus = MutableStateFlow(LoadStatus())
    private val filters = MutableStateFlow(MapFilters())
    private val favoritesOnly = MutableStateFlow(false)
    private val userLocation = MutableStateFlow<GeoPoint?>(null)
    private val selectedId = MutableStateFlow<Long?>(null)
    private val search = MutableStateFlow(SearchState())
    private val vehicle = vehicleRepository.observeCurrentVehicle()
    private val favoriteBrand = profileRepository.observeProfile().map { KnownBrand.fromStoredName(it.favoriteBrand) }

    /** Prochain arrêt de la carte : télécharger automatiquement (1er affichage, ville choisie). */
    private var autoLoadPending = true
    private var loadJob: Job? = null
    private var searchJob: Job? = null

    private val _events = Channel<MapEvent>(Channel.BUFFERED)
    val events: Flow<MapEvent> = _events.receiveAsFlow()

    /**
     * Stations du cache autour de la zone visible, ou tous les favoris en mode "favoris".
     * Liste vide tant que la carte n'a pas encore signalé sa zone : l'écran n'attend jamais.
     */
    private val stations: Flow<List<Station>> =
        combine(viewport, favoritesOnly, ::Pair)
            .flatMapLatest { (view, onlyFavorites) ->
                when {
                    onlyFavorites -> stationRepository.observeFavorites()
                    view == null -> flowOf(emptyList())
                    else -> stationRepository.observeStationsIn(view.bounds.expandedBy(PRELOAD_KM))
                }
            }

    private val markers: Flow<List<MapMarker>> =
        combine(stations, viewport, vehicle, filters, favoritesOnly) { list, view, currentVehicle, currentFilters, onlyFavorites ->
            if (view == null) return@combine emptyList()
            val now = clock().atZone(zone).toLocalDateTime()
            val filtered = applyFilters(list, currentFilters, currentVehicle, now)
            // Mode normal : seulement la zone visible (le préchargement reste en mémoire) ;
            // mode favoris : tous les favoris, même ailleurs en France
            val shown = if (onlyFavorites) filtered else filtered.visibleIn(view.bounds)
            clusterStations(withPriceLevels(shown), view.zoom)
        }

    private val selected: Flow<SelectedStation?> =
        selectedId.flatMapLatest { id ->
            if (id == null) flowOf(null)
            else combine(stationRepository.observeStation(id), vehicle, routeTo(id)) { station, currentVehicle, route ->
                station?.let { buildSelection(it, currentVehicle, route) }
            }
        }

    val uiState: StateFlow<MapUiState> =
        combine(
            combine(markers, vehicle, filters, favoritesOnly, ::MapInputs),
            combine(viewport, loadedArea, loadStatus, userLocation, ::Pair4),
            search,
            selected,
            favoriteBrand
        ) { inputs, (view, loaded, status, location), searchState, selection, brand ->
            MapUiState(
                markers = inputs.markers,
                userLocation = location,
                vehicle = inputs.vehicle,
                favoriteBrand = brand,
                filters = inputs.filters,
                favoritesOnly = inputs.favoritesOnly,
                showSearchAreaButton = view != null && !inputs.favoritesOnly && !status.isLoading &&
                    view.zoom >= MIN_LOAD_ZOOM && (loaded == null || !loaded.contains(view.bounds)),
                zoomTooLow = view != null && view.zoom < MIN_LOAD_ZOOM && !inputs.favoritesOnly,
                isLoading = status.isLoading,
                error = status.errorRes,
                search = searchState,
                selected = selection,
                now = clock()
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapUiState())

    init {
        viewModelScope.launch {
            locateUser(moveCamera = initialStationId == null)
            initialStationId?.let { openStationOnArrival(it) }
        }
    }

    // --- Carte ---

    /** La carte s'est arrêtée sur une nouvelle zone. */
    fun onViewportChanged(newViewport: MapViewport) {
        viewport.value = newViewport
        if (autoLoadPending && newViewport.zoom >= MIN_LOAD_ZOOM) {
            autoLoadPending = false
            loadArea(newViewport.bounds)
        }
    }

    /** Bouton "Rechercher dans cette zone". */
    fun onSearchAreaClick() {
        viewport.value?.let { loadArea(it.bounds) }
    }

    private fun loadArea(visible: GeoBounds) {
        val area = visible.expandedBy(PRELOAD_KM)
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            loadStatus.value = LoadStatus(isLoading = true)
            loadStatus.value = try {
                stationRepository.refreshStationsIn(area)
                loadedArea.value = area
                LoadStatus()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Téléchargement de la zone impossible", e)
                LoadStatus(errorRes = e.toMessageRes())
            }
        }
    }

    fun onErrorShown() {
        loadStatus.update { it.copy(errorRes = null) }
    }

    fun onMarkerClick(stationId: Long) {
        selectedId.value = stationId
    }

    /** Toucher un groupe : on zoome dessus pour le séparer. */
    fun onClusterClick(cluster: MapMarker.ClusterMarker) {
        val zoom = (viewport.value?.zoom ?: 10.0) + CLUSTER_ZOOM_STEP
        _events.trySend(MapEvent.MoveCamera(cluster.position, zoom))
    }

    fun onStationDismiss() {
        selectedId.value = null
    }

    fun onToggleFavorite(stationId: Long, favorite: Boolean) {
        viewModelScope.launch { stationRepository.setFavorite(stationId, favorite) }
    }

    fun onFavoritesOnlyToggle() {
        favoritesOnly.update { !it }
    }

    fun onFiltersChange(newFilters: MapFilters) {
        filters.value = newFilters
    }

    /** Bouton de recentrage : position actuelle, ou demande de permission si elle manque. */
    fun onRecenterClick() {
        if (!locationRepository.hasPermission()) {
            _events.trySend(MapEvent.RequestLocationPermission)
            return
        }
        viewModelScope.launch { locateUser(moveCamera = true, reportFailure = true) }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) viewModelScope.launch { locateUser(moveCamera = true, reportFailure = true) }
        else _events.trySend(MapEvent.ShowMessage(R.string.map_location_denied))
    }

    // --- Recherche de ville ---

    fun onQueryChange(query: String) {
        search.update { it.copy(query = query, noResult = false) }
        searchJob?.cancel()
        if (query.trim().length < MIN_QUERY_LENGTH) {
            search.update { it.copy(suggestions = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)   // attend que l'utilisateur arrête de taper
            search.update { it.copy(isSearching = true) }
            val cities = try {
                geocodingRepository.searchCities(query)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Recherche de ville impossible", e)
                _events.trySend(MapEvent.ShowMessage(e.toMessageRes()))
                emptyList()
            }
            search.update { it.copy(suggestions = cities, isSearching = false, noResult = cities.isEmpty()) }
        }
    }

    /** Ville choisie : la carte s'y déplace et ses stations sont téléchargées à l'arrivée. */
    fun onCitySelected(city: City) {
        searchJob?.cancel()
        search.value = SearchState(query = city.name)
        autoLoadPending = true
        _events.trySend(MapEvent.MoveCamera(city.location, CITY_ZOOM))
    }

    fun onSearchClear() {
        searchJob?.cancel()
        search.value = SearchState()
    }

    // --- Interne ---

    private suspend fun locateUser(moveCamera: Boolean, reportFailure: Boolean = false) {
        val location = try {
            locationRepository.getCurrentLocation()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (reportFailure) _events.trySend(MapEvent.ShowMessage(R.string.home_location_unavailable_title))
            null
        }
        userLocation.value = location
        if (moveCamera && location != null) {
            autoLoadPending = true
            _events.trySend(MapEvent.MoveCamera(location, USER_ZOOM))
        }
    }

    /** Ouverture depuis un autre écran : on centre la carte sur la station et on ouvre sa fiche. */
    private suspend fun openStationOnArrival(stationId: Long) {
        val station = stationRepository.observeStation(stationId).first() ?: return
        selectedId.value = stationId
        autoLoadPending = true
        _events.trySend(MapEvent.MoveCamera(station.location, STATION_ZOOM))
    }

    /** Itinéraire vers la station sélectionnée (null en attendant ou sans position). */
    private fun routeTo(stationId: Long): Flow<RouteEstimate?> =
        combine(userLocation, stationRepository.observeStation(stationId).map { it?.location }.distinctUntilChanged(), ::Pair)
            .distinctUntilChanged()
            .flatMapLatest { (from, to) ->
                flow {
                    emit(null)
                    if (from != null && to != null) emit(routeRepository.estimate(from, to))
                }
            }

    private fun buildSelection(station: Station, vehicle: Vehicle?, route: RouteEstimate?): SelectedStation {
        val fuel = filters.value.fuel?.takeIf { station.availablePrice(it) != null } ?: vehicle?.preferredFuelAt(station)
        val price = fuel?.let { station.availablePrice(it)?.pricePerLiter }
        return SelectedStation(
            station = station,
            route = route,
            fuel = fuel,
            pricePerLiter = price,
            fullTankCost = if (vehicle != null && price != null) FuelCost.fullTank(price, vehicle.tankCapacityLiters) else null,
            tripCost = if (vehicle != null && price != null && route != null) {
                FuelCost.trip(route.distanceKm, vehicle.consumptionLitersPer100Km, price)
            } else null,
            openStatus = station.openingHours.statusAt(clock().atZone(zone).toLocalDateTime())
        )
    }

    private data class MapInputs(
        val markers: List<MapMarker>,
        val vehicle: Vehicle?,
        val filters: MapFilters,
        val favoritesOnly: Boolean
    )

    private data class Pair4(val viewport: MapViewport?, val loaded: GeoBounds?, val status: LoadStatus, val location: GeoPoint?)

    companion object {
        private const val TAG = "MapViewModel"
        /** Préchargement autour de l'écran : la navigation proche s'affiche sans attendre. */
        const val PRELOAD_KM = 10.0
        /** En dessous de ce zoom (~ un département), la zone est trop grande pour être téléchargée. */
        const val MIN_LOAD_ZOOM = 8.0
        const val USER_ZOOM = 13.0
        const val CITY_ZOOM = 12.0
        const val STATION_ZOOM = 15.0
        const val CLUSTER_ZOOM_STEP = 2.0
        private const val MIN_QUERY_LENGTH = 3
        private const val SEARCH_DEBOUNCE_MS = 350L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = pleinMalinApplication().container
                val route = createSavedStateHandle().toRoute<Destination.Map>()
                MapViewModel(
                    initialStationId = route.stationId,
                    stationRepository = container.stationRepository,
                    vehicleRepository = container.vehicleRepository,
                    locationRepository = container.locationRepository,
                    geocodingRepository = container.geocodingRepository,
                    routeRepository = container.routeRepository,
                    profileRepository = container.profileRepository
                )
            }
        }
    }
}
