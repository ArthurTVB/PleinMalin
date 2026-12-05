package fr.unilasalle.pleinmalin.ui.stations

import androidx.annotation.StringRes
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import fr.unilasalle.pleinmalin.ui.map.MapFilters
import fr.unilasalle.pleinmalin.ui.map.PriceLevel
import java.time.Instant

/** Onglets de la liste : les moins chères, les plus proches, les favoris. */
enum class StationSort { PRICE, DISTANCE, FAVORITES }

/**
 * Une ligne de la liste : informations synthétisées pour comparer d'un coup d'œil.
 * @param distanceKm distance à vol d'oiseau (null si la position est inconnue)
 */
data class StationListItem(
    val station: Station,
    val distanceKm: Double?,
    val fuel: FuelType?,
    val price: Double?,
    val level: PriceLevel,
    val fullTankCost: Double?,
    val openStatus: OpenStatus
)

data class StationListUiState(
    val locationStatus: LocationStatus = LocationStatus.LOADING,
    val sort: StationSort = StationSort.PRICE,
    val radiusKm: Int = 10,
    val filters: MapFilters = MapFilters(),
    val vehicle: Vehicle? = null,
    /** Enseigne favorite du profil : ses stations portent une pastille */
    val favoriteBrand: KnownBrand? = null,
    val items: List<StationListItem> = emptyList(),
    val stationsLoaded: Boolean = false,
    val isRefreshing: Boolean = false,
    @param:StringRes val refreshError: Int? = null,
    val now: Instant = Instant.EPOCH
)
