package fr.unilasalle.pleinmalin.ui.settings

import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.AppTextField
import fr.unilasalle.pleinmalin.ui.components.BackTopBar
import fr.unilasalle.pleinmalin.ui.components.BrandBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.util.openUrl

/** Source de données créditée dans "À propos". */
private data class DataSource(val name: String, val usageRes: Int, val url: String)

private val DATA_SOURCES = listOf(
    DataSource("prix-carburants (data.economie.gouv.fr)", R.string.settings_source_prices, "https://data.economie.gouv.fr/explore/dataset/prix-des-carburants-en-france-flux-instantane-v2/"),
    DataSource("OpenStreetMap / Overpass", R.string.settings_source_brands, "https://www.openstreetmap.org/copyright"),
    DataSource("Wikidata / Wikimedia Commons", R.string.settings_source_logos, "https://commons.wikimedia.org"),
    DataSource("OpenFreeMap", R.string.settings_source_map, "https://openfreemap.org"),
    DataSource("Géoplateforme IGN", R.string.settings_source_geocoding, "https://geoservices.ign.fr/documentation/services/services-geoplateforme/geocodage"),
    DataSource("OSRM", R.string.settings_source_routing, "https://project-osrm.org")
)

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBackClick: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onBrandSelect: (KnownBrand?) -> Unit,
    onRadiusSelect: (Int) -> Unit,
    onManageVehicles: () -> Unit,
    onReplayOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmReplay by rememberSaveable { mutableStateOf(false) }
    AppBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            BackTopBar(title = stringResource(R.string.settings_title), onBackClick = onBackClick)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Section(stringResource(R.string.settings_profile)) {
                        AppTextField(
                            value = uiState.firstName,
                            onValueChange = onFirstNameChange,
                            label = stringResource(R.string.onboarding_name_label),
                            error = if (uiState.showNameError && !uiState.isLoading) stringResource(R.string.settings_name_error) else null,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done)
                        )
                    }

                    Section(
                        title = stringResource(R.string.settings_brand),
                        subtitle = stringResource(R.string.settings_brand_hint)
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BrandChip(brand = null, selected = uiState.favoriteBrand == null, onClick = { onBrandSelect(null) })
                            KnownBrand.entries.forEach { brand ->
                                BrandChip(brand = brand, selected = uiState.favoriteBrand == brand, onClick = { onBrandSelect(brand) })
                            }
                        }
                    }

                    Section(
                        title = stringResource(R.string.settings_radius),
                        subtitle = stringResource(R.string.settings_radius_hint)
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            UserProfile.RADIUS_CHOICES_KM.forEach { radius ->
                                FilterChip(
                                    selected = uiState.radiusKm == radius,
                                    onClick = { onRadiusSelect(radius) },
                                    label = { Text(stringResource(R.string.value_km, radius)) },
                                    colors = selectedChipColors()
                                )
                            }
                        }
                    }

                    GlassSurface(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
                        LinkRow(
                            iconRes = R.drawable.ic_car,
                            title = stringResource(R.string.settings_vehicles),
                            subtitle = pluralStringResource(R.plurals.settings_vehicle_count, uiState.vehicleCount, uiState.vehicleCount),
                            onClick = onManageVehicles
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        LinkRow(
                            iconRes = R.drawable.ic_refresh,
                            title = stringResource(R.string.settings_replay_onboarding),
                            subtitle = stringResource(R.string.settings_replay_onboarding_hint),
                            onClick = { confirmReplay = true }
                        )
                    }

                    AboutSection()
                }
            }
        }
    }

    if (confirmReplay) {
        AlertDialog(
            onDismissRequest = { confirmReplay = false },
            title = { Text(stringResource(R.string.settings_replay_onboarding)) },
            text = { Text(stringResource(R.string.settings_replay_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmReplay = false
                    onReplayOnboarding()
                }) { Text(stringResource(R.string.settings_replay_start)) }
            },
            dismissButton = { TextButton(onClick = { confirmReplay = false }) { Text(stringResource(R.string.cancel)) } },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun Section(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
        }
        Column(modifier = Modifier.padding(top = 12.dp), content = content)
    }
}

@Composable
private fun BrandChip(brand: KnownBrand?, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(brand?.displayName ?: stringResource(R.string.onboarding_brand_none)) },
        leadingIcon = { BrandBadge(brand, size = FilterChipDefaults.IconSize) },
        colors = selectedChipColors()
    )
}

@Composable
private fun selectedChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.primary
)

@Composable
private fun LinkRow(@DrawableRes iconRes: Int, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** À propos : version et crédits des sources de données (exigés par leurs licences). */
@Composable
private fun AboutSection() {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_META_DATA).versionName }
            .getOrNull().orEmpty()
    }
    Section(
        title = stringResource(R.string.settings_about),
        subtitle = stringResource(R.string.settings_version, version)
    ) {
        Text(
            text = stringResource(R.string.settings_sources),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        DATA_SOURCES.forEach { source ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { openUrl(context, source.url) }
                    .padding(vertical = 8.dp)
            ) {
                Text(source.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(stringResource(source.usageRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            text = stringResource(R.string.settings_licenses),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
