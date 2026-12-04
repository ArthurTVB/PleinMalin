package fr.unilasalle.pleinmalin.ui.vehicles.preview

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme
import fr.unilasalle.pleinmalin.ui.vehicles.VehiclesScreen
import fr.unilasalle.pleinmalin.ui.vehicles.VehiclesUiState

private val sampleVehicles = listOf(
    Vehicle(1, "Megane", listOf(FuelType.GAZOLE), 60, 5.0, isCurrent = true),
    Vehicle(2, "SUV", listOf(FuelType.E10, FuelType.SP98, FuelType.E85), 45, 7.5, isCurrent = false)
)

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun VehiclesPreview() {
    PleinMalinTheme {
        VehiclesScreen(VehiclesUiState(isLoading = false, vehicles = sampleVehicles), {}, {}, {}, {}, {}, {}, PaddingValues())
    }
}

@Preview(showBackground = true, heightDp = 500)
@Composable
private fun EmptyVehiclesPreview() {
    PleinMalinTheme {
        VehiclesScreen(VehiclesUiState(isLoading = false), {}, {}, {}, {}, {}, {}, PaddingValues())
    }
}
