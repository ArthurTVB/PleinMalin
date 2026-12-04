package fr.unilasalle.pleinmalin.data.brand.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Enseigne d'une station, issue d'OpenStreetMap (table "brands").
 * name = null signifie "cherchée mais introuvable" : on ne réinterroge pas Overpass à chaque fois.
 */
@Entity(tableName = "brands")
data class BrandEntity(
    @PrimaryKey val stationId: Long,
    val name: String?,
    val wikidataId: String?,
    val fetchedAt: Long
)
