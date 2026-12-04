package fr.unilasalle.pleinmalin.data.profile.mapper

import androidx.datastore.preferences.core.Preferences
import fr.unilasalle.pleinmalin.data.profile.local.ProfileKeys
import fr.unilasalle.pleinmalin.data.profile.model.UserProfile

/** Préférences brutes → modèle, avec des valeurs par défaut tant que rien n'est enregistré. */
fun Preferences.toUserProfile(): UserProfile = UserProfile(
    firstName = this[ProfileKeys.FIRST_NAME].orEmpty(),
    favoriteBrand = this[ProfileKeys.FAVORITE_BRAND]?.takeIf { it.isNotBlank() },
    searchRadiusKm = this[ProfileKeys.SEARCH_RADIUS_KM] ?: UserProfile.DEFAULT_RADIUS_KM,
    onboardingCompleted = this[ProfileKeys.ONBOARDING_COMPLETED] ?: false
)
