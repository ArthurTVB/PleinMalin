package fr.unilasalle.pleinmalin.data.common.model

/** Coordonnées GPS en degrés décimaux (WGS 84). */
data class GeoPoint(val latitude: Double, val longitude: Double)

/**
 * Rectangle géographique (zone affichée sur la carte, zone de recherche...).
 * south/north = latitudes, west/east = longitudes.
 */
data class GeoBounds(
    val south: Double,
    val west: Double,
    val north: Double,
    val east: Double
) {
    init {
        require(south <= north) { "south ($south) doit être <= north ($north)" }
        require(west <= east) { "west ($west) doit être <= east ($east)" }
    }

    val center: GeoPoint get() = GeoPoint((south + north) / 2, (west + east) / 2)

    operator fun contains(point: GeoPoint): Boolean =
        point.latitude in south..north && point.longitude in west..east

    /** Vrai si [other] est entièrement compris dans cette zone. */
    fun contains(other: GeoBounds): Boolean =
        other.south >= south && other.north <= north && other.west >= west && other.east <= east

    /** Zone agrandie de [km] kilomètres de chaque côté (utilisée pour précharger autour de l'écran). */
    fun expandedBy(km: Double): GeoBounds {
        val latDelta = km / KM_PER_DEGREE_LATITUDE
        // Un degré de longitude rétrécit vers les pôles : on corrige avec le cosinus de la latitude
        val lonDelta = km / (KM_PER_DEGREE_LATITUDE * kotlin.math.cos(Math.toRadians(center.latitude)))
        return GeoBounds(
            south = (south - latDelta).coerceAtLeast(-90.0),
            west = (west - lonDelta).coerceAtLeast(-180.0),
            north = (north + latDelta).coerceAtMost(90.0),
            east = (east + lonDelta).coerceAtMost(180.0)
        )
    }

    companion object {
        const val KM_PER_DEGREE_LATITUDE = 111.32

        /** Carré de côté 2 × [radiusKm] centré sur [center]. */
        fun around(center: GeoPoint, radiusKm: Double): GeoBounds =
            GeoBounds(center.latitude, center.longitude, center.latitude, center.longitude)
                .expandedBy(radiusKm)
    }
}
