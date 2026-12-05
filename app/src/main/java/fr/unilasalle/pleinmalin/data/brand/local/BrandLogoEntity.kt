package fr.unilasalle.pleinmalin.data.brand.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Logo d'une marque (table "brand_logos"), identifiée par son identifiant Wikidata (ex. Q154037).
 * fileName = nom du fichier sur Wikimedia Commons ; null = la marque n'a pas de logo connu.
 */
@Entity(tableName = "brand_logos")
data class BrandLogoEntity(
    @PrimaryKey val wikidataId: String,
    val fileName: String?,
    val fetchedAt: Long
)
