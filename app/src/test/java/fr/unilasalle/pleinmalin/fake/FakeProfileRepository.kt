package fr.unilasalle.pleinmalin.fake

import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import fr.unilasalle.pleinmalin.data.profile.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeProfileRepository(
    initial: UserProfile = UserProfile("", null, UserProfile.DEFAULT_RADIUS_KM, onboardingCompleted = false)
) : ProfileRepository {

    val profile = MutableStateFlow(initial)

    override fun observeProfile(): Flow<UserProfile> = profile
    override suspend fun setFirstName(firstName: String) = profile.update { it.copy(firstName = firstName.trim()) }
    override suspend fun setFavoriteBrand(brand: String?) = profile.update { it.copy(favoriteBrand = brand) }
    override suspend fun setSearchRadiusKm(radiusKm: Int) = profile.update { it.copy(searchRadiusKm = radiusKm) }
    override suspend fun setOnboardingCompleted(completed: Boolean) = profile.update { it.copy(onboardingCompleted = completed) }
}
