package fr.unilasalle.pleinmalin.ui.onboarding.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingScreen
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingStep
import fr.unilasalle.pleinmalin.ui.onboarding.OnboardingUiState
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleFormState

@Composable
private fun Preview(state: OnboardingUiState) {
    PleinMalinTheme {
        OnboardingScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun WelcomePreview() = Preview(OnboardingUiState())

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun VehiclePreview() = Preview(
    OnboardingUiState(
        step = OnboardingStep.VEHICLE,
        vehicleForm = VehicleFormState(name = "Megane", fuels = listOf(FuelType.E10, FuelType.SP98))
    )
)

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun BrandPreview() = Preview(OnboardingUiState(step = OnboardingStep.BRAND))
