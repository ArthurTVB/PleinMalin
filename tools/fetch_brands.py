"""Télécharge l'enseigne de toutes les stations françaises depuis Overpass, par carreaux."""
import json
import sys
import time
import urllib.parse
import urllib.request

SERVERS = [
    "https://overpass.private.coffee/api/interpreter",
    "https://overpass-api.de/api/interpreter",
    "https://overpass.kumi.systems/api/interpreter",
]
OUT = sys.argv[1]

# France métropolitaine + Corse, découpée en carreaux de 2° x 2°
tiles = []
lat = 41.0
while lat < 51.5:
    lon = -5.5
    while lon < 10.0:
        tiles.append((lat, lon, min(lat + 2, 51.5), min(lon + 2, 10.0)))
        lon += 2
    lat += 2
# DOM (Antilles, Guyane, Réunion, Mayotte)
tiles += [(14.3, -61.9, 16.6, -60.7), (2.0, -54.7, 6.0, -51.5), (-21.5, 55.1, -20.8, 55.9), (-13.1, 44.9, -12.5, 45.4)]

found = {}
for index, (s, w, n, e) in enumerate(tiles):
    query = (f'[out:json][timeout:120];nwr["amenity"="fuel"]["ref:FR:prix-carburants"]'
             f'({s},{w},{n},{e});out tags;')
    for attempt in range(6):
        server = SERVERS[attempt % len(SERVERS)]
        url = server + "?" + urllib.parse.urlencode({"data": query})
        request = urllib.request.Request(url, headers={"User-Agent": "PleinMalin-Android/1.0 (build data)"})
        try:
            with urllib.request.urlopen(request, timeout=150) as response:
                body = response.read().decode("utf-8")
            data = json.loads(body)
            for element in data["elements"]:
                tags = element.get("tags", {})
                brand = tags.get("brand", "").strip()
                if not brand:
                    continue
                for ref in tags.get("ref:FR:prix-carburants", "").split(";"):
                    ref = ref.strip()
                    if ref.isdigit():
                        found[ref] = (brand, tags.get("brand:wikidata", "").strip())
            print(f"carreau {index + 1}/{len(tiles)} ok ({len(data['elements'])} stations) via {server}", flush=True)
            break
        except Exception as error:  # serveur saturé, page d'erreur HTML...
            print(f"carreau {index + 1}: échec ({type(error).__name__}) sur {server}, nouvel essai", flush=True)
            time.sleep(5 * (attempt + 1))
    else:
        print(f"carreau {index + 1}: ABANDON", flush=True)

json.dump(found, open(OUT, "w", encoding="utf-8"), ensure_ascii=False)
print("total stations avec enseigne :", len(found))
