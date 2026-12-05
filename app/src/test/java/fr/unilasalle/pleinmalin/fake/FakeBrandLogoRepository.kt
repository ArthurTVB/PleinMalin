package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.brand.repository.BrandLogoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeBrandLogoRepository : BrandLogoRepository {
    val logos = MutableStateFlow<Map<String, String>>(emptyMap())
    val requested = mutableListOf<Collection<String>>()
    override fun observeLogoUrls(): Flow<Map<String, String>> = logos
    override suspend fun fetchMissingLogos(wikidataIds: Collection<String>) {
        requested += wikidataIds
    }
}
