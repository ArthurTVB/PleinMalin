package fr.unilasalle.pleinmalin.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingScreen
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingStep
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingUiState
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Écran d'onboarding piloté par un état de test (sans ViewModel ni base de données). */
@RunWith(AndroidJUnit4::class)
class OnboardingScreenTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun text(id: Int) = rule.activity.getString(id)

    @Test
    fun nameErrorIsDisplayed() {
        rule.setContent {
            PleinMalinTheme {
                OnboardingScreen(
                    OnboardingUiState(step = OnboardingStep.NAME, showNameError = true),
                    {}, {}, {}, {}, {}, {}, {}, {}, {}, {}
                )
            }
        }
        rule.onNodeWithText(text(R.string.onboarding_name_error)).assertIsDisplayed()
    }

    @Test
    fun locationPageOffersToSkip() {
        var skipped = 0
        var state by mutableStateOf(OnboardingUiState(step = OnboardingStep.LOCATION))
        rule.setContent {
            PleinMalinTheme {
                OnboardingScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, onSkipLocation = { skipped++ })
            }
        }
        rule.onNodeWithText(text(R.string.onboarding_location_allow)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.onboarding_location_later)).performClick()
        assertEquals(1, skipped)
    }
}
