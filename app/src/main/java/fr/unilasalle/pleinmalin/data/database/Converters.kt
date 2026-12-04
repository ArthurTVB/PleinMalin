package fr.unilasalle.pleinmalin.data.database

import androidx.room.TypeConverter
import fr.unilasalle.pleinmalin.data.fuel.model.FuelType
import fr.unilasalle.pleinmalin.data.network.networkJson
import fr.unilasalle.pleinmalin.data.station.local.CachedPrice

/**
 * SQLite ne connaît que des types simples : les listes sont stockées en texte.
 * - carburants : noms séparés par des virgules ("GAZOLE,E10"), lisibles dans l'inspecteur de base
 * - prix et services : JSON
 * Une valeur inconnue (ex. carburant supprimé de l'enum) est ignorée au lieu de faire planter.
 */
class Converters {
    @TypeConverter
    fun fromFuelTypes(fuels: List<FuelType>): String = fuels.joinToString(",") { it.name }

    @TypeConverter
    fun toFuelTypes(value: String): List<FuelType> =
        value.split(',').mapNotNull { name -> FuelType.entries.firstOrNull { it.name == name } }

    @TypeConverter
    fun fromPrices(prices: List<CachedPrice>): String = networkJson.encodeToString(prices)

    @TypeConverter
    fun toPrices(value: String): List<CachedPrice> =
        runCatching { networkJson.decodeFromString<List<CachedPrice>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromStrings(values: List<String>): String = networkJson.encodeToString(values)

    @TypeConverter
    fun toStrings(value: String): List<String> =
        runCatching { networkJson.decodeFromString<List<String>>(value) }.getOrDefault(emptyList())
}
