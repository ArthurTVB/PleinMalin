package fr.unilasalle.pleinmalin.ui.app

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.fake.FakeBrandLogoRepository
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
        val states = collectInBackground(AppViewModel(profiles, FakeBrandLogoRepository()).uiState)
        profiles.profile.update { it.copy(onboardingCompleted = true) }
        assertEquals(listOf(AppUiState.Loading, AppUiState.Onboarding, AppUiState.Ready), states)
    }

    @Test
    fun exposesKnownLogos() = runTest {
        val logos = FakeBrandLogoRepository()
        val vm = AppViewModel(FakeProfileRepository(), logos)
        collectInBackground(vm.logoUrls)
        logos.logos.value = mapOf("Q154037" to "https://exemple/logo.png")
        assertEquals("https://exemple/logo.png", vm.logoUrls.value["Q154037"])
    }
}
