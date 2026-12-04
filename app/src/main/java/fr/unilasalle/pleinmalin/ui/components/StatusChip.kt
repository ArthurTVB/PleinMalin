package fr.unilasalle.pleinmalin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import fr.unilasalle.pleinmalin.ui.theme.ErrorRed
import fr.unilasalle.pleinmalin.ui.theme.SuccessGreen

/** Petite pastille de texte colorée (ouvert, 24/24, autoroute...). */
@Composable
fun StatusChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .background(color.copy(alpha = 0.12f), MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

/** Ouvert / Fermé ; rien si les horaires sont inconnus. */
@Composable
fun OpenStatusChip(status: OpenStatus, modifier: Modifier = Modifier) {
    when (status) {
        OpenStatus.OPEN -> StatusChip(stringResource(R.string.station_open), SuccessGreen, modifier)
        OpenStatus.CLOSED -> StatusChip(stringResource(R.string.station_closed), ErrorRed, modifier)
        OpenStatus.UNKNOWN -> Unit
    }
}
