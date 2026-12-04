package fr.unilasalle.pleinmalin.ui.vehicles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.vehicle.model.Vehicle
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton

/**
 * Mes véhicules : liste (une colonne sur téléphone, plusieurs sur tablette),
 * choix du véhicule actuel, modification, suppression confirmée.
 */
@Composable
fun VehiclesScreen(
    uiState: VehiclesUiState,
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    onSetCurrent: (Long) -> Unit,
    onDeleteRequest: (Vehicle) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    AppBackground(modifier = modifier) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            return@AppBackground
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 340.dp),
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp + contentPadding.calculateStartPadding(layoutDirection),
                end = 16.dp,
                top = 16.dp,
                bottom = 16.dp + contentPadding.calculateBottomPadding()
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.vehicles_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            if (uiState.vehicles.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { EmptyVehicles() }
            } else {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(R.string.vehicles_current_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(uiState.vehicles, key = { it.id }) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        onSetCurrent = { onSetCurrent(vehicle.id) },
                        onEdit = { onEditClick(vehicle.id) },
                        onDelete = { onDeleteRequest(vehicle) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    PrimaryButton(
                        text = stringResource(R.string.vehicles_add),
                        onClick = onAddClick,
                        iconRes = R.drawable.ic_add,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        uiState.pendingDeletion?.let { vehicle ->
            DeleteVehicleDialog(vehicle = vehicle, onConfirm = onDeleteConfirm, onDismiss = onDeleteDismiss)
        }
    }
}

@Composable
private fun EmptyVehicles() {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.vehicles_empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.vehicles_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun DeleteVehicleDialog(vehicle: Vehicle, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.vehicles_delete_title, vehicle.name)) },
        text = {
            Text(
                stringResource(
                    if (vehicle.isCurrent) R.string.vehicles_delete_message_current else R.string.vehicles_delete_message
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.vehicles_delete_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface
    )
}
