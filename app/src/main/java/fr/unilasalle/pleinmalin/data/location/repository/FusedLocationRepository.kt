package fr.unilasalle.pleinmalin.data.location.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import fr.unilasalle.pleinmalin.data.common.model.GeoPoint
import fr.unilasalle.pleinmalin.data.location.model.LocationPermissionException
import fr.unilasalle.pleinmalin.data.location.model.LocationUnavailableException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.tasks.await

/**
 * Position via le Fused Location Provider des Google Play Services
 * (combine GPS, Wi-Fi et réseau mobile pour une position rapide et économe).
 */
class FusedLocationRepository(private val context: Context) : LocationRepository {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    override fun hasPermission(): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    // La permission est vérifiée juste au-dessus par hasPermission() ; lint ne sait pas le voir
    // await(cancellation) : annule la recherche GPS si l'écran est quitté (API marquée expérimentale)
    @SuppressLint("MissingPermission")
    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun getCurrentLocation(): GeoPoint {
        if (!hasPermission()) throw LocationPermissionException()
        val cancellation = CancellationTokenSource()
        // Précision "équilibrée" (~100 m) : suffisante pour trouver des stations, plus rapide et économe
        val location = client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token)
            .await(cancellation)
            ?: client.lastLocation.await()   // repli : dernière position connue
        return location?.let { GeoPoint(it.latitude, it.longitude) } ?: throw LocationUnavailableException()
    }
}
