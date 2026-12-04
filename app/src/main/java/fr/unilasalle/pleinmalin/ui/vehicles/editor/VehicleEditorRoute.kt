package fr.unilasalle.pleinmalin.ui.vehicles.editor

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.unilasalle.pleinmalin.R

@Composable
fun VehicleEditorRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VehicleEditorViewModel = viewModel(factory = VehicleEditorViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnClose by rememberUpdatedState(onClose)

    // Événements ponctuels : retour à la liste après enregistrement
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                VehicleEditorEvent.Saved -> currentOnClose()
                VehicleEditorEvent.NotFound -> {
                    Toast.makeText(context, R.string.vehicle_editor_not_found, Toast.LENGTH_SHORT).show()
                    currentOnClose()
                }
            }
        }
    }

    VehicleEditorScreen(
        uiState = uiState,
        onBack = onClose,
        onNameChange = viewModel::onNameChange,
        onFuelToggle = viewModel::onFuelToggle,
        onTankChange = viewModel::onTankChange,
        onConsumptionChange = viewModel::onConsumptionChange,
        onMakeCurrentChange = viewModel::onMakeCurrentChange,
        onSave = viewModel::save,
        modifier = modifier
    )
}
