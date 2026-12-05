plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "fr.unilasalle.pleinmalin"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "fr.unilasalle.pleinmalin"
        minSdk = 28   // Android 9 : version minimum imposée par le sujet
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        // Tests JUnit sur le PC : android.util.Log n'existe pas, ses appels ne font rien
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    // Compose + Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    // Classes de taille de fenêtre : barre en bas sur téléphone, rail latéral sur tablette
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)

    // ViewModel, collecte des Flow selon le cycle de vie, navigation entre écrans
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    // Room : véhicules, stations favorites, cache hors-ligne des stations
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // DataStore : profil (prénom, enseigne favorite...) et réglages
    implementation(libs.androidx.datastore.preferences)

    // Retrofit + kotlinx.serialization : API prix carburants, Overpass, géocodage, itinéraire
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.serialization)
    implementation(libs.kotlinx.serialization.json)

    // MapLibre : carte libre sans clé d'API (tuiles OpenFreeMap)
    implementation(libs.maplibre.compose)
    // Moteur de rendu natif de MapLibre (OpenGL ES : compatible avec tous les appareils Android 9+)
    implementation(libs.maplibre.native.runtime.opengl)
    // Position de l'utilisateur (Fused Location Provider) + extension coroutines (await)
    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.play.services)
    // Haze : flou d'arrière-plan "verre dépoli" (repli en transparence avant Android 12)
    implementation(libs.haze.blur)
    // Coil : chargement et cache des logos d'enseignes (images Wikimedia Commons)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Tests unitaires (ViewModel, mappers, calculs)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    // Tests d'interface
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
