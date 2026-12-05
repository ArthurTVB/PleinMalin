# PleinMalin — Documentation technique

TP Développement mobile Android — I5, UniLaSalle Amiens (2026-2027) — sujet libre (option A).

## Sommaire

1. [Sujet et objectifs](#1-sujet-et-objectifs)
2. [Fonctionnalités développées](#2-fonctionnalités-développées)
3. [Architecture retenue](#3-architecture-retenue)
4. [Principales bibliothèques](#4-principales-bibliothèques)
5. [API externes](#5-api-externes)
6. [Gestion des erreurs et des cas limites](#6-gestion-des-erreurs-et-des-cas-limites)
7. [Tests et qualité](#7-tests-et-qualité)
8. [Difficultés rencontrées](#8-difficultés-rencontrées)
9. [Améliorations possibles](#9-améliorations-possibles)
10. [Conformité aux exigences du TP](#10-conformité-aux-exigences-du-tp)

---

## 1. Sujet et objectifs

### Le problème

Le prix des carburants varie fortement d'une station à l'autre, parfois de plus de 20 centimes par litre dans une même ville. Les données officielles existent (les stations doivent déclarer leurs prix à l'État), mais elles sont brutes : pas d'enseigne, des horaires stockés dans un texte JSON, et aucun lien avec le véhicule de l'automobiliste.

### Public cible

Le grand public : tout automobiliste qui veut savoir **où faire le plein au meilleur prix** et **combien cela va lui coûter**, sans créer de compte.

### Objectifs

- Afficher les prix de toutes les stations autour de l'utilisateur, sur une carte et dans une liste.
- Adapter l'affichage au **véhicule** de l'utilisateur : bon carburant, coût d'un plein, coût du trajet jusqu'à la station.
- Fonctionner **sans compte** et **sans clé d'API**, uniquement avec des données ouvertes.
- Rester utilisable **hors-ligne** avec les dernières données connues.
- Proposer une interface soignée (blanc et rouge, surfaces en verre dépoli) et adaptée aux téléphones comme aux tablettes.
- Démontrer une architecture Android moderne, testée et maintenable.

L'application s'inspire de Gasoil Now et de TotalEnergies Services pour les fonctionnalités et l'ergonomie, avec sa propre identité visuelle.

---

## 2. Fonctionnalités développées

| Écran | Fonctionnalités |
|---|---|
| **Onboarding** (premier lancement) | 5 pages : bienvenue, prénom, véhicule, enseigne favorite, localisation. Validation page par page, rien n'est enregistré avant la fin, bouton retour du téléphone géré. Relançable depuis les paramètres, pré-rempli. |
| **Accueil** | « Bonjour, Prénom » ; station la plus proche vendant un carburant du véhicule (distance et durée routières, ouvert/fermé, prix et fraîcheur) ; prix les plus bas et moyens dans le rayon ; tuiles du véhicule (coût du plein, économie possible, autonomie) ; tirer pour rafraîchir. |
| **Carte** | Marqueurs avec logo d'enseigne et prix coloré selon le tiers de prix ; regroupement des stations proches au dézoom ; chargement limité à la zone visible + 10 km préchargés ; *Rechercher dans cette zone* ; recherche de ville ; filtres (carburant indépendant du véhicule, prix maximal, enseignes, ouvert maintenant) ; favoris uniquement ; recentrage ; enseigne favorite mise en avant. |
| **Fiche station** | Coût du trajet et du plein, distance et durée, tous les prix, ruptures, services, horaires jour par jour, favori, *Y aller* (application GPS du téléphone). |
| **Liste** | Onglets *Moins chères / Plus proches / Favoris* ; rayon de 2 à 50 km ; filtres ; carte synthétique par station ; ouverture de la station sur la carte. |
| **Véhicules** | Plusieurs véhicules nommés ; plusieurs carburants par ordre de préférence ; véhicule actuel unique ; ajout, modification, suppression avec confirmation. |
| **Paramètres** | Prénom, enseigne favorite, rayon par défaut, accès aux véhicules, relance de l'introduction, sources des données et licences. |

**Transverses** : vrais logos des enseignes, mode hors-ligne (cache Room), adaptation tablette (rail de navigation latéral, grilles multi-colonnes, deux colonnes sur l'accueil), accessibilité (descriptions des icônes, rôles *onglet*, *case d'option*, *interrupteur* pour TalkBack), mise en forme française des nombres.

---

## 3. Architecture retenue

### 3.1 Choix : MVVM + flux de données unidirectionnel (UDF)

Le cours présente MVVM + UDF comme base et MVI comme modèle mental plus strict. J'ai retenu **MVVM + UDF** :

- chaque écran expose **un seul état immuable** (`XxxUiState`, une `data class` ou une interface `sealed`) dans un `StateFlow` ;
- l'écran **affiche cet état** et **remonte des événements** (callbacks `onXxx`) au ViewModel ;
- les **événements ponctuels** (navigation après enregistrement, déplacement de la caméra, message) passent par un `Channel`, qui ne les rejoue pas après une rotation.

MVI aurait imposé une classe `Intent` et un *reducer* par écran. Pour des écrans dont les actions sont simples (choisir un onglet, un rayon, un favori), cela ajoutait du code sans bénéfice réel. L'état unique et immuable, qui est l'apport principal de MVI, est conservé.

### 3.2 Couches et dépendances

```mermaid
flowchart TB
    subgraph UI["Couche présentation (ui/)"]
        Screen["XxxScreen<br/>composables sans état"]
        Route["XxxRoute<br/>relie écran et ViewModel"]
        VM["XxxViewModel<br/>StateFlow&lt;XxxUiState&gt;"]
    end
    subgraph DATA["Couche données (data/)"]
        Repo["Repositories<br/>(interfaces + implémentations)"]
        Remote["remote/<br/>Retrofit + DTO"]
        Local["local/<br/>Room + DataStore"]
        Mapper["mapper/<br/>DTO → Entity → modèle"]
    end
    DI["di/AppContainer<br/>injection manuelle"]

    Screen -- "événements (onXxx)" --> Route --> VM
    VM -- "UiState" --> Route -- "état" --> Screen
    VM --> Repo
    Repo --> Remote
    Repo --> Local
    Repo --> Mapper
    DI -. "fournit" .-> VM
    DI -. "assemble" .-> Repo
```

- **Les écrans ne connaissent ni Retrofit, ni Room, ni DataStore** : uniquement les interfaces des repositories, fournies par `AppContainer`.
- **Trois modèles distincts** : DTO (format du serveur), Entity (format de stockage), modèle métier (format utile à l'écran), reliés par des mappers testés. Un changement d'API ne touche que le DTO et son mapper.
- **Injection de dépendances manuelle** (`AppContainer`, créé dans `PleinMalinApplication`), comme en TD. Hilt n'apportait pas assez pour une application de cette taille, et l'assemblage reste lisible en un seul fichier.
- Pas de couche *domain* séparée : les quelques règles métier (calculs de coût, choix du carburant, statut d'ouverture) sont des fonctions pures dans `data/fuel/util` et `data/station/model`. Comme le dit le cours, *créer une couche ne la rend pas utile*.

### 3.3 Organisation du code

Le code reprend la structure du TD, **par fonctionnalité** :

- `data/<fonctionnalité>/{remote, local, mapper, model, repository}`
- `ui/<écran>/{XxxRoute, XxxScreen, XxxUiState, XxxViewModel, mapper/, preview/}`
- `ui/components/` : composants réutilisables ; `ui/theme/` : identité visuelle.

### 3.4 Données : stratégie *offline-first*

```mermaid
sequenceDiagram
    participant UI as Écran
    participant VM as ViewModel
    participant R as StationRepository
    participant DB as Room
    participant API as API prix
    participant OSM as Overpass

    UI->>VM: affichage
    VM->>R: observeStationsIn(zone)
    R->>DB: requête (Flow)
    DB-->>UI: stations en cache (immédiat)
    VM->>R: refreshStationsIn(zone)
    R->>API: page 1 (total)
    R->>API: pages suivantes en parallèle
    R->>DB: upsert
    DB-->>UI: nouvelles stations (automatique)
    R-)OSM: enseignes manquantes (arrière-plan)
    OSM--)DB: enseignes
    DB-->>UI: logos (automatique)
```

- **Room est la source de vérité** : les écrans observent la base (`Flow`), le réseau ne fait que la mettre à jour. Sans réseau, les dernières stations restent affichées avec un bandeau « Données hors-ligne ».
- Les **enseignes** de toutes les stations françaises sont **embarquées** dans l'application (extrait OpenStreetMap de 7 609 stations, dossier `assets`) et importées dans Room au premier lancement (`BrandSeedLoader`) : elles s'affichent immédiatement, même hors-ligne.
- Overpass ne sert plus qu'à compléter et rafraîchir (stations nouvelles, données de plus de 30 jours). Il est appelé *après* les prix, dans un scope applicatif, pour que l'écran n'attende jamais ce service lent et parfois saturé.
- Les **logos** viennent de Wikidata (propriété P154) et de Wikimedia Commons ; ils sont eux aussi embarqués, puis complétés par une requête SPARQL pour une marque nouvelle.
- Le cache est nettoyé au bout de 7 jours, **sauf les favoris** (table séparée).
- **DataStore** stocke le petit état du profil (prénom, enseigne favorite, rayon, onboarding terminé), **Room** les données structurées (véhicules, favoris, stations, enseignes), conformément au raccourci du cours : « petit réglage → DataStore ; données métier structurées → Room ».

Base Room `pleinmalin.db` (version 2, avec migration depuis la version 1) :

| Table | Contenu |
|---|---|
| `vehicles` | Véhicules : nom, carburants ordonnés, réservoir, consommation, véhicule actuel (unique, garanti par des transactions) |
| `favorite_stations` | Identifiants des stations favorites |
| `stations` | Cache des stations : position (indexée), adresse, prix (JSON), ruptures, services, horaires bruts |
| `brands` | Enseigne de chaque station issue d'OpenStreetMap (y compris « introuvable », pour ne pas redemander) |
| `brand_logos` | Logo de chaque marque : identifiant Wikidata → fichier Wikimedia Commons (ajoutée en version 2) |

### 3.5 Gestion des états

| Niveau | Outil | Exemple |
|---|---|---|
| État local d'un composant | `remember` / `rememberSaveable` | Feuille de filtres ouverte, brouillon des filtres |
| État d'écran | `StateFlow` dans le ViewModel | `HomeUiState`, `MapUiState` |
| Combinaison de sources | `combine`, `flatMapLatest`, `shareIn` | Accueil : profil + véhicule + position + cache + rafraîchissement + itinéraire |
| Événements ponctuels | `Channel` → `receiveAsFlow` | `VehicleEditorEvent.Saved`, `MapEvent.MoveCamera` |
| Collecte selon le cycle de vie | `collectAsStateWithLifecycle`, `SharingStarted.WhileSubscribed(5 s)` | Aucune collecte en arrière-plan, rotation sans rechargement |

### 3.6 Navigation

- **Une seule Activity** et Navigation Compose avec des **routes typées** (`@Serializable`) : les arguments sont vérifiés à la compilation.
- **Informations transmises entre écrans** :
  - `Destination.Map(stationId)` : l'accueil et la liste ouvrent une station précise sur la carte ;
  - `Destination.VehicleEditor(vehicleId)` : modification d'un véhicule.

  Les ViewModels lisent ces arguments avec `SavedStateHandle.toRoute()`, ce qui les rend testables sans Android.
- Changement d'onglet avec sauvegarde et restauration de l'état de chaque onglet.
- Navigation adaptative : barre flottante en bas sur téléphone, rail latéral sur tablette (largeur ≥ 600 dp, `WindowSizeClass`).
- La racine (`PleinMalinRoot`) affiche l'onboarding ou l'application selon le drapeau DataStore, sans flash au démarrage.

### 3.7 Interface

- **Jetpack Compose + Material 3**, palette claire unique (blanc dominant, rouge pour les actions), formes très arrondies.
- **Verre dépoli** : `GlassBackdrop` / `GlassSurface` floutent ce qui est derrière avec Haze. La carte est rendue en TextureView pour pouvoir être floutée sous les commandes. Avant Android 12, un voile blanc presque opaque remplace le flou.
- **Logos d'enseignes** chargés par Coil, partagés par toute l'interface via un `CompositionLocal` ; pastille arrondie plus large que haute pour que les logotypes en longueur restent lisibles ; sigle aux couleurs de la marque en attendant le chargement ou si le logo n'existe pas.
- **Étiquettes carburant** aux formes et couleurs européennes : rond pour l'essence, carré pour le gazole, losange pour le GPL.
- **Marqueurs de carte en Compose** posés aux coordonnées GPS (`placedAt`) : logo, prix coloré, favori, enseigne favorite. Le regroupement est calculé en Kotlin.

---

## 4. Principales bibliothèques

| Bibliothèque | Version | Rôle et justification |
|---|---|---|
| Kotlin | 2.4.20 | Langage imposé ; version exigée par MapLibre Compose |
| Jetpack Compose (BOM) + Material 3 | 2026.09.00 | Interface déclarative imposée ; composants Material (feuilles, puces, boutons segmentés, actualisation par tirage) |
| Material 3 Adaptive | 1.3.0 | Classes de taille de fenêtre pour passer de la barre au rail sur tablette |
| Lifecycle (ViewModel, runtime-compose) | 2.11.1 | État d'écran qui survit aux rotations, collecte des `Flow` selon le cycle de vie |
| Navigation Compose | 2.10.1 | Navigation entre écrans avec routes typées et arguments |
| Room (+ KSP) | 2.8.5 | Base SQLite : véhicules, favoris, cache hors-ligne ; requêtes vérifiées à la compilation, `Flow` observables, transactions |
| DataStore Preferences | 1.2.0 | Préférences du profil, asynchrone et observable (remplace SharedPreferences) |
| Retrofit + kotlinx.serialization | 3.0.0 / 1.12.0 | Appels HTTP typés et conversion JSON ↔ Kotlin, sans réflexion |
| Coroutines (+ play-services) | 1.11.0 | Asynchronisme sans bloquer l'interface ; `await()` sur les tâches de localisation |
| MapLibre Compose + moteur OpenGL | 0.20.0 / 0.202610.0 | Carte vectorielle libre, native Compose, **sans clé d'API** (contrairement à Google Maps) |
| Play Services Location | 21.4.0 | Position par le *Fused Location Provider* (GPS + Wi-Fi + réseau, rapide et économe) |
| Haze (haze-blur) | 2.1.0 | Flou d'arrière-plan pour l'effet verre, avec repli automatique avant Android 12 |
| Coil (compose, network-okhttp) | 3.3.0 | Chargement et cache (mémoire + disque) des logos ; réutilise le client HTTP de l'app, dont le User-Agent est exigé par Wikimedia |
| JUnit 4, kotlinx-coroutines-test | 4.13.2 / 1.11.0 | Tests unitaires des ViewModels et des `Flow` |
| Compose UI Test, AndroidX Test | BOM / 1.3.0 | Tests d'interface et tests Room sur appareil |

Les icônes de l'interface sont des vecteurs Material intégrés ; seuls les logos d'enseignes sont des images téléchargées.

---

## 5. API externes

| API | Point d'accès | Utilisation |
|---|---|---|
| **Prix des carburants** (Ministère de l'Économie, Opendatasoft) | `GET https://data.economie.gouv.fr/api/explore/v2.1/catalog/datasets/prix-des-carburants-en-france-flux-instantane-v2/records` | Stations, prix (6 carburants), dates de mise à jour, ruptures, services, horaires |
| **Overpass** (OpenStreetMap) | `GET https://overpass-api.de/api/interpreter?data=…` (+ 2 miroirs) | Enseigne de chaque station |
| **Géoplateforme IGN** | `GET https://data.geopf.fr/geocodage/search?q=…&type=municipality` | Recherche de ville |
| **OSRM** | `GET https://router.project-osrm.org/route/v1/driving/{lon,lat;lon,lat}?overview=false` | Distance et durée en voiture |
| **Wikidata SPARQL** | `GET https://query.wikidata.org/sparql?query=SELECT ?item ?logo …wdt:P154…` | Logo des marques nouvelles |
| **Wikimedia Commons** | `https://commons.wikimedia.org/wiki/Special:FilePath/<fichier>?width=128` | Image du logo (vignette PNG, même pour un SVG) |
| **OpenFreeMap** | `https://tiles.openfreemap.org/styles/positron` | Style et tuiles de la carte |

### Détails importants

- **Filtres géographiques de l'API des prix** (langage ODSQL) :
  - `in_bbox(geom, sud, ouest, nord, est)` pour la carte ;
  - `within_distance(geom, geom'POINT(lon lat)', 10km)` pour l'accueil et la liste.
- **Pagination** : 100 résultats par page. La première page donne le total, les suivantes sont demandées **en parallèle** (`async`/`awaitAll`), dans la limite de 1 000 stations.
- **Champ `select`** : seuls les champs utiles sont demandés, pour une réponse plus légère.
- **Lien entre les deux sources** : l'API officielle ne fournit pas l'enseigne. Dans OpenStreetMap, les stations portent le tag `ref:FR:prix-carburants`, qui contient l'identifiant officiel de la station, et le tag `brand`. Le rapprochement se fait sur cet identifiant. Un même élément OSM peut porter plusieurs identifiants séparés par `;`.
- **Horaires** : le champ `horaires` est un *texte* contenant du JSON. Le créneau d'un jour peut être un objet ou une liste (pause de midi). Il est relu par `parseOpeningHours`, qui gère aussi les créneaux passant minuit.
- **Logos** : l'identifiant Wikidata saisi dans OpenStreetMap est parfois faux (une station Esso portait celui de BP). Pour les 15 grandes enseignes, un identifiant vérifié (`KnownBrand.wikidataId`) est donc prioritaire.
- **Guidage** : il n'utilise aucune API. Un intent `geo:` ouvre l'application GPS choisie par l'utilisateur.

---

## 6. Gestion des erreurs et des cas limites

| Situation | Comportement |
|---|---|
| Pas de réseau / délai dépassé | Le cache reste affiché, avec un bandeau « Données hors-ligne » et un bouton Réessayer. Les exceptions sont traduites en messages lisibles (`ErrorMapper`). |
| Serveur en erreur, JSON inattendu | DTO tolérants (`ignoreUnknownKeys`, champs facultatifs). Une donnée illisible (prix nul, date invalide, horaires corrompus) est ignorée sans planter. |
| Overpass saturé (502) ou muet | Enseignes déjà embarquées dans l'app ; pour les compléments, trois serveurs essayés à la suite avec 25 s maximum chacun, nouvelles tentatives après 5 s puis 15 s, en arrière-plan. Sans enseigne, la station reste affichée avec une icône générique. |
| Logo introuvable ou image indisponible | Sigle aux couleurs de la marque (ex. Carrefour et Système U, dont les logos ne sont pas sur Wikimedia Commons). |
| OSRM indisponible | Estimation : distance à vol d'oiseau × 1,3 à 50 km/h, signalée comme approximative. |
| Localisation refusée | Explication et bouton d'autorisation. Recherche de ville possible sur la carte. Une permission accordée ensuite dans les réglages est détectée au retour sur l'écran. |
| Position introuvable (GPS coupé, intérieur) | Délai maximal de 10 s, repli sur la dernière position connue, puis message avec bouton Réessayer. |
| Zone trop grande sur la carte | Pas de téléchargement en dessous d'un zoom « département » : message « Zoomez pour afficher les stations ». |
| Aucune station / aucun favori / filtres trop stricts | Message dédié avec la solution possible. |
| Saisie invalide (véhicule, prénom) | Erreurs affichées sous les champs après la première tentative ; rien n'est enregistré. |
| Suppression du véhicule actuel | Confirmation, puis un autre véhicule devient automatiquement le véhicule actuel (transaction Room). |
| Rotation, onglet quitté | ViewModels et `rememberSaveable` : aucun rechargement ni perte de saisie. |
| Aucune application GPS installée | Message au lieu d'un plantage (`ActivityNotFoundException`). |

---

## 7. Tests et qualité

- **117 tests unitaires** (JVM) :
  - mappers testés sur de **vraies réponses enregistrées** des API (`src/test/resources`) ;
  - horaires (pause de midi, après minuit, jour fermé), calculs de coût, regroupement et niveaux de prix, filtres, tris ;
  - repositories (pagination, serveurs de secours, nouvelles tentatives, repli d'itinéraire, logos Wikidata) ;
  - **tous les ViewModels**, avec de faux repositories en mémoire (`test/.../fake`).
- **16 tests sur appareil** :
  - navigation entre onglets et vers les paramètres ;
  - écrans d'onboarding, d'accueil, de liste, de fiche station et de paramètres pilotés par des états de test ;
  - requêtes Room réelles sur une base en mémoire (jointures enseigne/favori, véhicule actuel, nettoyage du cache, import des enseignes embarquées sans écraser une donnée plus récente).
- **Lint** sans erreur à chaque PR ; les seuls avertissements signalent des versions plus récentes des bibliothèques, volontairement non adoptées pour garder des versions éprouvées.
- **CI GitHub Actions** sur chaque PR (compilation, tests, lint) et **CD** sur tag (Release avec APK).
- Chaque étape a été **testée à la main sur émulateur** avec des données réelles (Amiens, Lille), y compris le mode avion et le refus de permission.

---

## 8. Difficultés rencontrées

1. **Pas d'enseigne dans les données officielles.** L'API de l'État ne fournit ni la marque ni le logo. Solution : une deuxième source, OpenStreetMap via Overpass, reliée par le tag `ref:FR:prix-carburants`, et un rattachement des noms variés (« Total Access », « Super U », « Esso Express ») aux grandes enseignes (`KnownBrand`).

2. **Overpass souvent saturé, puis muet.** Le serveur principal répondait régulièrement « 502 at capacity », puis plus du tout (requête bloquée jusqu'au délai maximal), et les miroirs étaient souvent en panne. Sur une installation neuve, les enseignes et donc les logos n'apparaissaient pas. Première réponse : enseignes non bloquantes (arrière-plan, serveurs de secours, nouvelles tentatives, cache de 30 jours). Solution finale : un **extrait OpenStreetMap des 7 609 stations françaises** est embarqué dans l'application et importé au premier lancement ; Overpass ne fait plus que compléter, avec un délai total court par serveur. L'extrait a lui-même été construit par un script qui interroge Overpass carreau par carreau, en réessayant sur plusieurs serveurs.

3. **Logos des enseignes.** L'API officielle ne fournit ni enseigne ni logo, et il fallait éviter d'inclure des images sous droits dans le dépôt. Les logos sont donc récupérés depuis Wikidata et Wikimedia Commons. Deux pièges : des identifiants Wikidata erronés dans OpenStreetMap (corrigés par des identifiants vérifiés pour les grandes enseignes) et des logotypes très larges, illisibles dans un petit cercle (affichés dans une pastille plus large que haute). Carrefour et Système U n'ont pas de logo sur Commons : leur sigle coloré est conservé.

4. **Format irrégulier des données.** Horaires en texte JSON, créneau seul ou liste, listes parfois nulles, prix aberrants. D'où des DTO tolérants et des mappers défensifs, testés sur de vraies réponses.

5. **MapLibre Compose 0.20 (architecture native récente).** La bibliothèque n'embarque pas son moteur de rendu : l'application plantait au chargement de la carte (`UnsatisfiedLinkError`). Il a fallu ajouter le moteur OpenGL, puis découvrir que sa version doit être **strictement identique** à celle de l'interface native (`0.202610.0`) : une version voisine provoquait une erreur de symbole introuvable. La documentation étant rare, l'API a été étudiée directement dans les sources de la bibliothèque.

6. **Localisation qui ne répondait jamais.** En mode « économie d'énergie », sans Wi-Fi ni antenne (cas de l'émulateur), la demande de position ne se terminait pas. Solution : GPS précis quand il est autorisé, réutilisation d'une position de moins d'une minute, délai maximal de 10 s et repli sur la dernière position connue.

7. **Effet verre sur une carte.** Le flou ne peut capturer qu'une vue dessinée par Compose : la carte a été passée en TextureView pour être floutée sous les commandes.

8. **Bugs révélés par les tests.**
   - Découpage des prix en tiers incorrect (le prix du milieu sortait en rouge).
   - État de la carte figé tant que la carte n'avait pas signalé sa zone.
   - Introduction relancée depuis les paramètres qui reprenait à la dernière page et restait bloquée, car le ViewModel était rattaché à l'Activity. Corrigé par une remise à zéro à chaque nouvel affichage, sans perdre la progression en cas de rotation.

9. **Environnement de test.** L'émulateur a parfois perdu son DNS après des passages en mode avion ; il a fallu le redémarrer avec des serveurs DNS explicites. Les tests sur appareil réinstallent l'application et effacent ses données, ce qui oblige à refaire l'onboarding avant chaque vérification manuelle.

---

## 9. Améliorations possibles

- **Historique des prix** et graphique d'évolution par station, à partir des archives quotidiennes du même jeu de données.
- **Alertes de prix** : notification quand le carburant passe sous un seuil dans une zone (WorkManager).
- **Mise à jour automatique de l'extrait d'enseignes embarqué** (tâche planifiée qui régénère `brands_fr.csv`), et logos de Carrefour et Système U depuis une source autorisée par ces marques.
- **Regroupement plus fin** : la grille peut placer un groupe tout près d'une station isolée ; un algorithme par distance (ou le regroupement natif des sources GeoJSON de MapLibre) l'éviterait.
- **Tri de la liste par coût total** : prix du plein + coût du trajet, pour savoir si une station plus éloignée vaut vraiment le détour.
- **Mode sombre**, en dérivant la palette actuelle.
- **Widget d'écran d'accueil** avec le prix le plus bas autour de soi.
- **Hilt** si l'application grandit (plus de dépendances, portées plus fines).
- **Tests de capture d'écran** (Roborazzi/Paparazzi) pour détecter les régressions visuelles, et exécution des tests instrumentés dans la CI sur émulateur.
- **Version publiée signée** (Play Store), avec un serveur de routage hébergé plutôt que le serveur de démonstration OSRM.

---

## 10. Conformité aux exigences du TP

| Exigence | Réalisation |
|---|---|
| Plusieurs interfaces (≥ 3) | 8 écrans : onboarding, accueil, carte (+ fiche station), liste, véhicules, éditeur de véhicule, paramètres |
| Navigation entre les écrans | Navigation Compose, routes typées, barre / rail adaptatifs |
| Information communiquée entre écrans | `stationId` (accueil / liste → carte), `vehicleId` (véhicules → éditeur) |
| Au moins un appel à une API | 7 services : prix des carburants, Overpass, Wikidata, Wikimedia Commons, IGN, OSRM, tuiles OpenFreeMap |
| Base de données utile (Room) | 5 tables : véhicules, favoris, cache des stations, enseignes, logos (avec migration de version) |
| Interactions utilisateur | Favoris, formulaires (onboarding, véhicule, profil), filtres, recherche, tri, rayon |
| Gestion des erreurs | Voir la section 6 |
| Architecture cohérente | MVVM + UDF, couches présentation / données, repositories, injection manuelle |
| Kotlin, Jetpack Compose, Android 9 minimum | Kotlin 2.4, 100 % Compose, `minSdk 28` |
| Responsive téléphone et tablette | Rail sur tablette, grilles adaptatives, largeurs maximales |
| Pas de blocage de l'interface | Coroutines ; Room et Retrofit exécutent leurs requêtes `suspend` hors du thread principal ; travail de fond sur `Dispatchers.IO` ; téléchargements en parallèle |
| Code clair et commenté | Commentaires en français sur chaque classe et choix non évident |
| Documentation | Ce document + [README](../README.md) |
| Bonus : tests, README, CI | 117 tests unitaires, 16 tests sur appareil, CI/CD GitHub Actions |
