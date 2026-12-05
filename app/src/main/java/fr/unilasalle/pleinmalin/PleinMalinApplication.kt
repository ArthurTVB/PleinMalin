package fr.unilasalle.pleinmalin

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import fr.unilasalle.pleinmalin.di.AppContainer

/**
 * Classe Application : créée une seule fois, avant toute Activity.
 * Elle porte le conteneur de dépendances partagé par tous les écrans.
 * (déclarée dans le Manifest avec android:name=".PleinMalinApplication")
 *
 * Elle fournit aussi le chargeur d'images de Coil (logos des enseignes) : il réutilise le client
 * HTTP de l'app, dont le User-Agent est exigé par Wikimedia.
 */
class PleinMalinApplication : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.importEmbeddedBrands()
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { container.httpClient })) }
            .crossfade(true)
            .build()
}
