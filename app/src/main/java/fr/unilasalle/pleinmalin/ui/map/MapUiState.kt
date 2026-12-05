package fr.unilasalle.pleinmalin.ui.map

import androidx.annotation.StringRes
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.geocoding.model.City
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import java.time.Instant

/**
 * État de la carte.
 * @param showSearchAreaButton la zone affichée sort de la zone déjà téléchargée
 * @param zoomTooLow trop dézoomé pour télécharger les stations (requête trop lourde)
 */
data class MapUiState(
    val markers: List<MapMarker> = emptyList(),
    val userLocation: GeoPoint? = null,
    val vehicle: Vehicle? = null,
    /** Enseigne favorite du profil : ses marqueurs sont mis en avant */
    val favoriteBrand: KnownBrand? = null,
    val filters: MapFilters = MapFilters(),
    val favoritesOnly: Boolean = false,
    val showSearchAreaButton: Boolean = false,
    val zoomTooLow: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val error: Int? = null,
    val search: SearchState = SearchState(),
    val selected: SelectedStation? = null,
    val now: Instant = Instant.EPOCH
)

/** Barre de recherche de ville. */
data class SearchState(
    val query: String = "",
    val suggestions: List<City> = emptyList(),
    val isSearching: Boolean = false,
    val noResult: Boolean = false
)

/**
 * Station ouverte dans la fiche détaillée, avec les calculs pour le véhicule actuel.
 * @param route trajet depuis la position de l'utilisateur (null : position inconnue ou calcul en cours)
 * @param tripCost coût du carburant consommé pour aller jusqu'à la station
 */
data class SelectedStation(
    val station: Station,
    val route: RouteEstimate?,
    val fuel: FuelType?,
    val pricePerLiter: Double?,
    val fullTankCost: Double?,
    val tripCost: Double?,
    val openStatus: OpenStatus
)

/** Actions ponctuelles demandées à l'écran. */
sealed interface MapEvent {
    data class MoveCamera(val target: GeoPoint, val zoom: Double) : MapEvent
    data object RequestLocationPermission : MapEvent
    data class ShowMessage(@param:StringRes val messageRes: Int) : MapEvent
}
