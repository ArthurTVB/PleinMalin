# Outils : données embarquées des enseignes

L'API officielle des prix ne donne pas l'enseigne des stations. L'application embarque donc un extrait
OpenStreetMap (`app/src/main/assets/brands_fr.csv`) et les logos des marques (`brand_logos.csv`),
importés dans Room au premier lancement. Ces deux scripts permettent de les régénérer.

```bash
# 1. Enseignes de toutes les stations françaises (Overpass, carreau par carreau, avec nouvelles tentatives)
python tools/fetch_brands.py brands_fr.json

# 2. Fichiers CSV embarqués + logos (requêtes SPARQL Wikidata)
python tools/build_seed.py brands_fr.json app/src/main/assets
```

Après une régénération, incrémenter `SEED_VERSION` dans `BrandSeedLoader.kt` pour que les applications
déjà installées réimportent les données.

Données : © contributeurs OpenStreetMap (licence ODbL), Wikidata (CC0), Wikimedia Commons.
