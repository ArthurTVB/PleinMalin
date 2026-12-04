package fr.unilasalle.pleinmalin.data.profile.model

/** Profil local de l'utilisateur (pas de compte : tout reste sur le téléphone). */
data class UserProfile(
    val firstName: String,
    val favoriteBrand: String?,
    val searchRadiusKm: Int,
    val onboardingCompleted: Boolean
) {
    companion object {
        const val DEFAULT_RADIUS_KM = 10
        val RADIUS_CHOICES_KM = listOf(2, 5, 10, 20, 30, 50)
    }
}
