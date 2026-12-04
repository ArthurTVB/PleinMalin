package fr.unilasalle.pleinmalin.data.network

import kotlinx.serialization.json.Json

/**
 * Configuration JSON commune.
 * - ignoreUnknownKeys : un nouveau champ côté serveur ne fera pas planter l'app
 * - coerceInputValues : une valeur null inattendue prend la valeur par défaut du DTO
 */
val networkJson: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    explicitNulls = false
}
