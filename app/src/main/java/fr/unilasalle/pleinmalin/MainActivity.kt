package fr.unilasalle.pleinmalin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import fr.unilasalle.pleinmalin.ui.PleinMalinRoot
import fr.unilasalle.pleinmalin.ui.theme.PleinMalinTheme

/**
 * Unique Activity de l'application (déclarée dans le Manifest avec MAIN / LAUNCHER).
 * Tous les écrans sont des composables gérés par Navigation Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PleinMalinTheme {
                PleinMalinRoot()
            }
        }
    }
}
