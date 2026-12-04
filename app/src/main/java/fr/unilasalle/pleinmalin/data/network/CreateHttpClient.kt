package fr.unilasalle.pleinmalin.data.network

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

/** Identifiant envoyé aux serveurs (Overpass et OSRM demandent un User-Agent explicite). */
private const val USER_AGENT = "PleinMalin-Android/1.0"

/**
 * Client HTTP partagé par tous les appels (un seul pool de connexions pour l'app).
 * Délais larges : Overpass peut mettre plusieurs secondes à répondre.
 */
fun createHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(40, TimeUnit.SECONDS)
    .addInterceptor { chain ->
        chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
    }
    .build()
