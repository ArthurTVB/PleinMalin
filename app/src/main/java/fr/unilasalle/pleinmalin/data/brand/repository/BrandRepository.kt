package fr.unilasalle.pleinmalin.data.brand.repository

import fr.unilasalle.pleinmalin.data.common.model.GeoBounds

/** Contrat d'accès aux enseignes des stations. */
interface BrandRepository {
    /** Cherche les enseignes encore inconnues de ces stations et les enregistre dans Room. */
    suspend fun fetchMissingBrands(bounds: GeoBounds, stationIds: List<Long>)

    /** Enseignes déjà rencontrées (filtres, enseigne favorite). */
    suspend fun getKnownBrandNames(): List<String>
}
