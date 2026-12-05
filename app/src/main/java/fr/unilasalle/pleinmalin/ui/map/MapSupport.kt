package fr.unilasalle.pleinmalin.ui.map

import android.app.ActivityManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Version d'OpenGL ES exigée par le moteur de rendu MapLibre (3.0, codée 0x00030000). */
private const val REQUIRED_GL_ES_VERSION = 0x30000

/**
 * Indique si l'appareil peut afficher la carte MapLibre.
 * Presque tous les téléphones Android 9+ gèrent OpenGL ES 3.0, mais pas certains émulateurs ou
 * appareils d'entrée de gamme : sans ce test, la carte resterait simplement vide.
 */
fun Context.isMapSupported(): Boolean {
    val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return true
    return runCatching { activityManager.deviceConfigurationInfo.reqGlEsVersion >= REQUIRED_GL_ES_VERSION }
        .getOrDefault(true)
}

/** Version composable de [isMapSupported], calculée une seule fois. */
@Composable
fun rememberMapSupported(): Boolean {
    val context = LocalContext.current
    return remember(context) { context.isMapSupported() }
}
