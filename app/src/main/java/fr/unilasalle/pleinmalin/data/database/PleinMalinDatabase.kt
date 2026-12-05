package fr.unilasalle.pleinmalin.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import fr.unilasalle.pleinmalin.data.brand.local.BrandDao
import fr.unilasalle.pleinmalin.data.brand.local.BrandEntity
import fr.unilasalle.pleinmalin.data.brand.local.BrandLogoDao
import fr.unilasalle.pleinmalin.data.brand.local.BrandLogoEntity
import fr.unilasalle.pleinmalin.data.station.local.FavoriteStationEntity
import fr.unilasalle.pleinmalin.data.station.local.StationDao
import fr.unilasalle.pleinmalin.data.station.local.StationEntity
import fr.unilasalle.pleinmalin.data.vehicle.local.VehicleDao
import fr.unilasalle.pleinmalin.data.vehicle.local.VehicleEntity

/**
 * @Database = point d'accès à la base : liste des tables + accès aux DAO.
 * - vehicles : véhicules de l'utilisateur
 * - favorite_stations : stations favorites
 * - stations / brands : cache hors-ligne des stations et de leurs enseignes
 * - brand_logos : logos des marques (version 2, voir Migration1To2)
 */
@Database(
    entities = [
        VehicleEntity::class, FavoriteStationEntity::class, StationEntity::class, BrandEntity::class, BrandLogoEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PleinMalinDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun stationDao(): StationDao
    abstract fun brandDao(): BrandDao
    abstract fun brandLogoDao(): BrandLogoDao
}
