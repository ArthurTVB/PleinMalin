package fr.unilasalle.pleinmalin.data.network

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

/** Identifiant envoyé aux serveurs (Overpass et OSRM demandent un User-Agent explicite). */
private const val USER_AGENT = "PleinMalin-Android/1.0"

/**
 * Client HTTP partagé par tous les appels (un seul pool de connexions pour l'app).
 * Délais d'attente raisonnables ; Overpass a en plus un délai total plus court (withCallTimeout).
 */
fun createHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .addInterceptor { chain ->
        chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
    }
    .build()

/**
 * Variante pour Overpass : un serveur saturé laisse souvent la requête attendre sans répondre.
 * Un délai total court permet de passer vite au serveur de secours suivant.
 */
fun OkHttpClient.withCallTimeout(seconds: Long): OkHttpClient =
    newBuilder().callTimeout(seconds, TimeUnit.SECONDS).build()
