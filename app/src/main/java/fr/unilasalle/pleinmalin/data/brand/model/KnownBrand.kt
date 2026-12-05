package fr.unilasalle.pleinmalin.data.brand.model

import java.text.Normalizer

/**
 * Principales enseignes françaises.
 * OpenStreetMap utilise des noms variés ("Total Access", "Esso Express", "Super U"...) :
 * [fromName] les rattache à une enseigne connue pour les filtres et l'enseigne favorite.
 * @param keywords mots-clés en minuscules sans accents ; un mot seul doit commencer un mot du nom
 * @param wikidataId identifiant Wikidata vérifié de la marque (pour son logo). OpenStreetMap contient
 *   parfois un identifiant erroné : pour ces enseignes, celui-ci est prioritaire.
 */
enum class KnownBrand(val displayName: String, private val keywords: List<String>, val wikidataId: String? = null) {
    TOTALENERGIES("TotalEnergies", listOf("total"), "Q154037"),
    LECLERC("E.Leclerc", listOf("leclerc"), "Q1273376"),
    INTERMARCHE("Intermarché", listOf("intermarche"), "Q3153200"),
    CARREFOUR("Carrefour", listOf("carrefour"), "Q217599"),
    AUCHAN("Auchan", listOf("auchan"), "Q758603"),
    SYSTEME_U("Système U", listOf("systeme u", "super u", "hyper u", "u express", "station u", "magasins u"), "Q2529029"),
    ESSO("Esso", listOf("esso"), "Q867662"),
    BP("BP", listOf("bp"), "Q152057"),
    SHELL("Shell", listOf("shell"), "Q110716465"),
    AVIA("Avia", listOf("avia"), "Q300147"),
    ENI("Eni", listOf("eni", "agip"), "Q565594"),
    CASINO("Casino", listOf("casino", "geant"), "Q89029184"),
    DYNEFF("Dyneff", listOf("dyneff"), "Q16630266"),
    NETTO("Netto", listOf("netto"), "Q2720988"),
    ELAN("Elan", listOf("elan"), "Q57980752");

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
