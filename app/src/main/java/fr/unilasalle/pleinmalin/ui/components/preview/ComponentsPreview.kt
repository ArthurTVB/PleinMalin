package fr.unilasalle.pleinmalin.ui.components.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.ui.components.AppBackground
import fr.unilasalle.pleinmalin.ui.components.FuelBadge
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme

@Preview(showBackground = true, widthDp = 380, heightDp = 260)
@Composable
private fun GlassSurfacePreview() {
    PleinMalinTheme {
        AppBackground {
            GlassSurface(modifier = Modifier.padding(16.dp)) {
                Text("Surface verre", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FuelType.entries.forEach { FuelBadge(it) }
                }
            }
        }
    }
}
