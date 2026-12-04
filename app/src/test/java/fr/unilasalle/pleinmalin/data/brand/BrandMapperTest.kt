package fr.unilasalle.pleinmalin.data.brand

import fr.unilasalle.pleinmalin.data.brand.mapper.toBrandEntities
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassElementDto
import fr.unilasalle.pleinmalin.data.brand.remote.OverpassResponseDto
import fr.unilasalle.pleinmalin.data.network.networkJson
import fr.unilasalle.pleinmalin.readResource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandMapperTest {

    @Test
    fun readsRealOverpassResponse() {
        val response = networkJson.decodeFromString<OverpassResponseDto>(readResource("overpass_amiens.json"))
        val brands = response.elements.flatMap { it.toBrandEntities(fetchedAt = 0L) }.associateBy { it.stationId }
        assertEquals("Esso", brands.getValue(80000008L).name)
        assertEquals("Total Access", brands.getValue(80000013L).name)
    }

    @Test
    fun severalOfficialIdsGiveSeveralRows() {
        val element = OverpassElementDto(
            id = 1,
            tags = mapOf("brand" to "E.Leclerc", "brand:wikidata" to "Q1273376", "ref:FR:prix-carburants" to "123; 456")
        )
        val rows = element.toBrandEntities(fetchedAt = 42L)
        assertEquals(listOf(123L, 456L), rows.map { it.stationId })
        assertTrue(rows.all { it.name == "E.Leclerc" && it.wikidataId == "Q1273376" && it.fetchedAt == 42L })
    }

    @Test
    fun elementWithoutBrandIsIgnored() {
        val element = OverpassElementDto(id = 1, tags = mapOf("name" to "Station du centre", "ref:FR:prix-carburants" to "1"))
        assertTrue(element.toBrandEntities(fetchedAt = 0L).isEmpty())
    }
}
