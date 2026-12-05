package fr.unilasalle.pleinmalin.data.database

import android.content.Context
import androidx.room.Room

/** Construit la base Room (à n'appeler qu'une fois, depuis AppContainer). */
fun createDatabase(context: Context): PleinMalinDatabase =
    Room.databaseBuilder(context, PleinMalinDatabase::class.java, "pleinmalin.db")
        .addMigrations(Migration1To2)
        .build()
