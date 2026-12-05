package fr.unilasalle.pleinmalin.ui

import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.Brand
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.station.model.FuelPrice
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.data.station.model.OpeningHours
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.home.HomeScreen
import fr.unilasalle.pleinmalin.ui.home.HomeUiState
import fr.unilasalle.pleinmalin.ui.home.NearestStation
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Accueil piloté par des états de test : affichage selon la localisation et la station trouvée. */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun text(id: Int, vararg args: Any) = rule.activity.getString(id, *args)

    private val now = Instant.parse("2026-12-04T10:00:00Z")
    private val station = Station(
        id = 80000013, location = GeoPoint(49.898, 2.292), address = "7 Bd du Port d'Aval", city = "Amiens",
        postalCode = "80000", isHighway = false, brand = Brand("Total Access", null),
        prices = mapOf(FuelType.E10 to FuelPrice(1.849, now.minusSeconds(3600))), shortages = emptySet(),
        services = emptyList(), openingHours = OpeningHours.Unknown, isFavorite = false, fetchedAt = now
    )

    private fun setContent(state: HomeUiState, onStationClick: (Long) -> Unit = {}, onRequestPermission: () -> Unit = {}) {
        rule.setContent {
            PleinMalinTheme {
                HomeScreen(
                    uiState = state, onRefresh = {}, onRetryLocation = {}, onRequestPermission = onRequestPermission,
                    onSettingsClick = {}, onStationClick = onStationClick, onOpenMap = {}, onVehicleClick = {},
                    onAddVehicle = {}, contentPadding = PaddingValues()
                )
            }
        }
    }

    @Test
    fun deniedPermissionOffersToAllowLocation() {
        var requested = 0
        setContent(HomeUiState(firstName = "Camille", locationStatus = LocationStatus.PERMISSION_DENIED), onRequestPermission = { requested++ })
        rule.onNodeWithText(text(R.string.home_greeting, "Camille")).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.home_permission_title)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.onboarding_location_allow)).performClick()
        assertEquals(1, requested)
    }

    @Test
    fun nearestStationIsShownAndOpensTheMap() {
        var opened: Long? = null
        val state = HomeUiState(
            firstName = "Camille",
            vehicle = Vehicle(1, "Megane", listOf(FuelType.E10), 50, 6.0, isCurrent = true),
            locationStatus = LocationStatus.AVAILABLE,
            stationsLoaded = true,
            nearest = NearestStation(station, 0.79, null, FuelType.E10, station.prices[FuelType.E10], OpenStatus.OPEN, 92.45, null),
            now = now
        )
        setContent(state, onStationClick = { opened = it })
        rule.onNodeWithText("Total Access").assertIsDisplayed()
        rule.onNodeWithText("1,849 €").assertIsDisplayed()
        rule.onNodeWithText("92,45 €").assertIsDisplayed()
        rule.onNodeWithText("Total Access").performClick()
        assertEquals(80000013L, opened)
    }
}
