package fr.unilasalle.pleinmalin.data.brand.local

import android.content.res.AssetManager
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.room.withTransaction
import fr.unilasalle.pleinmalin.data.database.PleinMalinDatabase
import kotlinx.coroutines.flow.first

/**
 * Importe au premier lancement les enseignes et logos embarqués dans l'application (dossier assets).
 *
 * Pourquoi : l'API officielle ne donne pas l'enseigne, et le service Overpass (OpenStreetMap) qui la
 * fournit est souvent saturé. Un extrait OpenStreetMap de toutes les stations de France est donc livré
 * avec l'app : les logos s'affichent immédiatement, même hors-ligne. Overpass reste utilisé pour
 * compléter et rafraîchir (données de plus de 30 jours, stations nouvelles).
 *
 * Fichiers (séparateur ";", lignes commençant par # ignorées) :
 * - brands_fr.csv : idStation;enseigne;idWikidata
 * - brand_logos.csv : idWikidata;fichierCommons
 */
class BrandSeedLoader(
    private val assets: AssetManager,
    private val database: PleinMalinDatabase,
    private val seedStore: DataStore<Preferences>,
    private val clock: () -> Long = System::currentTimeMillis
) {

    /** Import (une seule fois par version des données embarquées). */
    suspend fun importIfNeeded() {
        val imported = seedStore.data.first()[SEED_VERSION_KEY] ?: 0
        if (imported >= SEED_VERSION) return
        try {
            val now = clock()
            val brands = readCsv(BRANDS_FILE) { parts ->
                val stationId = parts.getOrNull(0)?.toLongOrNull() ?: return@readCsv null
                val name = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return@readCsv null
                BrandEntity(stationId, name, parts.getOrNull(2)?.takeIf { it.isNotBlank() }, fetchedAt = now)
            }
            val logos = readCsv(LOGOS_FILE) { parts ->
                val id = parts.getOrNull(0)?.takeIf { it.startsWith("Q") } ?: return@readCsv null
                BrandLogoEntity(id, parts.getOrNull(1)?.takeIf { it.isNotBlank() }, fetchedAt = now)
            }
            // Une seule transaction : import complet ou rien (et beaucoup plus rapide)
            database.withTransaction {
                database.brandDao().insertIgnoringExisting(brands)
                database.brandLogoDao().insertIgnoringExisting(logos)
            }
            seedStore.edit { it[SEED_VERSION_KEY] = SEED_VERSION }
            Log.i(TAG, "Données embarquées importées : ${brands.size} enseignes, ${logos.size} logos")
        } catch (e: Exception) {
            // Sans données embarquées, l'app fonctionne quand même (Overpass prendra le relais)
            Log.e(TAG, "Import des enseignes embarquées impossible", e)
        }
    }

    private fun <T> readCsv(fileName: String, parse: (List<String>) -> T?): List<T> =
        assets.open(fileName).bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }
                .mapNotNull { parse(it.split(';')) }
                .toList()
        }

    private companion object {
        const val TAG = "BrandSeedLoader"
        const val BRANDS_FILE = "brands_fr.csv"
        const val LOGOS_FILE = "brand_logos.csv"
        /** À incrémenter quand les fichiers embarqués sont régénérés. */
        const val SEED_VERSION = 1
        val SEED_VERSION_KEY = intPreferencesKey("brand_seed_version")
    }
}
