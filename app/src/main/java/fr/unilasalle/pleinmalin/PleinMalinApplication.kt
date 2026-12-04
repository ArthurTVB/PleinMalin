package fr.unilasalle.pleinmalin

import android.app.Application
import fr.unilasalle.pleinmalin.di.AppContainer

/**
 * Classe Application : créée une seule fois, avant toute Activity.
 * Elle porte le conteneur de dépendances partagé par tous les écrans.
 * (déclarée dans le Manifest avec android:name=".PleinMalinApplication")
 */
class PleinMalinApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
