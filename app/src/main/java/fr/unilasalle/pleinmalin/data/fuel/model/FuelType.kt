package fr.unilasalle.pleinmalin.data.fuel.model

/**
 * Carburants publiés par l'API officielle des prix.
 * - apiName : nom exact utilisé dans le JSON de l'API
 * - euLabel : code de l'étiquette européenne affichée sur les pompes (EN 16942)
 * - family  : forme de l'étiquette (rond = essence, carré = gazole, losange = gaz)
 */
enum class FuelType(val apiName: String, val euLabel: String, val family: FuelFamily) {
    GAZOLE("Gazole", "B7", FuelFamily.DIESEL),
    SP95("SP95", "E5", FuelFamily.PETROL),
    SP98("SP98", "E5 98", FuelFamily.PETROL),
    E10("E10", "E10", FuelFamily.PETROL),
    E85("E85", "E85", FuelFamily.PETROL),
    GPLC("GPLc", "LPG", FuelFamily.GAS);

    companion object {
        /** Nom renvoyé par l'API → carburant connu, ou null si l'API en ajoute un nouveau. */
        fun fromApiName(name: String): FuelType? = entries.firstOrNull { it.apiName.equals(name, ignoreCase = true) }
    }
}

/** Famille de carburant : détermine la forme de l'étiquette européenne. */
enum class FuelFamily { PETROL, DIESEL, GAS }
