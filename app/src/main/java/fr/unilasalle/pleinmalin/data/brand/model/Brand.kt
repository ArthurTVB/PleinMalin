package fr.unilasalle.pleinmalin.data.brand.model

/**
 * Enseigne d'une station (TotalEnergies, Leclerc, Esso...).
 * @param wikidataId identifiant Wikidata (ex. Q154037), utile pour retrouver le logo
 */
data class Brand(val name: String, val wikidataId: String?)
