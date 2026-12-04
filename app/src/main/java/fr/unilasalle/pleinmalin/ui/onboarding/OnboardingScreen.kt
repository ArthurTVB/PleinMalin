package fr.unilasalle.pleinmalin.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.GlassIconButton
import fr.unilasalle.pleinmalin.ui.components.PrimaryButton
import fr.unilasalle.pleinmalin.ui.components.TertiaryButton

/**
 * Structure commune à toutes les pages : progression en haut, contenu animé, actions en bas.
 * Les actions restent visibles au-dessus du clavier (imePadding).
 */
@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onVehicleNameChange: (String) -> Unit,
    onFuelToggle: (FuelType) -> Unit,
    onTankChange: (String) -> Unit,
    onConsumptionChange: (String) -> Unit,
    onBrandSelect: (KnownBrand?) -> Unit,
    onAllowLocation: () -> Unit,
    onSkipLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OnboardingTopBar(uiState = uiState, onBack = onBack)

            AnimatedContent(
                targetState = uiState.step,
                transitionSpec = {
                    // Glisse vers la gauche en avançant, vers la droite en revenant
                    val forward = targetState.ordinal > initialState.ordinal
                    slideInHorizontally { width -> if (forward) width else -width } togetherWith
                        slideOutHorizontally { width -> if (forward) -width else width }
                },
                label = "onboardingStep",
                modifier = Modifier.weight(1f)
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                        when (step) {
                            OnboardingStep.WELCOME -> WelcomePage()
                            OnboardingStep.NAME -> NamePage(uiState, onFirstNameChange, onNext)
                            OnboardingStep.VEHICLE -> VehiclePage(
                                uiState, onVehicleNameChange, onFuelToggle, onTankChange, onConsumptionChange
                            )
                            OnboardingStep.BRAND -> BrandPage(uiState.favoriteBrand, onBrandSelect)
                            OnboardingStep.LOCATION -> LocationPage()
                        }
                    }
                }
            }

            if (uiState.saveFailed) {
                Text(
                    text = stringResource(R.string.onboarding_save_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            OnboardingActions(uiState, onNext, onAllowLocation, onSkipLocation)
        }
    }
}

@Composable
private fun OnboardingTopBar(uiState: OnboardingUiState, onBack: () -> Unit) {
    val progressDescription = stringResource(R.string.onboarding_progress, uiState.stepIndex + 1, uiState.stepCount)
    Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
        if (!uiState.isFirstStep) {
            GlassIconButton(
                iconRes = R.drawable.ic_arrow_back,
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .semantics { contentDescription = progressDescription },
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(uiState.stepCount) { index -> ProgressDot(active = index == uiState.stepIndex, done = index < uiState.stepIndex) }
        }
    }
}

/** Point de progression : allongé et rouge pour la page actuelle. */
@Composable
private fun ProgressDot(active: Boolean, done: Boolean) {
    val width by animateDpAsState(if (active) 24.dp else 8.dp, label = "dotWidth")
    val color by animateColorAsState(
        when {
            active -> MaterialTheme.colorScheme.primary
            done -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else -> MaterialTheme.colorScheme.outline
        },
        label = "dotColor"
    )
    Box(Modifier.width(width).height(8.dp).background(color, CircleShape))
}

@Composable
private fun OnboardingActions(
    uiState: OnboardingUiState,
    onNext: () -> Unit,
    onAllowLocation: () -> Unit,
    onSkipLocation: () -> Unit
) {
    Column(
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (uiState.step == OnboardingStep.LOCATION) {
            PrimaryButton(
                text = stringResource(R.string.onboarding_location_allow),
                onClick = onAllowLocation,
                isLoading = uiState.isSaving,
                iconRes = R.drawable.ic_location,
                modifier = Modifier.fillMaxWidth()
            )
            TertiaryButton(text = stringResource(R.string.onboarding_location_later), onClick = onSkipLocation)
        } else {
            PrimaryButton(
                text = stringResource(
                    if (uiState.step == OnboardingStep.WELCOME) R.string.onboarding_start else R.string.onboarding_next
                ),
                onClick = onNext,
                modifier = Modifier.fillMaxWidth()
            )
            // Même hauteur que la page localisation : les boutons ne "sautent" pas d'une page à l'autre
            Spacer(Modifier.size(48.dp))
        }
    }
}
