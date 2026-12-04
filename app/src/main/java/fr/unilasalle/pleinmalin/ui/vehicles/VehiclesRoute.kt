package fr.unilasalle.pleinmalin.ui.vehicles

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun VehiclesRoute(
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: VehiclesViewModel = viewModel(factory = VehiclesViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    VehiclesScreen(
        uiState = uiState,
        onAddClick = onAddClick,
        onEditClick = onEditClick,
        onSetCurrent = viewModel::onSetCurrent,
        onDeleteRequest = viewModel::onDeleteRequest,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        contentPadding = contentPadding,
        modifier = modifier
    )
}
