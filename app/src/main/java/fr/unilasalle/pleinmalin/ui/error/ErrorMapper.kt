package fr.unilasalle.pleinmalin.ui.error

import androidx.annotation.StringRes
import fr.unilasalle.pleinmalin.R
import java.io.IOException

/** Exception technique → message compréhensible par l'utilisateur. */
@StringRes
fun Throwable.toMessageRes(): Int = when (this) {
    is IOException -> R.string.error_network   // pas de réseau, délai dépassé...
    else -> R.string.error_server              // HTTP 4xx/5xx, JSON invalide...
}
