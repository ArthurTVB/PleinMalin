package fr.unilasalle.pleinmalin.ui.stations

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.location.model.LocationPermissionException
import fr.unilasalle.pleinmalin.data.location.repository.LocationRepository
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.station.repository.StationRepository
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import fr.unilasalle.pleinmalin.ui.error.toMessageRes
import fr.unilasalle.pleinmalin.ui.map.MapFilters
import fr.unilasalle.pleinmalin.ui.stations.mapper.buildListItems
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Liste des stations autour de l'utilisateur : rayon réglable, tri (prix / distance / favoris), filtres.
 * Le rayon part de la valeur des paramètres ; le changer ici ne modifie pas les paramètres.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StationListViewModel(
    private val profileRepository: ProfileRepository,
    vehicleRepository: VehicleRepository,
    private val stationRepository: StationRepository,
    private val locationRepository: LocationRepository,
    private val clock: () -> Instant = Instant::now,
    private val zone: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val locationStatus = MutableStateFlow(LocationStatus.LOADING)
    private val location = MutableStateFlow<GeoPoint?>(null)
    /** Rayon choisi sur cet écran ; null = celui des paramètres. */
    private val radiusOverride = MutableStateFlow<Int?>(null)
    private val sort = MutableStateFlow(StationSort.PRICE)
    private val filters = MutableStateFlow(MapFilters())
    private val isRefreshing = MutableStateFlow(false)
    private val refreshError = MutableStateFlow<Int?>(null)
    private val vehicle = vehicleRepository.observeCurrentVehicle()
    private var refreshJob: Job? = null

    private val favoriteBrand: Flow<KnownBrand?> =
        profileRepository.observeProfile().map { KnownBrand.fromStoredName(it.favoriteBrand) }

    private val radius: Flow<Int> =
        combine(radiusOverride, profileRepository.observeProfile()) { override, profile -> override ?: profile.searchRadiusKm }

    /** Stations du cache dans le rayon (ou tous les favoris) ; null = pas encore de position. */
    private val stations: Flow<List<Station>?> =
        combine(location, radius, sort, ::Triple).flatMapLatest { (point, radiusKm, currentSort) ->
            when {
                currentSort == StationSort.FAVORITES -> stationRepository.observeFavorites()
                point == null -> flowOf(null)
                else -> stationRepository.observeStationsAround(point, radiusKm)
            }
        }

    val uiState: StateFlow<StationListUiState> =
        combine(
            combine(locationStatus, location, radius, sort, filters, ::ListInputs),
            vehicle,
            stations,
            combine(isRefreshing, refreshError, ::Pair),
            favoriteBrand
        ) { inputs, currentVehicle, list, (refreshing, error), brand ->
            val now = clock()
            StationListUiState(
                locationStatus = inputs.status,
                sort = inputs.sort,
                radiusKm = inputs.radiusKm,
                filters = inputs.filters,
                vehicle = currentVehicle,
                favoriteBrand = brand,
                items = list?.let {
                    buildListItems(it, inputs.location, currentVehicle, inputs.filters, inputs.sort, now.atZone(zone).toLocalDateTime())
                }.orEmpty(),
                stationsLoaded = list != null,
                isRefreshing = refreshing,
                refreshError = error,
                now = now
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StationListUiState())

    init {
        refresh()
    }

    /** Position puis téléchargement des stations du rayon (aussi utilisé par "tirer pour rafraîchir"). */
    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            isRefreshing.value = true
            refreshError.value = null
            try {
                val point = locationRepository.getCurrentLocation()
                location.value = point
                locationStatus.value = LocationStatus.AVAILABLE
                stationRepository.refreshStationsAround(point, currentRadius())
            } catch (e: CancellationException) {
                throw e
            } catch (e: LocationPermissionException) {
                locationStatus.value = LocationStatus.PERMISSION_DENIED
            } catch (e: Exception) {
                if (location.value == null) {
                    locationStatus.value = LocationStatus.UNAVAILABLE
                } else {
                    // Position connue mais réseau en échec : le cache reste affiché
                    Log.w(TAG, "Rafraîchissement impossible", e)
                    refreshError.value = e.toMessageRes()
                }
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun onRadiusChange(radiusKm: Int) {
        if (radiusOverride.value == radiusKm) return
        radiusOverride.value = radiusKm
        // Un rayon plus grand demande de nouvelles stations au serveur
        if (location.value != null) refresh()
    }

    fun onSortChange(newSort: StationSort) {
        sort.value = newSort
    }

    fun onFiltersChange(newFilters: MapFilters) {
        filters.value = newFilters
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) refresh() else locationStatus.value = LocationStatus.PERMISSION_DENIED
    }

    /** Retour sur l'écran : la permission a pu être accordée dans les réglages. */
    fun onResume() {
        if (locationStatus.value == LocationStatus.PERMISSION_DENIED && locationRepository.hasPermission()) refresh()
    }

    private suspend fun currentRadius(): Int = radiusOverride.value ?: profileRepository.observeProfile().first().searchRadiusKm

    private data class ListInputs(
        val status: LocationStatus,
        val location: GeoPoint?,
        val radiusKm: Int,
        val sort: StationSort,
        val filters: MapFilters
    )

    companion object {
        private const val TAG = "StationListViewModel"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = pleinMalinApplication().container
                StationListViewModel(
                    profileRepository = container.profileRepository,
                    vehicleRepository = container.vehicleRepository,
                    stationRepository = container.stationRepository,
                    locationRepository = container.locationRepository
                )
            }
        }
    }
}
