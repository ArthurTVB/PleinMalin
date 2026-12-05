package fr.unilasalle.pleinmalin.data.brand.mapper

import fr.unilasalle.pleinmalin.data.brand.local.BrandLogoEntity
import fr.unilasalle.pleinmalin.data.brand.remote.SparqlValueDto
import java.net.URLDecoder
import java.net.URLEncoder

private const val ENTITY_PREFIX = "http://www.wikidata.org/entity/"
private const val FILE_PATH_MARKER = "Special:FilePath/"

/** Taille de la vignette demandée à Wikimedia (px) : nette sur les écrans haute densité. */
private const val LOGO_WIDTH_PX = 128

/**
 * Ligne de résultat SPARQL → logo.
 * ex. item = http://www.wikidata.org/entity/Q154037,
 *     logo = http://commons.wikimedia.org/wiki/Special:FilePath/TotalEnergies%20wordmark.svg
 */
fun Map<String, SparqlValueDto>.toLogoEntity(fetchedAt: Long): BrandLogoEntity? {
    val id = this["item"]?.value?.removePrefix(ENTITY_PREFIX)?.takeIf { it.startsWith("Q") } ?: return null
    val logo = this["logo"]?.value ?: return null
    val encodedName = logo.substringAfter(FILE_PATH_MARKER, missingDelimiterValue = "").takeIf { it.isNotEmpty() } ?: return null
    return BrandLogoEntity(id, URLDecoder.decode(encodedName, "UTF-8"), fetchedAt)
}

/**
 * Nom de fichier Commons → adresse d'une vignette PNG (Wikimedia convertit aussi les SVG en PNG).
 * Les espaces deviennent "_" comme dans les adresses Wikimedia ; le reste est encodé.
 */
fun logoUrl(fileName: String): String {
    val encoded = URLEncoder.encode(fileName.replace(' ', '_'), "UTF-8").replace("+", "%20")
    return "https://commons.wikimedia.org/wiki/Special:FilePath/$encoded?width=$LOGO_WIDTH_PX"
}
