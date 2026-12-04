package fr.unilasalle.pleinmalin.ui.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/**
 * Change d'onglet comme le recommande Android :
 * - on revient à la racine du graphe pour ne pas empiler les onglets dans l'historique ;
 * - l'état de chaque onglet (scroll, position de la carte...) est sauvegardé puis restauré ;
 * - un double appui sur le même onglet ne crée pas de doublon.
 */
fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.destination) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Ouvre la carte centrée sur une station (information transmise entre écrans). */
fun NavHostController.navigateToStationOnMap(stationId: Long) {
    navigate(Destination.Map(stationId)) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
    }
}
