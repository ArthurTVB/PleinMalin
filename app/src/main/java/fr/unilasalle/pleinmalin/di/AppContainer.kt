package fr.unilasalle.pleinmalin.di

import android.content.Context
import fr.unilasalle.pleinmalin.data.brand.local.BrandSeedLoader
import fr.unilasalle.pleinmalin.data.brand.local.seedDataStore
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassApi
import fr.unilasalle.pleinmalin.data.brand.remote.WikidataApi
import fr.unilasalle.pleinmalin.data.brand.repository.BrandLogoRepository
import fr.unilasalle.pleinmalin.data.brand.repository.WikidataBrandLogoRepository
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
import fr.unilasalle.pleinmalin.data.network.withCallTimeout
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
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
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

    /** Client HTTP partagé, aussi utilisé par Coil pour télécharger les logos. */
    val httpClient: OkHttpClient by lazy { createHttpClient() }

    val brandLogoRepository: BrandLogoRepository by lazy {
        WikidataBrandLogoRepository(
            api = createRetrofit(WikidataApi.BASE_URL, httpClient).create<WikidataApi>(),
            dao = database.brandLogoDao()
        )
    }

    private val brandRepository: BrandRepository by lazy {
        // 25 s maximum par serveur : un serveur saturé ne bloque pas le passage au suivant
        val overpassClient = httpClient.withCallTimeout(OVERPASS_TIMEOUT_SECONDS)
        OverpassBrandRepository(
            apis = OverpassApi.SERVER_URLS.map {
                createRetrofit(it, overpassClient).create<OverpassApi>()
            },
            dao = database.brandDao(),
            logoRepository = brandLogoRepository
        )
    }

    /** Importe en arrière-plan les enseignes et logos livrés avec l'app (premier lancement). */
    fun importEmbeddedBrands() {
        applicationScope.launch {
            BrandSeedLoader(appContext.assets, database, appContext.seedDataStore).importIfNeeded()
        }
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

    private companion object {
        const val OVERPASS_TIMEOUT_SECONDS = 25L
    }
}
