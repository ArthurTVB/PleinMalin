package fr.unilasalle.pleinmalin.data.profile.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import fr.unilasalle.pleinmalin.data.profile.local.ProfileKeys
import fr.unilasalle.pleinmalin.data.profile.mapper.toUserProfile
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DataStoreProfileRepository(
    private val dataStore: DataStore<Preferences>
) : ProfileRepository {

    override fun observeProfile(): Flow<UserProfile> = dataStore.data
        .catch { e ->
            // Fichier illisible : valeurs par défaut plutôt qu'un crash
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { it.toUserProfile() }

    override suspend fun setFirstName(firstName: String) {
        dataStore.edit { it[ProfileKeys.FIRST_NAME] = firstName.trim() }
    }

    override suspend fun setFavoriteBrand(brand: String?) {
        dataStore.edit { prefs ->
            if (brand.isNullOrBlank()) prefs.remove(ProfileKeys.FAVORITE_BRAND)
            else prefs[ProfileKeys.FAVORITE_BRAND] = brand
        }
    }

    override suspend fun setSearchRadiusKm(radiusKm: Int) {
        require(radiusKm > 0) { "Le rayon doit être positif" }
        dataStore.edit { it[ProfileKeys.SEARCH_RADIUS_KM] = radiusKm }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[ProfileKeys.ONBOARDING_COMPLETED] = completed }
    }
}
