package fr.unilasalle.pleinmalin.ui.vehicles.form

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.components.AppTextField
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.components.labelRes

/**
 * Formulaire véhicule : nom, carburants (ordre de préférence), réservoir, consommation.
 * Composant sans état : tout vient de [state], chaque saisie remonte par un callback.
 */
@Composable
fun VehicleForm(
    state: VehicleFormState,
    onNameChange: (String) -> Unit,
    onFuelToggle: (FuelType) -> Unit,
    onTankChange: (String) -> Unit,
    onConsumptionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val errors = if (state.showErrors) state.errors else emptySet()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppTextField(
            value = state.name,
            onValueChange = onNameChange,
            label = stringResource(R.string.vehicle_name_label),
            error = when {
                VehicleFormError.NAME_EMPTY in errors -> stringResource(R.string.vehicle_error_name)
                VehicleFormError.NAME_TOO_LONG in errors ->
                    stringResource(R.string.vehicle_error_name_length, VehicleFormState.MAX_NAME_LENGTH)
                else -> null
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            )
        )

        GlassSurface {
            Text(stringResource(R.string.vehicle_fuels_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.vehicle_fuels_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FuelType.entries.forEach { fuel ->
                    val rank = state.fuels.indexOf(fuel).takeIf { it >= 0 }?.plus(1)
                    FuelChoice(fuel = fuel, rank = rank, onClick = { onFuelToggle(fuel) })
                }
            }
            if (VehicleFormError.NO_FUEL in errors) {
                Text(
                    text = stringResource(R.string.vehicle_error_fuel),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                value = state.tankCapacity,
                onValueChange = onTankChange,
                label = stringResource(R.string.vehicle_tank_label),
                suffix = stringResource(R.string.unit_liters),
                error = if (VehicleFormError.TANK_INVALID in errors) stringResource(R.string.vehicle_error_tank) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f)
            )
            AppTextField(
                value = state.consumption,
                onValueChange = onConsumptionChange,
                label = stringResource(R.string.vehicle_consumption_label),
                suffix = stringResource(R.string.unit_l_per_100),
                error = if (VehicleFormError.CONSUMPTION_INVALID in errors) stringResource(R.string.vehicle_error_consumption) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                modifier = Modifier.weight(1f)
            )
        }

        state.rangeKm?.let { range ->
            Text(
                text = stringResource(R.string.vehicle_range, range),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Carburant sélectionnable : étiquette + rang de préférence en pastille rouge. */
@Composable
private fun FuelChoice(fuel: FuelType, rank: Int?, onClick: () -> Unit) {
    val selected = rank != null
    Column(
        modifier = Modifier
            .width(76.dp)
            .clip(MaterialTheme.shapes.small)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            FuelBadge(fuel = fuel, size = 48.dp, modifier = Modifier.alpha(if (selected) 1f else 0.35f))
            if (rank != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-6).dp)   // déborde de l'étiquette : ne cache pas son texte
                        .size(20.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(rank.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(
            text = stringResource(fuel.labelRes),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
