package fr.unilasalle.pleinmalin.ui.settings

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.collectInBackground
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.FakeProfileRepository
import fr.unilasalle.pleinmalin.fake.FakeVehicleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profiles = FakeProfileRepository(UserProfile("Camille", "ESSO", 10, onboardingCompleted = true))
    private val vehicles = FakeVehicleRepository(listOf(Vehicle(1, "Megane", listOf(FuelType.E10), 50, 6.0, isCurrent = true)))

    @Test
    fun showsTheSavedProfile() = runTest {
        val vm = SettingsViewModel(profiles, vehicles)
        collectInBackground(vm.uiState)
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Camille", state.firstName)
        assertEquals(KnownBrand.ESSO, state.favoriteBrand)
        assertEquals(10, state.radiusKm)
        assertEquals(1, state.vehicleCount)
    }

    @Test
    fun validFirstNameIsSavedButAnEmptyOneIsNot() = runTest {
        val vm = SettingsViewModel(profiles, vehicles)
        collectInBackground(vm.uiState)
        vm.onFirstNameChange("Alex")
        assertEquals("Alex", profiles.profile.value.firstName)

        vm.onFirstNameChange("  ")
        assertTrue(vm.uiState.value.showNameError)
        assertEquals("Alex", profiles.profile.value.firstName)   // l'ancien prénom est conservé
    }

    @Test
    fun brandAndRadiusAreSavedImmediately() = runTest {
        val vm = SettingsViewModel(profiles, vehicles)
        collectInBackground(vm.uiState)
        vm.onBrandSelect(KnownBrand.TOTALENERGIES)
        vm.onRadiusSelect(20)
        assertEquals("TOTALENERGIES", profiles.profile.value.favoriteBrand)
        assertEquals(20, profiles.profile.value.searchRadiusKm)

        vm.onBrandSelect(null)
        assertNull(profiles.profile.value.favoriteBrand)
        assertNull(vm.uiState.value.favoriteBrand)
    }

    @Test
    fun replayingTheIntroductionResetsTheFlagOnly() = runTest {
        val vm = SettingsViewModel(profiles, vehicles)
        collectInBackground(vm.uiState)
        vm.onReplayOnboarding()
        assertFalse(profiles.profile.value.onboardingCompleted)
        assertEquals("Camille", profiles.profile.value.firstName)   // le profil n'est pas effacé
        assertEquals(1, vehicles.vehicles.value.size)
    }
}
