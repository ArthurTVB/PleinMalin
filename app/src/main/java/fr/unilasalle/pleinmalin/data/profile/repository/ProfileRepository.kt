package fr.unilasalle.pleinmalin.data.profile.repository

import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfile(): Flow<UserProfile>
    suspend fun setFirstName(firstName: String)
    /** null = pas d'enseigne favorite */
    suspend fun setFavoriteBrand(brand: String?)
    suspend fun setSearchRadiusKm(radiusKm: Int)
    suspend fun setOnboardingCompleted(completed: Boolean)
}
