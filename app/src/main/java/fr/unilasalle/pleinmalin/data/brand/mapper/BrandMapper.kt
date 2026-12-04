package fr.unilasalle.pleinmalin.data.brand.mapper

import fr.unilasalle.pleinmalin.data.brand.local.BrandEntity
import fr.unilasalle.pleinmalin.data.brand.model.Brand
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassElementDto

/**
 * Élément OSM → une ligne par id officiel.
 * Le tag peut contenir plusieurs ids séparés par ";" (station déclarée deux fois côté État).
 * Sans tag "brand", on ne garde rien : le nom OSM ("Station du centre") n'est pas une enseigne.
 */
fun OverpassElementDto.toBrandEntities(fetchedAt: Long): List<BrandEntity> {
    val brandName = tags["brand"]?.trim()?.takeIf { it.isNotEmpty() } ?: return emptyList()
    val wikidataId = tags["brand:wikidata"]?.trim()?.takeIf { it.isNotEmpty() }
    return tags["ref:FR:prix-carburants"].orEmpty()
        .split(';')
        .mapNotNull { it.trim().toLongOrNull() }
        .map { stationId -> BrandEntity(stationId, brandName, wikidataId, fetchedAt) }
}

/** Colonnes de la jointure → modèle (null si l'enseigne est inconnue). */
fun brandOf(name: String?, wikidataId: String?): Brand? = name?.let { Brand(it, wikidataId) }
