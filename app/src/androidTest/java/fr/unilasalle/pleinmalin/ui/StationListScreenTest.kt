package fr.unilasalle.pleinmalin.ui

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
import fr.unilasalle.pleinmalin.ui.common.LocationStatus
import fr.unilasalle.pleinmalin.ui.map.PriceLevel
import fr.unilasalle.pleinmalin.ui.stations.StationListItem
import fr.unilasalle.pleinmalin.ui.stations.StationListScreen
import fr.unilasalle.pleinmalin.ui.stations.StationListUiState
import fr.unilasalle.pleinmalin.ui.stations.StationSort
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Liste : affichage d'une station, choix de l'onglet et du rayon, ouverture d'une station. */
@RunWith(AndroidJUnit4::class)
class StationListScreenTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun text(id: Int, vararg args: Any) = rule.activity.getString(id, *args)

    private val now = Instant.parse("2026-12-07T10:00:00Z")
    private val station = Station(
        id = 7, location = GeoPoint(50.63, 3.06), address = "72 Avenue Kennedy", city = "Lille", postalCode = "59000",
        isHighway = false, brand = Brand("Esso", null), prices = mapOf(FuelType.E10 to FuelPrice(1.829, now)),
        shortages = emptySet(), services = emptyList(), openingHours = OpeningHours.Unknown, isFavorite = false, fetchedAt = now
    )

    @Test
    fun stationIsShownAndUserChoicesAreSent() {
        var sort: StationSort? = null
        var radius: Int? = null
        var opened: Long? = null
        val state = StationListUiState(
            locationStatus = LocationStatus.AVAILABLE,
            items = listOf(StationListItem(station, 0.94, FuelType.E10, 1.829, PriceLevel.LOW, 91.45, OpenStatus.UNKNOWN)),
            stationsLoaded = true,
            now = now
        )
        rule.setContent {
            PleinMalinTheme {
                StationListScreen(
                    uiState = state, contentPadding = PaddingValues(), onRefresh = {},
                    onSortChange = { sort = it }, onRadiusChange = { radius = it }, onFiltersChange = {},
                    onStationClick = { opened = it }, onRequestPermission = {}, onOpenMap = {}
                )
            }
        }
        rule.onNodeWithText("Esso").assertIsDisplayed()
        rule.onNodeWithText("1,829 €").assertIsDisplayed()
        rule.onNodeWithText("940 m").assertIsDisplayed()

        rule.onNodeWithText(text(R.string.list_sort_distance)).performClick()
        rule.onNodeWithText(text(R.string.value_km, 5)).performClick()
        rule.onNodeWithText("Esso").performClick()
        assertEquals(StationSort.DISTANCE, sort)
        assertEquals(5, radius)
        assertEquals(7L, opened)
    }

    @Test
    fun emptyFavoritesExplainHowToAddSome() {
        rule.setContent {
            PleinMalinTheme {
                StationListScreen(
                    uiState = StationListUiState(sort = StationSort.FAVORITES, stationsLoaded = true),
                    contentPadding = PaddingValues(), onRefresh = {}, onSortChange = {}, onRadiusChange = {},
                    onFiltersChange = {}, onStationClick = {}, onRequestPermission = {}, onOpenMap = {}
                )
            }
        }
        rule.onNodeWithText(text(R.string.list_no_favorites_title)).assertIsDisplayed()
    }
}
