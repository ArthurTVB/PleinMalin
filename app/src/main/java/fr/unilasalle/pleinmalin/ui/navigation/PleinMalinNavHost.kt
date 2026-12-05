package fr.unilasalle.pleinmalin.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import fr.unilasalle.pleinmalin.ui.home.HomeRoute
import fr.unilasalle.pleinmalin.ui.map.MapRoute
import fr.unilasalle.pleinmalin.ui.settings.SettingsRoute
import fr.unilasalle.pleinmalin.ui.stations.StationListRoute
import fr.unilasalle.pleinmalin.ui.vehicles.VehiclesRoute
import fr.unilasalle.pleinmalin.ui.vehicles.editor.VehicleEditorRoute

/**
 * Graphe de navigation : associe chaque destination à son écran.
 * Les écrans ne connaissent pas le NavController : ils exposent des callbacks (onXxxClick).
 * dropUnlessResumed ignore les doubles appuis pendant une transition.
 */
@Composable
fun PleinMalinNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destination.Home,
        modifier = modifier
    ) {
        composable<Destination.Home> {
            HomeRoute(
                onSettingsClick = dropUnlessResumed { navController.navigate(Destination.Settings) },
                // Information transmise entre écrans : l'id de la station à ouvrir sur la carte
                onStationClick = { stationId -> navController.navigateToStationOnMap(stationId) },
                onOpenMap = { navController.navigateToTab(TopLevelDestination.MAP) },
                onVehicleClick = { navController.navigateToTab(TopLevelDestination.VEHICLES) },
                onAddVehicle = dropUnlessResumed { navController.navigate(Destination.VehicleEditor()) },
                contentPadding = contentPadding
            )
        }
        composable<Destination.Map> {
            // L'argument stationId est lu par le ViewModel (SavedStateHandle.toRoute)
            MapRoute(contentPadding = contentPadding)
        }
        composable<Destination.StationList> {
            StationListRoute(
                // Information transmise entre écrans : la station touchée s'ouvre sur la carte
                onStationClick = { stationId -> navController.navigateToStationOnMap(stationId) },
                onOpenMap = { navController.navigateToTab(TopLevelDestination.MAP) },
                contentPadding = contentPadding
            )
        }
        composable<Destination.Vehicles> {
            VehiclesRoute(
                onAddClick = dropUnlessResumed { navController.navigate(Destination.VehicleEditor()) },
                // Information transmise entre écrans : l'id du véhicule à modifier
                onEditClick = { vehicleId -> navController.navigate(Destination.VehicleEditor(vehicleId)) },
                contentPadding = contentPadding
            )
        }
        composable<Destination.VehicleEditor> {
            VehicleEditorRoute(onClose = dropUnlessResumed { navController.popBackStack() })
        }
        composable<Destination.Settings> {
            SettingsRoute(
                onBackClick = dropUnlessResumed { navController.popBackStack() },
                onManageVehicles = { navController.navigateToTab(TopLevelDestination.VEHICLES) }
            )
        }
    }
}
