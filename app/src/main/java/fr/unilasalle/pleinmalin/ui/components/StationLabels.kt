package fr.unilasalle.pleinmalin.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.brand.model.KnownBrand
import fr.unilasalle.pleinmalin.data.station.model.Station

/** Enseigne reconnue de la station (pour la pastille de couleur), null si inconnue. */
val Station.knownBrand: KnownBrand? get() = KnownBrand.fromName(brand?.name)

/** Nom affiché : l'enseigne si elle est connue, sinon "Station-service". */
@Composable
fun stationTitle(station: Station): String = station.brand?.name ?: stringResource(R.string.station_generic)

/** "7 Bd du Port d'Aval, 80000 Amiens" */
fun Station.fullAddress(): String =
    listOf(address, listOf(postalCode, city).filter { it.isNotBlank() }.joinToString(" "))
        .filter { it.isNotBlank() }
        .joinToString(", ")
