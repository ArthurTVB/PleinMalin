# PleinMalin

**Trouvez le carburant le moins cher autour de vous, au bon prix pour votre véhicule.**

PleinMalin est une application Android (Kotlin, Jetpack Compose) qui affiche les prix des carburants de toutes les stations-service de France, à partir des données officielles du Ministère de l'Économie. Elle calcule pour le véhicule de l'utilisateur le coût d'un plein, le coût du trajet jusqu'à la station et l'économie possible, puis délègue le guidage à l'application GPS du téléphone.

> Projet réalisé dans le cadre du TP de développement mobile Android — I5, UniLaSalle Amiens (2026-2027), sujet libre (option A).
> La documentation technique complète se trouve dans [`docs/DOCUMENTATION_TECHNIQUE.md`](docs/DOCUMENTATION_TECHNIQUE.md).

[![CI](https://github.com/ArthurTVB/PleinMalin/actions/workflows/ci.yml/badge.svg)](https://github.com/ArthurTVB/PleinMalin/actions/workflows/ci.yml)

---

## Aperçu

| Accueil | Carte | Fiche station |
|:---:|:---:|:---:|
| <img src="docs/screenshots/04_accueil.png" width="240" alt="Accueil"> | <img src="docs/screenshots/05_carte.png" width="240" alt="Carte des stations"> | <img src="docs/screenshots/06_fiche_station.png" width="240" alt="Fiche d'une station"> |

| Liste des stations | Mes véhicules | Paramètres |
|:---:|:---:|:---:|
| <img src="docs/screenshots/08_liste.png" width="240" alt="Liste des stations"> | <img src="docs/screenshots/09_vehicules.png" width="240" alt="Mes véhicules"> | <img src="docs/screenshots/10_parametres.png" width="240" alt="Paramètres"> |

| Bienvenue | Votre véhicule | Enseigne favorite |
|:---:|:---:|:---:|
| <img src="docs/screenshots/01_onboarding_bienvenue.png" width="240" alt="Onboarding : bienvenue"> | <img src="docs/screenshots/02_onboarding_vehicule.png" width="240" alt="Onboarding : véhicule"> | <img src="docs/screenshots/03_onboarding_enseigne.png" width="240" alt="Onboarding : enseigne"> |

---

## Fonctionnalités

**Premier lancement (onboarding)** — prénom, véhicule (carburants par ordre de préférence, réservoir, consommation), enseigne favorite et autorisation de localisation. Modifiable ensuite depuis les paramètres.

**Accueil** — « Bonjour, Prénom », station la plus proche vendant un carburant du véhicule (distance et durée du trajet, ouverture, prix et fraîcheur du prix), prix les plus bas et moyens dans le rayon, tuiles du véhicule (coût du plein, économie possible, autonomie).

**Carte** — toutes les stations avec le vrai logo de leur enseigne et le prix coloré (vert = moins cher, rouge = plus cher) ; regroupement des stations quand on dézoome ; chargement limité à la zone affichée avec 10 km préchargés autour ; bouton *Rechercher dans cette zone* ; recherche d'une ville ; filtres (carburant, prix maximal, enseignes, ouvert maintenant) ; favoris uniquement ; recentrage sur la position.

**Fiche station** — trajet et durée, coût du carburant pour s'y rendre, coût d'un plein, tous les prix et ruptures, services, horaires, ajout aux favoris, bouton *Y aller* qui ouvre l'application GPS installée (Google Maps, Waze…).

**Liste** — stations autour de soi triées par prix, par distance, ou favoris ; rayon de 2 à 50 km ; mêmes filtres que la carte.

**Véhicules** — plusieurs véhicules avec un nom personnalisé et plusieurs carburants ; choix du véhicule actuel qui sert de référence à toute l'application ; modification et suppression.

**Paramètres** — prénom, enseigne favorite (mise en avant sur la carte et dans la liste), rayon de recherche par défaut, relance de l'introduction, sources des données et licences.

**Qualité** — fonctionne hors-ligne avec les dernières données connues, gère le refus de la localisation et les erreurs réseau, s'adapte aux tablettes (rail de navigation, plusieurs colonnes), interface en verre dépoli blanc et rouge.

---

## Lancer le projet

### Prérequis

- **Android Studio** récent, compatible avec Android Gradle Plugin 9.5 (version 2026.x).
- **Android SDK 37** (installé par Android Studio à la première synchronisation).
- **JDK 25** : Gradle le télécharge automatiquement si nécessaire (toolchain déclarée dans `gradle/gradle-daemon-jvm.properties`).
- Un **émulateur** ou un **téléphone** sous **Android 9 (API 28)** ou plus récent, avec accès à Internet.

Aucune clé d'API n'est nécessaire : toutes les sources de données sont libres et gratuites.

### Depuis Android Studio

1. `File > Open` puis choisir le dossier du projet.
2. Attendre la fin de la synchronisation Gradle.
3. Choisir un appareil et cliquer sur **Run ▶**.

### En ligne de commande

```bash
./gradlew assembleDebug          # construit l'APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # installe l'application sur l'appareil connecté
```

### Astuce émulateur : la position

L'émulateur se place par défaut en Californie, où il n'y a aucune station française. Pour simuler une position en France :
`Extended controls (…) > Location`, saisir par exemple **Lille** ou **Amiens** puis *Set location*,
ou en ligne de commande : `adb emu geo fix 2.2957 49.8941` (longitude, latitude d'Amiens).

### Astuce émulateur : la carte

La carte (MapLibre) exige **OpenGL ES 3.0**, disponible sur pratiquement tous les téléphones Android 9 et plus.
Certains émulateurs anciens (Android 9) n'exposent qu'OpenGL ES 2.0 : l'application affiche alors un message à la place de la carte.
Pour l'activer : `Extended controls (…) > Settings > Advanced > OpenGL ES API level` = *Renderer maximum*, puis redémarrer l'émulateur.

### Compatibilité testée

| Version | Appareil | Résultat |
|---|---|---|
| Android 9 (API 28) | Émulateur Pixel 5 | Tous les écrans, 16 tests sur appareil ✔ (surfaces blanches opaques : le flou n'existe pas avant Android 12) |
| Android 13 (API 33) | Émulateur Pixel 6 | Tous les écrans, 16 tests sur appareil ✔ |
| Android 17 (API 37) | Émulateur Pixel 10 | Tous les écrans, 16 tests sur appareil ✔ |

---

## Tests

```bash
./gradlew testDebugUnitTest            # 117 tests unitaires (JVM, sans appareil)
./gradlew connectedDebugAndroidTest    # 16 tests d'interface et de base de données (appareil requis)
./gradlew lintDebug                    # analyse statique
```

Les tests unitaires couvrent les mappers (sur de vraies réponses des API enregistrées dans `app/src/test/resources`), les calculs, les repositories et tous les ViewModels, à l'aide de faux repositories en mémoire. Les tests sur appareil vérifient la navigation, les écrans principaux et les requêtes Room réelles.

---

## Intégration et déploiement continus

- **CI** (`.github/workflows/ci.yml`) : à chaque pull request et à chaque merge sur `main`, compilation, tests unitaires et lint. L'APK et les rapports sont disponibles dans l'onglet *Actions*.
- **CD** (`.github/workflows/release.yml`) : pousser un tag `vX.Y.Z` lance les tests, construit l'APK et publie une *Release* GitHub avec l'APK téléchargeable.

Le développement s'est fait par étapes, chacune dans sa propre pull request : l'historique des PR retrace l'avancement du projet.

---

## Structure du code

```
app/src/main/java/fr/unilasalle/pleinmalin/
├── PleinMalinApplication.kt   Application : crée le conteneur de dépendances
├── MainActivity.kt            Unique Activity (Compose)
├── di/AppContainer.kt         Injection de dépendances manuelle
├── data/                      Couche données, par fonctionnalité
│   ├── station/  brand/  vehicle/  profile/  geocoding/  routing/  location/  fuel/
│   │   └── remote/ (Retrofit, DTO)  local/ (Room, DataStore)  mapper/  model/  repository/
│   ├── database/              Base Room et convertisseurs
│   └── network/               Client HTTP, Retrofit, JSON
└── ui/                        Couche présentation (MVVM + flux unidirectionnel)
    ├── home/  map/  stations/  vehicles/  settings/  onboarding/
    │   └── XxxRoute (ViewModel ↔ écran)  XxxScreen  XxxUiState  XxxViewModel  mapper/  preview/
    ├── navigation/            Routes typées, NavHost, barre et rail en verre
    ├── components/            Composants réutilisables (verre, boutons, étiquettes carburant…)
    └── theme/                 Couleurs, formes, typographie, couleurs des carburants et enseignes
```

---

## Sources des données

| Source | Utilisation | Licence |
|---|---|---|
| [Prix des carburants — flux instantané v2](https://data.economie.gouv.fr/explore/dataset/prix-des-carburants-en-france-flux-instantane-v2/) (Ministère de l'Économie) | Stations, prix, ruptures, services, horaires | Licence Ouverte (Etalab) |
| [OpenStreetMap](https://www.openstreetmap.org/copyright) (extrait embarqué + API [Overpass](https://overpass-api.de)) | Enseignes des stations | ODbL |
| [Wikidata](https://www.wikidata.org) et [Wikimedia Commons](https://commons.wikimedia.org) | Logos des enseignes | CC0 (Wikidata) / licence propre à chaque fichier |
| [OpenFreeMap](https://openfreemap.org) | Fond de carte | ODbL (données OpenStreetMap) |
| [Géoplateforme IGN](https://geoservices.ign.fr/documentation/services/services-geoplateforme/geocodage) | Recherche de ville | Licence Ouverte |
| [OSRM](https://project-osrm.org) | Distance et durée des trajets | BSD (logiciel) / ODbL (données) |

Les prix sont indicatifs : ils sont déclarés par les stations et peuvent avoir changé.
