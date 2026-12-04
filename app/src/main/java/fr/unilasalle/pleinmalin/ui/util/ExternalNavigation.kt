package fr.unilasalle.pleinmalin.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint

/**
 * Délègue le guidage aux applications GPS du téléphone (Google Maps, Waze, Plans...) :
 * l'intent "geo:" est proposé à toutes les applications capables de l'ouvrir, via un sélecteur.
 */
fun openNavigationApp(context: Context, destination: GeoPoint, label: String) {
    val coordinates = "${destination.latitude},${destination.longitude}"
    val uri = "geo:$coordinates?q=$coordinates(${android.net.Uri.encode(label)})".toUri()
    val chooser = Intent.createChooser(Intent(Intent.ACTION_VIEW, uri), context.getString(R.string.map_navigate_with))
    try {
        context.startActivity(chooser)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.map_no_navigation_app, Toast.LENGTH_LONG).show()
    }
}
