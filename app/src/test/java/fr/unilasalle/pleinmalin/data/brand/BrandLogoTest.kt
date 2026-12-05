package fr.unilasalle.pleinmalin.data.brand

import fr.unilasalle.pleinmalin.data.brand.local.BrandLogoDao
import fr.unilasalle.pleinmalin.data.brand.local.BrandLogoEntity
import fr.unilasalle.pleinmalin.data.brand.mapper.logoUrl
import fr.unilasalle.pleinmalin.data.brand.mapper.toLogoEntity
import fr.unilasalle.pleinmalin.data.brand.remote.SparqlResponseDto
import fr.unilasalle.pleinmalin.data.brand.remote.SparqlValueDto
import fr.unilasalle.pleinmalin.data.brand.remote.WikidataApi
import fr.unilasalle.pleinmalin.data.brand.repository.WikidataBrandLogoRepository
import fr.unilasalle.pleinmalin.data.network.networkJson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandLogoTest {

    /** Extrait d'une vraie réponse SPARQL de Wikidata. */
    private val sparqlJson = """
        {"head":{"vars":["item","logo"]},"results":{"bindings":[
          {"item":{"type":"uri","value":"http://www.wikidata.org/entity/Q154037"},
           "logo":{"type":"uri","value":"http://commons.wikimedia.org/wiki/Special:FilePath/TotalEnergies%20wordmark%20%282021-present%29.svg"}},
          {"item":{"type":"uri","value":"http://www.wikidata.org/entity/Q1273376"},
           "logo":{"type":"uri","value":"http://commons.wikimedia.org/wiki/Special:FilePath/E.Leclerc%20logo.svg"}}
        ]}}
    """.trimIndent()

    @Test
    fun readsWikidataAnswer() {
        val logos = networkJson.decodeFromString<SparqlResponseDto>(sparqlJson).results.bindings.mapNotNull { it.toLogoEntity(0) }
        assertEquals(listOf("Q154037", "Q1273376"), logos.map { it.wikidataId })
        assertEquals("TotalEnergies wordmark (2021-present).svg", logos.first().fileName)
    }

    @Test
    fun buildsACommonsThumbnailUrl() {
        assertEquals(
            "https://commons.wikimedia.org/wiki/Special:FilePath/E.Leclerc_logo.svg?width=128",
            logoUrl("E.Leclerc logo.svg")
        )
        assertEquals(
            "https://commons.wikimedia.org/wiki/Special:FilePath/TotalEnergies_wordmark_%282021-present%29.svg?width=128",
            logoUrl("TotalEnergies wordmark (2021-present).svg")
        )
    }

    @Test
    fun incompleteRowsAreIgnored() {
        assertNull(mapOf("item" to SparqlValueDto("http://www.wikidata.org/entity/Q1")).toLogoEntity(0))
        assertNull(mapOf("item" to SparqlValueDto("pas un id"), "logo" to SparqlValueDto("x")).toLogoEntity(0))
    }

    private class FakeLogoDao : BrandLogoDao {
        val rows = MutableStateFlow<Map<String, BrandLogoEntity>>(emptyMap())
        override fun observeLogos(): Flow<List<BrandLogoEntity>> = rows.map { it.values.filter { logo -> logo.fileName != null } }
        override suspend fun getKnownIds(ids: List<String>) = ids.filter { it in rows.value }
        override suspend fun upsertAll(logos: List<BrandLogoEntity>) { rows.value = rows.value + logos.associateBy { it.wikidataId } }
        override suspend fun insertIgnoringExisting(logos: List<BrandLogoEntity>) {
            rows.value = logos.associateBy { it.wikidataId } + rows.value
        }
    }

    @Test
    fun onlyUnknownBrandsAreAskedAndBrandsWithoutLogoAreRemembered() = runTest {
        val queries = mutableListOf<String>()
        val api = object : WikidataApi {
            override suspend fun query(sparql: String, format: String): SparqlResponseDto {
                queries += sparql
                return networkJson.decodeFromString(sparqlJson)
            }
        }
        val dao = FakeLogoDao()
        val repository = WikidataBrandLogoRepository(api, dao, clock = { 1L })
        repository.fetchMissingLogos(listOf("Q154037", "Q1273376", "Q999", "pas-un-id"))
        repository.fetchMissingLogos(listOf("Q154037", "Q999"))   // déjà connus : pas de nouvelle requête

        assertEquals(1, queries.size)
        assertTrue(queries.single().contains("wd:Q999"))
        assertNull(dao.rows.value.getValue("Q999").fileName)      // marque sans logo mémorisée
        val urls = repository.observeLogoUrls().first()
        assertEquals(setOf("Q154037", "Q1273376"), urls.keys)
    }
}
