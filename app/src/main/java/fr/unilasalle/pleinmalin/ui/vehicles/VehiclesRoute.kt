package fr.unilasalle.pleinmalin.ui.vehicles

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.ComingSoon

/** Mes véhicules (provisoire). */
@Composable
fun VehiclesRoute(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    AppBackground(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(contentPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            ComingSoon(
                title = stringResource(R.string.nav_vehicles),
                description = stringResource(R.string.vehicles_coming_soon)
            )
        }
    }
}
