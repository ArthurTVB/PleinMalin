package fr.unilasalle.pleinmalin.di

import android.content.Context
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassApi
import fr.unilasalle.pleinmalin.data.brand.repository.BrandRepository
import fr.unilasalle.pleinmalin.data.brand.repository.OverpassBrandRepository
import fr.unilasalle.pleinmalin.data.database.PleinMalinDatabase
import fr.unilasalle.pleinmalin.data.database.createDatabase
import fr.unilasalle.pleinmalin.data.geocoding.remote.GeocodingApi
import fr.unilasalle.pleinmalin.data.geocoding.repository.GeocodingRepository
import fr.unilasalle.pleinmalin.data.geocoding.repository.RemoteGeocodingRepository
import fr.unilasalle.pleinmalin.data.location.repository.FusedLocationRepository
import fr.unilasalle.pleinmalin.data.location.repository.LocationRepository
import fr.unilasalle.pleinmalin.data.network.createHttpClient
import fr.unilasalle.pleinmalin.data.network.createRetrofit
import fr.unilasalle.pleinmalin.data.profile.local.profileDataStore
import fr.unilasalle.pleinmalin.data.profile.repository.DataStoreProfileRepository
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import fr.unilasalle.pleinmalin.data.routing.remote.OsrmApi
import fr.unilasalle.pleinmalin.data.routing.repository.OsrmRouteRepository
import fr.unilasalle.pleinmalin.data.routing.repository.RouteRepository
import fr.unilasalle.pleinmalin.data.station.remote.FuelPriceApi
import fr.unilasalle.pleinmalin.data.station.repository.OfflineFirstStationRepository
import fr.unilasalle.pleinmalin.data.station.repository.StationRepository
import fr.unilasalle.pleinmalin.data.vehicle.repository.RoomVehicleRepository
import fr.unilasalle.pleinmalin.data.vehicle.repository.VehicleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import retrofit2.create

/**
 * Conteneur de dépendances "fait main" : il ne fait qu'assembler les objets.
 * Une seule base, un seul client HTTP et un seul repository de chaque type pour toute l'app.
 * Les écrans ne voient que les interfaces (StationRepository...), jamais Retrofit ni Room.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    /** Scope qui vit aussi longtemps que l'application (travail en arrière-plan, ex. enseignes). */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val database: PleinMalinDatabase by lazy { createDatabase(appContext) }

    private val httpClient by lazy { createHttpClient() }

    private val brandRepository: BrandRepository by lazy {
        OverpassBrandRepository(
            apis = OverpassApi.SERVER_URLS.map {
                createRetrofit(it, httpClient).create<OverpassApi>()
            },
            dao = database.brandDao()
        )
    }

    val stationRepository: StationRepository by lazy {
        OfflineFirstStationRepository(
            api = createRetrofit(FuelPriceApi.BASE_URL, httpClient).create<FuelPriceApi>(),
            dao = database.stationDao(),
            brandRepository = brandRepository,
            externalScope = applicationScope
        )
    }

    val vehicleRepository: VehicleRepository by lazy {
        RoomVehicleRepository(database.vehicleDao())
    }

    val profileRepository: ProfileRepository by lazy {
        DataStoreProfileRepository(appContext.profileDataStore)
    }

    val locationRepository: LocationRepository by lazy {
        FusedLocationRepository(appContext)
    }

    val geocodingRepository: GeocodingRepository by lazy {
        RemoteGeocodingRepository(createRetrofit(GeocodingApi.BASE_URL, httpClient).create<GeocodingApi>())
    }

    val routeRepository: RouteRepository by lazy {
        OsrmRouteRepository(createRetrofit(OsrmApi.BASE_URL, httpClient).create<OsrmApi>())
    }
}
