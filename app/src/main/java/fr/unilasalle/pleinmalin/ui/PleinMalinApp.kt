package fr.unilasalle.pleinmalin.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.unilasalle.pleinmalin.ui.components.GlassBackdrop
import fr.unilasalle.pleinmalin.ui.navigation.FloatingNavBar
import fr.unilasalle.pleinmalin.ui.navigation.FloatingNavBarHeight
import fr.unilasalle.pleinmalin.ui.navigation.FloatingNavRail
import fr.unilasalle.pleinmalin.ui.navigation.NavBarMargin
import fr.unilasalle.pleinmalin.ui.navigation.NavRailWidth
import fr.unilasalle.pleinmalin.ui.navigation.PleinMalinNavHost
import fr.unilasalle.pleinmalin.ui.navigation.TopLevelDestination
import fr.unilasalle.pleinmalin.ui.navigation.isOn
import fr.unilasalle.pleinmalin.ui.navigation.navigateToTab

/** Largeur (dp) à partir de laquelle on passe du mode téléphone au mode tablette. */
private const val TABLET_MIN_WIDTH_DP = 600

/**
 * Racine de l'interface : les écrans (NavHost) + la navigation principale.
 * Téléphone : barre flottante en bas. Tablette : rail flottant à gauche.
 * Les écrans sont la source du flou : la navigation en verre les laisse deviner derrière elle.
 */
@Composable
fun PleinMalinApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // La navigation n'apparaît que sur les 4 écrans principaux (pas sur Paramètres)
    val showNavigation = TopLevelDestination.entries.any { currentDestination.isOn(it) }
    val isTablet = currentWindowAdaptiveInfoV2().windowSizeClass
        .isWidthAtLeastBreakpoint(TABLET_MIN_WIDTH_DP)

    // Espace que chaque écran doit laisser libre pour ne pas passer sous la navigation
    val layoutDirection = LocalLayoutDirection.current
    val systemBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val systemStart = WindowInsets.safeDrawing.asPaddingValues().calculateLeftPadding(layoutDirection)
    val contentPadding = when {
        !showNavigation -> PaddingValues()
        isTablet -> PaddingValues(start = systemStart + NavRailWidth + NavBarMargin * 2)
        else -> PaddingValues(bottom = systemBottom + FloatingNavBarHeight + NavBarMargin * 2)
    }

    GlassBackdrop(
        background = {
            PleinMalinNavHost(navController = navController, contentPadding = contentPadding)
        }
    ) {
        if (showNavigation) {
            val isSelected: (TopLevelDestination) -> Boolean = { currentDestination.isOn(it) }
            val onTabClick: (TopLevelDestination) -> Unit = { navController.navigateToTab(it) }
            if (isTablet) {
                FloatingNavRail(
                    selected = isSelected,
                    onTabClick = onTabClick,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .safeDrawingPadding()
                        .padding(NavBarMargin)
                )
            } else {
                FloatingNavBar(
                    selected = isSelected,
                    onTabClick = onTabClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(NavBarMargin)
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                )
            }
        }
    }
}
