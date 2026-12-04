package fr.unilasalle.pleinmalin.data.brand.model

import java.text.Normalizer

/**
 * Principales enseignes françaises.
 * OpenStreetMap utilise des noms variés ("Total Access", "Esso Express", "Super U"...) :
 * [fromName] les rattache à une enseigne connue pour les filtres et l'enseigne favorite.
 * @param keywords mots-clés en minuscules sans accents ; un mot seul doit commencer un mot du nom
 */
enum class KnownBrand(val displayName: String, private val keywords: List<String>) {
    TOTALENERGIES("TotalEnergies", listOf("total")),
    LECLERC("E.Leclerc", listOf("leclerc")),
    INTERMARCHE("Intermarché", listOf("intermarche")),
    CARREFOUR("Carrefour", listOf("carrefour")),
    AUCHAN("Auchan", listOf("auchan")),
    SYSTEME_U("Système U", listOf("systeme u", "super u", "hyper u", "u express", "station u", "magasins u")),
    ESSO("Esso", listOf("esso")),
    BP("BP", listOf("bp")),
    SHELL("Shell", listOf("shell")),
    AVIA("Avia", listOf("avia")),
    ENI("Eni", listOf("eni", "agip")),
    CASINO("Casino", listOf("casino", "geant")),
    DYNEFF("Dyneff", listOf("dyneff")),
    NETTO("Netto", listOf("netto")),
    ELAN("Elan", listOf("elan"));

    private fun matches(normalizedName: String, words: List<String>): Boolean = keywords.any { keyword ->
        if (' ' in keyword) {
            normalizedName.contains(keyword)
        } else if (keyword.length <= 3) {
            keyword in words                        // "bp", "eni" : mot exact (évite "Benito" → Eni)
        } else {
            words.any { it.startsWith(keyword) }    // "total" reconnaît "TotalEnergies"
        }
    }

    companion object {
        /** Nom d'enseigne OSM → enseigne connue, ou null (indépendante, inconnue...). */
        fun fromName(name: String?): KnownBrand? {
            if (name.isNullOrBlank()) return null
            val normalized = normalize(name)
            val words = normalized.split(' ').filter { it.isNotEmpty() }
            return entries.firstOrNull { it.matches(normalized, words) }
        }

        /** Minuscules, sans accents, ponctuation remplacée par des espaces. */
        private fun normalize(text: String): String =
            Normalizer.normalize(text, Normalizer.Form.NFD)
                .replace(Regex("\\p{M}+"), "")
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), " ")
                .trim()

        /** Valeur enregistrée dans le profil → enseigne (null si absente ou inconnue). */
        fun fromStoredName(value: String?): KnownBrand? = entries.firstOrNull { it.name == value }
    }
}
