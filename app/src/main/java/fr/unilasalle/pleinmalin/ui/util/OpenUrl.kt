package fr.unilasalle.pleinmalin.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import fr.unilasalle.pleinmalin.R

/** Ouvre une page web dans le navigateur du téléphone. */
fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.settings_no_browser, Toast.LENGTH_SHORT).show()
    }
}
