package fr.unilasalle.pleinmalin.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Version 1 → 2 : ajout de la table des logos de marques.
 * Les véhicules, favoris et le cache existants sont conservés.
 */
object Migration1To2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `brand_logos` (" +
                "`wikidataId` TEXT NOT NULL, `fileName` TEXT, `fetchedAt` INTEGER NOT NULL, PRIMARY KEY(`wikidataId`))"
        )
    }
}
