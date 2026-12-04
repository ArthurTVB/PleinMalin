package fr.unilasalle.pleinmalin.ui.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.components.BrandBadge
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton
import fr.unilasalle.pleinmalin.ui.components.SecondaryButton
import fr.unilasalle.pleinmalin.ui.components.labelRes
import fr.unilasalle.pleinmalin.ui.map.MapFilters
import fr.unilasalle.pleinmalin.ui.util.formatPricePerLiter

/**
 * Feuille des filtres : carburant (indépendant du véhicule), prix maximal, enseignes, ouvert maintenant.
 * Les choix restent un brouillon local jusqu'à "Appliquer" : fermer la feuille annule.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersSheet(
    filters: MapFilters,
    onApply: (MapFilters) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf(filters) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(stringResource(R.string.map_filters_title), style = MaterialTheme.typography.headlineSmall)

            Section(stringResource(R.string.map_filters_fuel)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = draft.fuel == null,
                        onClick = { draft = draft.copy(fuel = null) },
                        label = { Text(stringResource(R.string.map_filters_fuel_vehicle)) }
                    )
                    FuelType.entries.forEach { fuel ->
                        FilterChip(
                            selected = draft.fuel == fuel,
                            onClick = { draft = draft.copy(fuel = fuel) },
                            label = { Text(stringResource(fuel.labelRes)) },
                            leadingIcon = { FuelBadge(fuel, size = FilterChipDefaults.IconSize) }
                        )
                    }
                }
            }

            Section(stringResource(R.string.map_filters_price)) {
                ToggleRow(
                    label = draft.maxPrice?.let { stringResource(R.string.map_filters_price_max, formatPricePerLiter(it)) }
                        ?: stringResource(R.string.map_filters_price_any),
                    checked = draft.maxPrice != null,
                    onCheckedChange = { enabled -> draft = draft.copy(maxPrice = if (enabled) DEFAULT_MAX_PRICE else null) }
                )
                draft.maxPrice?.let { maxPrice ->
                    Slider(
                        value = maxPrice.toFloat(),
                        onValueChange = { draft = draft.copy(maxPrice = (it * 100).toInt() / 100.0) },
                        valueRange = MapFilters.MIN_PRICE.toFloat()..MapFilters.MAX_PRICE.toFloat()
                    )
                }
            }

            Section(stringResource(R.string.map_filters_brands)) {
                Text(
                    text = stringResource(R.string.map_filters_brands_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KnownBrand.entries.forEach { brand ->
                        FilterChip(
                            selected = brand in draft.brands,
                            onClick = {
                                draft = draft.copy(brands = if (brand in draft.brands) draft.brands - brand else draft.brands + brand)
                            },
                            label = { Text(brand.displayName) },
                            leadingIcon = { BrandBadge(brand, size = FilterChipDefaults.IconSize) }
                        )
                    }
                    FilterChip(
                        selected = draft.includeOtherBrands,
                        onClick = { draft = draft.copy(includeOtherBrands = !draft.includeOtherBrands) },
                        label = { Text(stringResource(R.string.map_filters_other_brands)) },
                        leadingIcon = { BrandBadge(null, size = FilterChipDefaults.IconSize) }
                    )
                }
            }

            ToggleRow(
                label = stringResource(R.string.map_filters_open_now),
                checked = draft.openNowOnly,
                onCheckedChange = { draft = draft.copy(openNowOnly = it) }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.map_filters_reset),
                    onClick = { draft = MapFilters() },
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.map_filters_apply),
                    onClick = { onApply(draft) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
        content()
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

private const val DEFAULT_MAX_PRICE = 1.90
