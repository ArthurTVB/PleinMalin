package fr.unilasalle.pleinmalin.data.brand.repository

import kotlinx.coroutines.flow.Flow

/** Contrat d'accès aux logos des marques. */
interface BrandLogoRepository {
    /** Adresse de l'image du logo de chaque marque connue : identifiant Wikidata → URL. */
    fun observeLogoUrls(): Flow<Map<String, String>>

    /** Cherche les logos encore inconnus de ces marques et les enregistre. */
    suspend fun fetchMissingLogos(wikidataIds: Collection<String>)
}
