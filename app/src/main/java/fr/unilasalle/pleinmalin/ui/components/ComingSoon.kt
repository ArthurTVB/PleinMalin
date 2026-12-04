package fr.unilasalle.pleinmalin.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Carte provisoire décrivant ce que contiendra un écran.
 * Sert uniquement pendant la construction de la navigation ; remplacée écran par écran.
 */
@Composable
fun ComingSoon(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    GlassSurface(modifier = modifier.widthIn(max = 560.dp).fillMaxWidth()) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
