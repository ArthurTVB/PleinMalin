package fr.unilasalle.pleinmalin.ui.home

import androidx.annotation.StringRes
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.station.model.FuelPrice
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import java.time.Instant

/** Où en est la recherche de la position de l'utilisateur. */
enum class LocationStatus { LOADING, AVAILABLE, PERMISSION_DENIED, UNAVAILABLE }

/**
 * État de l'accueil.
 * @param stationsLoaded le cache local a été lu (sinon : chargement initial)
 * @param refreshError message si le dernier rafraîchissement réseau a échoué (données éventuellement anciennes)
 * @param now instant de référence pour "ouvert maintenant" et "mis à jour il y a…"
 */
data class HomeUiState(
    val firstName: String = "",
    val vehicle: Vehicle? = null,
    val radiusKm: Int = 10,
    val locationStatus: LocationStatus = LocationStatus.LOADING,
    val stationsLoaded: Boolean = false,
    val nearest: NearestStation? = null,
    val priceSummaries: List<FuelPriceSummary> = emptyList(),
    val isRefreshing: Boolean = false,
    @param:StringRes val refreshError: Int? = null,
    val now: Instant = Instant.EPOCH
) {
    /** Aucune station compatible dans le rayon (après lecture du cache). */
    val noStationNearby: Boolean
        get() = locationStatus == LocationStatus.AVAILABLE && stationsLoaded && nearest == null && !isRefreshing
}

/**
 * Station la plus proche vendant un carburant du véhicule actuel.
 * @param route trajet routier (null pendant le calcul)
 * @param fullTankCost prix d'un plein complet avec le véhicule actuel
 * @param savingVsCheapest économie possible sur un plein en allant à la station la moins chère du rayon
 */
data class NearestStation(
    val station: Station,
    val distanceKm: Double,
    val route: RouteEstimate?,
    val fuel: FuelType?,
    val price: FuelPrice?,
    val openStatus: OpenStatus,
    val fullTankCost: Double?,
    val savingVsCheapest: Double?
)

/** Synthèse d'un carburant dans le rayon de recherche. */
data class FuelPriceSummary(
    val fuel: FuelType,
    val cheapestStation: Station,
    val cheapestPrice: Double,
    val averagePrice: Double,
    val stationCount: Int
)
