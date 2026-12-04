package fr.unilasalle.pleinmalin.data.station.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import kotlinx.serialization.Serializable

/**
 * Cache hors-ligne d'une station (table "stations").
 * L'id est celui de l'API officielle : une nouvelle récupération remplace l'ancienne ligne.
 * Index sur la position : les requêtes "stations dans cette zone" restent rapides.
 */
@Entity(tableName = "stations", indices = [Index("latitude", "longitude")])
data class StationEntity(
    @PrimaryKey val id: Long,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val city: String,
    val postalCode: String,
    val isHighway: Boolean,
    val prices: List<CachedPrice>,
    val shortages: List<FuelType>,
    val services: List<String>,
    /** Texte JSON brut de l'API, relu par parseOpeningHours */
    val openingHoursRaw: String?,
    val automate24h: Boolean,
    /** Date du téléchargement, en millisecondes depuis 1970 */
    val fetchedAt: Long
)

/** Prix stocké en JSON dans la colonne "prices" (voir Converters). */
@Serializable
data class CachedPrice(val fuel: FuelType, val price: Double, val updatedAt: Long)
