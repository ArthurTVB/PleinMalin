package fr.unilasalle.pleinmalin.ui.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.components.AppTextField
import fr.unilasalle.pleinmalin.ui.components.BrandBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.vehicles.form.VehicleForm

@Composable
internal fun WelcomePage() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        HeroIcon(R.drawable.ic_fuel)
        PageTitle(R.string.onboarding_welcome_title, centered = true)
        PageSubtitle(R.string.onboarding_welcome_subtitle, centered = true)
        GlassSurface(modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FeatureLine(R.drawable.ic_map, R.string.onboarding_feature_map)
                FeatureLine(R.drawable.ic_car, R.string.onboarding_feature_vehicle)
                FeatureLine(R.drawable.ic_location, R.string.onboarding_feature_route)
            }
        }
    }
}

@Composable
internal fun NamePage(uiState: OnboardingUiState, onFirstNameChange: (String) -> Unit, onDone: () -> Unit) {
    PageTitle(R.string.onboarding_name_title)
    PageSubtitle(R.string.onboarding_name_subtitle)
    AppTextField(
        value = uiState.firstName,
        onValueChange = onFirstNameChange,
        label = stringResource(R.string.onboarding_name_label),
        error = if (uiState.showNameError) stringResource(R.string.onboarding_name_error) else null,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier.padding(top = 24.dp)
    )
}

@Composable
internal fun VehiclePage(
    uiState: OnboardingUiState,
    onNameChange: (String) -> Unit,
    onFuelToggle: (FuelType) -> Unit,
    onTankChange: (String) -> Unit,
    onConsumptionChange: (String) -> Unit
) {
    PageTitle(R.string.onboarding_vehicle_title)
    PageSubtitle(R.string.onboarding_vehicle_subtitle)
    VehicleForm(
        state = uiState.vehicleForm,
        onNameChange = onNameChange,
        onFuelToggle = onFuelToggle,
        onTankChange = onTankChange,
        onConsumptionChange = onConsumptionChange,
        modifier = Modifier.padding(top = 24.dp)
    )
}

@Composable
internal fun BrandPage(selected: KnownBrand?, onSelect: (KnownBrand?) -> Unit) {
    PageTitle(R.string.onboarding_brand_title)
    PageSubtitle(R.string.onboarding_brand_subtitle)
    FlowRow(
        modifier = Modifier.padding(top = 24.dp).fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BrandChoice(brand = null, selected = selected == null, onClick = { onSelect(null) })
        KnownBrand.entries.forEach { brand ->
            BrandChoice(brand = brand, selected = selected == brand, onClick = { onSelect(brand) })
        }
    }
}

@Composable
internal fun LocationPage() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        HeroIcon(R.drawable.ic_location)
        PageTitle(R.string.onboarding_location_title, centered = true)
        PageSubtitle(R.string.onboarding_location_subtitle, centered = true)
    }
}

/** Enseigne sélectionnable : pastille + nom, bordure rouge si choisie. */
@Composable
private fun BrandChoice(brand: KnownBrand?, selected: Boolean, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = if (selected) 0.95f else 0.6f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandBadge(brand = brand, size = 44.dp)
        Text(
            text = brand?.displayName ?: stringResource(R.string.onboarding_brand_none),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun HeroIcon(@DrawableRes iconRes: Int) {
    Box(
        modifier = Modifier
            .padding(bottom = 24.dp)
            .size(96.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun FeatureLine(@DrawableRes iconRes: Int, @StringRes textRes: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(iconRes), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
private fun PageTitle(@StringRes textRes: Int, centered: Boolean = false) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.headlineMedium,
        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PageSubtitle(@StringRes textRes: Int, centered: Boolean = false) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
    )
}
