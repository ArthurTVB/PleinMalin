package fr.unilasalle.pleinmalin.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import fr.unilasalle.pleinmalin.R
import kotlin.reflect.KClass

/** Les onglets de la barre de navigation, dans l'ordre d'affichage. */
enum class TopLevelDestination(
    val destination: Destination,
    val routeClass: KClass<out Destination>,
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int
) {
    HOME(Destination.Home, Destination.Home::class, R.drawable.ic_home, R.string.nav_home),
    MAP(Destination.Map(), Destination.Map::class, R.drawable.ic_map, R.string.nav_map),
    STATIONS(Destination.StationList, Destination.StationList::class, R.drawable.ic_list, R.string.nav_stations),
    VEHICLES(Destination.Vehicles, Destination.Vehicles::class, R.drawable.ic_car, R.string.nav_vehicles)
}

/** Vrai si l'écran affiché appartient à cet onglet (quels que soient ses arguments). */
fun NavDestination?.isOn(tab: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true
