package fr.unilasalle.pleinmalin.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.Brand
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.routing.model.RouteEstimate
import fr.unilasalle.pleinmalin.data.station.model.FuelPrice
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.data.station.model.OpeningHours
import fr.unilasalle.pleinmalin.data.station.model.Station
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.map.SelectedStation
import fr.unilasalle.pleinmalin.ui.map.station.StationDetails
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Fiche station : coûts calculés, prix, rupture, et bouton favori. */
@RunWith(AndroidJUnit4::class)
class StationDetailsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun text(id: Int) = rule.activity.getString(id)

    private val now = Instant.parse("2026-12-04T10:00:00Z")
    private val station = Station(
        id = 1, location = GeoPoint(50.63, 3.06), address = "72 Avenue Kennedy", city = "Lille", postalCode = "59000",
        isHighway = false, brand = Brand("Esso", null),
        prices = mapOf(
            FuelType.E10 to FuelPrice(1.825, now.minusSeconds(3600)),
            FuelType.E85 to FuelPrice(0.899, now.minusSeconds(3600))
        ),
        shortages = setOf(FuelType.E85), services = listOf("Lavage automatique"),
        openingHours = OpeningHours(automate24h = true, days = emptyMap()), isFavorite = false, fetchedAt = now
    )

    @Test
    fun showsCostsPricesAndTogglesFavorite() {
        var favorite: Boolean? = null
        rule.setContent {
            PleinMalinTheme {
                StationDetails(
                    selected = SelectedStation(
                        station = station,
                        route = RouteEstimate(1.4, 4, isApproximate = false),
                        fuel = FuelType.E10,
                        pricePerLiter = 1.825,
                        fullTankCost = 91.25,
                        tripCost = 0.15,
                        openStatus = OpenStatus.OPEN
                    ),
                    vehicle = Vehicle(1, "Megane", listOf(FuelType.E10), 50, 6.0, isCurrent = true),
                    now = now,
                    onToggleFavorite = { favorite = it },
                    onClose = {}
                )
            }
        }
        rule.onNodeWithText("Esso").assertIsDisplayed()
        rule.onNodeWithText("91,25 €").assertIsDisplayed()
        rule.onNodeWithText("0,15 €").assertIsDisplayed()
        rule.onNodeWithText("1,825 €").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(text(R.string.map_shortage)).performScrollTo().assertIsDisplayed()   // E85 en rupture
        rule.onNodeWithText(text(R.string.map_favorite_add)).performScrollTo().performClick()
        assertEquals(true, favorite)
    }
}
