package fr.unilasalle.pleinmalin.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Navigation principale : changement d'onglet et ouverture/fermeture des paramètres. */
@RunWith(AndroidJUnit4::class)
class PleinMalinAppTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun text(id: Int) = rule.activity.getString(id)

    /** L'onglet de la barre de navigation portant ce libellé (et pas un simple texte identique). */
    private fun tab(labelId: Int) = rule.onNode(
        hasText(text(labelId)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
    )

    @Before
    fun setUp() {
        rule.setContent { PleinMalinTheme { PleinMalinApp() } }
    }

    @Test
    fun startsOnHomeTab() {
        rule.onNodeWithText(text(R.string.home_greeting_anonymous)).assertIsDisplayed()
        tab(R.string.nav_home).assertIsSelected()
    }

    @Test
    fun clickingATabShowsItsScreen() {
        tab(R.string.nav_vehicles).performClick()

        rule.onNodeWithText(text(R.string.vehicles_coming_soon)).assertIsDisplayed()
        tab(R.string.nav_vehicles).assertIsSelected()
    }

    @Test
    fun settingsOpensFromHomeAndBackReturnsHome() {
        rule.onNodeWithContentDescription(text(R.string.settings_title)).performClick()
        rule.onNodeWithText(text(R.string.settings_coming_soon)).assertIsDisplayed()

        rule.onNodeWithContentDescription(text(R.string.back)).performClick()
        rule.onNodeWithText(text(R.string.home_coming_soon)).assertIsDisplayed()
    }
}
