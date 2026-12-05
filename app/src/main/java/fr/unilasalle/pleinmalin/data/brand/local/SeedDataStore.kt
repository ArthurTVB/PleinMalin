package fr.unilasalle.pleinmalin.data.brand.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/** Petit DataStore technique : mémorise la version des données embarquées déjà importée. */
val Context.seedDataStore: DataStore<Preferences> by preferencesDataStore(name = "seed")
