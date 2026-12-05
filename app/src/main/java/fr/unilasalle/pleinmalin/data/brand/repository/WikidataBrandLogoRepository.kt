package fr.unilasalle.pleinmalin.data.brand.repository

import fr.unilasalle.pleinmalin.data.brand.local.BrandLogoDao
import fr.unilasalle.pleinmalin.data.brand.local.BrandLogoEntity
import fr.unilasalle.pleinmalin.data.brand.mapper.logoUrl
import fr.unilasalle.pleinmalin.data.brand.mapper.toLogoEntity
import fr.unilasalle.pleinmalin.data.brand.remote.WikidataApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Logos via Wikidata, mis en cache dans Room.
 * La plupart sont déjà fournis par les données embarquées : le réseau ne sert que pour une marque nouvelle.
 */
class WikidataBrandLogoRepository(
    private val api: WikidataApi,
    private val dao: BrandLogoDao,
    private val clock: () -> Long = System::currentTimeMillis
) : BrandLogoRepository {

    override fun observeLogoUrls(): Flow<Map<String, String>> =
        dao.observeLogos().map { logos ->
            logos.mapNotNull { logo -> logo.fileName?.let { logo.wikidataId to logoUrl(it) } }.toMap()
        }

    override suspend fun fetchMissingLogos(wikidataIds: Collection<String>) {
        val valid = wikidataIds.filter { WIKIDATA_ID.matches(it) }.distinct()
        if (valid.isEmpty()) return
        val known = dao.getKnownIds(valid).toSet()
        val missing = valid.filterNot { it in known }
        if (missing.isEmpty()) return

        val now = clock()
        missing.chunked(MAX_IDS_PER_QUERY).forEach { batch ->
            val found = api.query(WikidataApi.logosQuery(batch)).results.bindings
                .mapNotNull { it.toLogoEntity(now) }
                .distinctBy { it.wikidataId }   // une marque peut avoir plusieurs logos : on garde le premier
            val foundIds = found.map { it.wikidataId }.toSet()
            // Marques sans logo : mémorisées pour ne pas redemander
            val withoutLogo = batch.filterNot { it in foundIds }.map { BrandLogoEntity(it, null, now) }
            dao.upsertAll(found + withoutLogo)
        }
    }

    private companion object {
        val WIKIDATA_ID = Regex("Q[0-9]+")
        const val MAX_IDS_PER_QUERY = 50
    }
}
