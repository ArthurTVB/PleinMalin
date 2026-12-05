package fr.unilasalle.pleinmalin.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.ui.settings.SettingsScreen
import fr.unilasalle.pleinmalin.ui.settings.SettingsUiState
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Paramètres : choix de l'enseigne et du rayon, relance de l'introduction après confirmation. */
@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun text(id: Int, vararg args: Any) = rule.activity.getString(id, *args)

    @Test
    fun choicesAreSentAndReplayAsksForConfirmation() {
        var brand: KnownBrand? = null
        var radius: Int? = null
        var replays = 0
        rule.setContent {
            PleinMalinTheme {
                SettingsScreen(
                    uiState = SettingsUiState(isLoading = false, firstName = "Camille", vehicleCount = 1),
                    onBackClick = {}, onFirstNameChange = {},
                    onBrandSelect = { brand = it }, onRadiusSelect = { radius = it },
                    onManageVehicles = {}, onReplayOnboarding = { replays++ }
                )
            }
        }
        rule.onNodeWithText("Camille").assertIsDisplayed()
        rule.onNodeWithText("Esso").performScrollTo().performClick()
        rule.onNodeWithText(text(R.string.value_km, 20)).performScrollTo().performClick()
        assertEquals(KnownBrand.ESSO, brand)
        assertEquals(20, radius)

        rule.onNodeWithText(text(R.string.settings_replay_onboarding)).performScrollTo().performClick()
        assertEquals(0, replays)                                         // rien sans confirmation
        rule.onNodeWithText(text(R.string.settings_replay_start)).performClick()
        assertEquals(1, replays)
    }
}
