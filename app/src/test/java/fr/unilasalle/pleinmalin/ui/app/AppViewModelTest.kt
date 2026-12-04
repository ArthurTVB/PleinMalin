package fr.unilasalle.pleinmalin.ui.app

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.fake.FakeProfileRepository
import fr.unilasalle.pleinmalin.ui.AppUiState
import fr.unilasalle.pleinmalin.ui.AppViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun showsOnboardingUntilItIsCompleted() = runTest {
        val profiles = FakeProfileRepository()
        val states = collectInBackground(AppViewModel(profiles).uiState)
        profiles.profile.update { it.copy(onboardingCompleted = true) }
        assertEquals(listOf(AppUiState.Loading, AppUiState.Onboarding, AppUiState.Ready), states)
    }
}
