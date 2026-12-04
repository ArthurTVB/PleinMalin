package fr.unilasalle.pleinmalin.ui.vehicles.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.BackTopBar
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleForm

@Composable
fun VehicleEditorScreen(
    uiState: VehicleEditorUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onFuelToggle: (FuelType) -> Unit,
    onTankChange: (String) -> Unit,
    onConsumptionChange: (String) -> Unit,
    onMakeCurrentChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize().imePadding().navigationBarsPadding()) {
            BackTopBar(
                title = stringResource(if (uiState.isEditing) R.string.vehicle_editor_edit_title else R.string.vehicle_editor_add_title),
                onBackClick = onBack
            )
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(32.dp))
                return@Column
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    VehicleForm(
                        state = uiState.form,
                        onNameChange = onNameChange,
                        onFuelToggle = onFuelToggle,
                        onTankChange = onTankChange,
                        onConsumptionChange = onConsumptionChange
                    )
                    if (!uiState.isEditing) {
                        MakeCurrentSwitch(checked = uiState.makeCurrent, onCheckedChange = onMakeCurrentChange)
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.saveFailed) {
                    Text(
                        text = stringResource(R.string.vehicle_editor_save_error),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                PrimaryButton(
                    text = stringResource(R.string.save),
                    onClick = onSave,
                    isLoading = uiState.isSaving,
                    iconRes = R.drawable.ic_check,
                    modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
                )
            }
        }
    }
}

/** Ligne entière cliquable (pas seulement l'interrupteur) : cible tactile plus grande. */
@Composable
private fun MakeCurrentSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.vehicle_editor_make_current), style = MaterialTheme.typography.titleSmall)
                Text(
                    text = stringResource(R.string.vehicle_editor_make_current_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}
