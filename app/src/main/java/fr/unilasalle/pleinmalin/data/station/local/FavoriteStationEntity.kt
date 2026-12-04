package fr.unilasalle.pleinmalin.data.station.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stations mises en favoris (table séparée du cache : un favori n'est jamais effacé
 * par le nettoyage du cache, et rafraîchir une station ne perd pas son état favori).
 */
@Entity(tableName = "favorite_stations")
data class FavoriteStationEntity(
    @PrimaryKey val stationId: Long,
    val addedAt: Long
)
