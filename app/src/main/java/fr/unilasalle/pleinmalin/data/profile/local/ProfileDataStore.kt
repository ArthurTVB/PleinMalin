package fr.unilasalle.pleinmalin.data.profile.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

/** Un seul DataStore pour le fichier "profile" (créé au premier accès). */
val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

/** Clés typées : une clé texte ne peut contenir que du texte. */
object ProfileKeys {
    val FIRST_NAME: Preferences.Key<String> = stringPreferencesKey("first_name")
    val FAVORITE_BRAND: Preferences.Key<String> = stringPreferencesKey("favorite_brand")
    val SEARCH_RADIUS_KM: Preferences.Key<Int> = intPreferencesKey("search_radius_km")
    val ONBOARDING_COMPLETED: Preferences.Key<Boolean> = booleanPreferencesKey("onboarding_completed")
}
