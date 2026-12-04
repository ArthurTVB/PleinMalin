package fr.unilasalle.pleinmalin.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.BackTopBar
import fr.unilasalle.pleinmalin.ui.components.ComingSoon

/** Paramètres (provisoire) : écran secondaire ouvert depuis l'accueil, sans barre de navigation. */
@Composable
fun SettingsRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BackTopBar(title = stringResource(R.string.settings_title), onBackClick = onBackClick)
            ComingSoon(
                title = stringResource(R.string.settings_title),
                description = stringResource(R.string.settings_coming_soon),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
