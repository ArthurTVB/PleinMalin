package fr.unilasalle.pleinmalin.ui.home

import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.location.model.LocationPermissionException
import fr.unilasalle.pleinmalin.data.location.model.LocationUnavailableException
import fr.unilasalle.pleinmalin.data.location.repository.LocationRepository
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.routing.repository.RouteRepository
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.station.repository.StationRepository
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import fr.unilasalle.pleinmalin.ui.error.toMessageRes
import fr.unilasalle.pleinmalin.ui.home.mapper.DEFAULT_FUELS
import fr.unilasalle.pleinmalin.ui.home.mapper.buildNearestStation
import fr.unilasalle.pleinmalin.ui.home.mapper.nearestCompatibleStation
import fr.unilasalle.pleinmalin.ui.home.mapper.priceSummaries
import fr.unilasalle.pleinmalin.ui.util.pleinMalinApplication
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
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
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Résultat de la recherche de position (interne au ViewModel). */
private sealed interface LocationResult {
    data object Loading : LocationResult
    data class Found(val point: GeoPoint) : LocationResult
    data object PermissionDenied : LocationResult
    data object Unavailable : LocationResult
}

/** Rafraîchissement réseau en cours / dernier échec. */
private data class RefreshStatus(val isRefreshing: Boolean = false, @param:StringRes val errorRes: Int? = null)

/**
 * Accueil : position → stations autour (cache Room + rafraîchissement réseau) → station la plus proche,
 * synthèse des prix et coûts pour le véhicule actuel.
 * Tout est recalculé automatiquement quand une source change (véhicule, rayon, cache, position).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    profileRepository: ProfileRepository,
    vehicleRepository: VehicleRepository,
    private val stationRepository: StationRepository,
    private val locationRepository: LocationRepository,
    private val routeRepository: RouteRepository,
    private val clock: () -> Instant = Instant::now
) : ViewModel() {

    private val location = MutableStateFlow<LocationResult>(LocationResult.Loading)
    private val refreshStatus = MutableStateFlow(RefreshStatus())
    private val profile = profileRepository.observeProfile()
    private val vehicle = vehicleRepository.observeCurrentVehicle()
    private var refreshJob: Job? = null

    /** Stations du cache autour de la position (null tant que la position est inconnue). */
    private val stations: Flow<List<Station>?> =
        combine(location, profile.map { it.searchRadiusKm }.distinctUntilChanged(), ::Pair)
            .flatMapLatest { (result, radius) ->
                if (result is LocationResult.Found) stationRepository.observeStationsAround(result.point, radius)
                else flowOf(null)
            }
            // Partagé : utilisé par l'état ET par le calcul d'itinéraire, sans lire deux fois la base
            .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    /** Itinéraire jusqu'à la station la plus proche, recalculé seulement si cette station change. */
    private val route: Flow<Pair<Long, RouteEstimate>?> =
        combine(location, stations, vehicle) { result, list, currentVehicle ->
            val point = (result as? LocationResult.Found)?.point
            val nearest = list?.let { nearestCompatibleStation(it, currentVehicle) }
            if (point != null && nearest != null) point to nearest else null
        }
            .distinctUntilChanged { old, new -> old?.second?.id == new?.second?.id && old?.first == new?.first }
            .flatMapLatest { pair ->
                flow {
                    emit(null)   // calcul en cours : la distance à vol d'oiseau s'affiche en attendant
                    if (pair != null) {
                        val (point, station) = pair
                        emit(station.id to routeRepository.estimate(point, station.location))
                    }
                }
            }

    val uiState: StateFlow<HomeUiState> =
        combine(combine(profile, vehicle, ::Pair), location, stations, refreshStatus, route) { (userProfile, currentVehicle), result, list, refresh, routeInfo ->
            val now = clock()
            val point = (result as? LocationResult.Found)?.point
            val summaries = list?.let { priceSummaries(it, currentVehicle?.fuels ?: DEFAULT_FUELS) }.orEmpty()
            val nearestStation = list?.let { nearestCompatibleStation(it, currentVehicle) }
            HomeUiState(
                firstName = userProfile.firstName,
                vehicle = currentVehicle,
                radiusKm = userProfile.searchRadiusKm,
                locationStatus = result.toStatus(),
                stationsLoaded = list != null,
                nearest = if (nearestStation != null && point != null) {
                    buildNearestStation(
                        station = nearestStation,
                        userLocation = point,
                        vehicle = currentVehicle,
                        route = routeInfo?.takeIf { it.first == nearestStation.id }?.second,
                        summaries = summaries,
                        now = now
                    )
                } else null,
                priceSummaries = summaries,
                isRefreshing = refresh.isRefreshing,
                refreshError = refresh.errorRes,
                now = now
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        locate()
    }

    /** Cherche la position puis rafraîchit les stations autour (écran en chargement). */
    fun locate() {
        viewModelScope.launch { locateAndRefresh(showLoading = true) }
    }

    /**
     * Tirer pour rafraîchir : nouvelle position (l'utilisateur a pu bouger) et nouveaux prix.
     * Les données actuelles restent affichées pendant ce temps.
     */
    fun refresh() {
        viewModelScope.launch {
            refreshStatus.value = RefreshStatus(isRefreshing = true)
            locateAndRefresh(showLoading = location.value !is LocationResult.Found)
        }
    }

    private suspend fun locateAndRefresh(showLoading: Boolean) {
        if (showLoading) location.value = LocationResult.Loading
        location.value = try {
            LocationResult.Found(locationRepository.getCurrentLocation())
        } catch (e: CancellationException) {
            throw e
        } catch (e: LocationPermissionException) {
            LocationResult.PermissionDenied
        } catch (e: LocationUnavailableException) {
            LocationResult.Unavailable
        } catch (e: Exception) {
            Log.w(TAG, "Position introuvable", e)
            LocationResult.Unavailable
        }
        when (val result = location.value) {
            is LocationResult.Found -> refreshStations(result.point)
            else -> refreshStatus.value = RefreshStatus()
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) locate() else location.value = LocationResult.PermissionDenied
    }

    /** Retour sur l'écran : la permission a pu être accordée entre-temps dans les réglages. */
    fun onResume() {
        if (location.value == LocationResult.PermissionDenied && locationRepository.hasPermission()) locate()
    }

    private fun refreshStations(point: GeoPoint) {
        refreshJob?.cancel()   // un seul rafraîchissement à la fois
        refreshJob = viewModelScope.launch {
            refreshStatus.value = RefreshStatus(isRefreshing = true)
            refreshStatus.value = try {
                stationRepository.refreshStationsAround(point, profile.first().searchRadiusKm)
                RefreshStatus()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Le cache reste affiché ; l'écran signale que les données peuvent être anciennes
                Log.w(TAG, "Rafraîchissement impossible", e)
                RefreshStatus(errorRes = e.toMessageRes())
            }
        }
    }

    private fun LocationResult.toStatus(): LocationStatus = when (this) {
        LocationResult.Loading -> LocationStatus.LOADING
        is LocationResult.Found -> LocationStatus.AVAILABLE
        LocationResult.PermissionDenied -> LocationStatus.PERMISSION_DENIED
        LocationResult.Unavailable -> LocationStatus.UNAVAILABLE
    }

    companion object {
        private const val TAG = "HomeViewModel"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = pleinMalinApplication().container
                HomeViewModel(
                    profileRepository = container.profileRepository,
                    vehicleRepository = container.vehicleRepository,
                    stationRepository = container.stationRepository,
                    locationRepository = container.locationRepository,
                    routeRepository = container.routeRepository
                )
            }
        }
    }
}
