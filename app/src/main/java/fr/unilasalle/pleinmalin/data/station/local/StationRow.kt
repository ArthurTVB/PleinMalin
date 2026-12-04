package fr.unilasalle.pleinmalin.data.station.local

import androidx.room.Embedded

/** Résultat d'une jointure : station en cache + enseigne + état favori. */
data class StationRow(
    @Embedded val station: StationEntity,
    val brandName: String?,
    val brandWikidataId: String?,
    val isFavorite: Boolean
)
