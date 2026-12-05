package fr.unilasalle.pleinmalin.ui.onboarding

import fr.unilasalle.pleinmalin.MainDispatcherRule
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.fake.FakeProfileRepository
import fr.unilasalle.pleinmalin.fake.FakeVehicleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profiles = FakeProfileRepository()
    private val vehicles = FakeVehicleRepository()
    private fun viewModel() = OnboardingViewModel(profiles, vehicles)

    /** Remplit les pages jusqu'à la page localisation. */
    private fun OnboardingViewModel.fillUntilLocation() {
        onNext()                       // bienvenue → prénom
        onFirstNameChange("Camille")
        onNext()                       // → véhicule
        onVehicleNameChange("Megane")
        onFuelToggle(FuelType.E10)
        onNext()                       // → enseigne
        onBrandSelect(KnownBrand.TOTALENERGIES)
        onNext()                       // → localisation
    }

    @Test
    fun emptyFirstNameBlocksTheNextPage() {
        val vm = viewModel()
        vm.onNext()
        vm.onNext()
        assertEquals(OnboardingStep.NAME, vm.uiState.value.step)
        assertTrue(vm.uiState.value.showNameError)

        vm.onFirstNameChange("Camille")
        assertFalse(vm.uiState.value.showNameError)   // l'erreur disparaît dès la saisie
    }

    @Test
    fun invalidVehicleBlocksTheNextPageAndShowsErrors() {
        val vm = viewModel()
        vm.onNext()
        vm.onFirstNameChange("Camille")
        vm.onNext()
        vm.onNext()
        assertEquals(OnboardingStep.VEHICLE, vm.uiState.value.step)
        assertTrue(vm.uiState.value.vehicleForm.showErrors)
    }

    @Test
    fun finishSavesEverythingAndCompletesOnboarding() = runTest {
        val vm = viewModel()
        vm.fillUntilLocation()
        assertEquals(OnboardingStep.LOCATION, vm.uiState.value.step)
        assertTrue(profiles.profile.value.onboardingCompleted.not())   // rien n'est enregistré avant la fin

        vm.finish()

        val profile = profiles.profile.value
        assertEquals("Camille", profile.firstName)
        assertEquals("TOTALENERGIES", profile.favoriteBrand)
        assertTrue(profile.onboardingCompleted)
        val vehicle = vehicles.vehicles.value.single()
        assertEquals("Megane", vehicle.name)
        assertTrue(vehicle.isCurrent)
    }

    @Test
    fun saveFailureIsReportedAndCanBeRetried() = runTest {
        vehicles.failOnSave = true
        val vm = viewModel()
        vm.fillUntilLocation()
        vm.finish()
        assertTrue(vm.uiState.value.saveFailed)
        assertFalse(vm.uiState.value.isSaving)
        assertFalse(profiles.profile.value.onboardingCompleted)

        vehicles.failOnSave = false
        vm.finish()
        assertTrue(profiles.profile.value.onboardingCompleted)
    }

    @Test
    fun relaunchedOnboardingIsPrefilledAndUpdatesTheExistingVehicle() = runTest {
        profiles.profile.value = UserProfile("Camille", "ESSO", 10, onboardingCompleted = false)
        vehicles.vehicles.value = listOf(Vehicle(7, "Megane", listOf(FuelType.GAZOLE), 60, 5.0, isCurrent = true))

        val vm = viewModel()
        assertEquals("Camille", vm.uiState.value.firstName)
        assertEquals(KnownBrand.ESSO, vm.uiState.value.favoriteBrand)
        assertEquals("Megane", vm.uiState.value.vehicleForm.name)

        repeat(4) { vm.onNext() }
        vm.onVehicleNameChange("Megane IV")
        vm.finish()

        assertEquals(listOf("Megane IV"), vehicles.vehicles.value.map { it.name })   // pas de doublon
    }

    @Test
    fun restartAfterCompletionStartsAgainFromTheFirstPagePrefilled() = runTest {
        val vm = viewModel()
        vm.fillUntilLocation()
        vm.finish()
        assertTrue(profiles.profile.value.onboardingCompleted)

        // Relancé depuis les paramètres : même instance de ViewModel (portée Activity)
        profiles.setOnboardingCompleted(false)
        vm.restart()
        val state = vm.uiState.value
        assertEquals(OnboardingStep.WELCOME, state.step)
        assertFalse(state.isSaving)
        assertEquals("Camille", state.firstName)
        assertEquals(vehicles.vehicles.value.single().id, state.existingVehicleId)

        repeat(4) { vm.onNext() }
        vm.finish()   // ne doit pas rester bloqué ni créer de second véhicule
        assertTrue(profiles.profile.value.onboardingCompleted)
        assertEquals(1, vehicles.vehicles.value.size)
    }

    @Test
    fun backGoesToThePreviousPageButNotBeforeTheFirst() {
        val vm = viewModel()
        vm.onBack()
        assertEquals(OnboardingStep.WELCOME, vm.uiState.value.step)
        vm.onNext()
        vm.onBack()
        assertEquals(OnboardingStep.WELCOME, vm.uiState.value.step)
    }
}
