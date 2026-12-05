"""Construit les fichiers embarqués (brands_fr.csv, brand_logos.csv) à partir de l'extrait OSM."""
import collections
import json
import re
import sys
import unicodedata
import urllib.parse
import urllib.request

SOURCE, ASSETS = sys.argv[1], sys.argv[2]
data = json.load(open(SOURCE, encoding="utf-8"))  # ref -> [brand, wikidata]

# Mêmes règles que KnownBrand.fromName dans l'application
KNOWN = {
    "TOTALENERGIES": ["total"], "LECLERC": ["leclerc"], "INTERMARCHE": ["intermarche"],
    "CARREFOUR": ["carrefour"], "AUCHAN": ["auchan"],
    "SYSTEME_U": ["systeme u", "super u", "hyper u", "u express", "station u", "magasins u"],
    "ESSO": ["esso"], "BP": ["bp"], "SHELL": ["shell"], "AVIA": ["avia"], "ENI": ["eni", "agip"],
    "CASINO": ["casino", "geant"], "DYNEFF": ["dyneff"], "NETTO": ["netto"], "ELAN": ["elan"],
}


def normalize(text):
    text = unicodedata.normalize("NFD", text)
    text = "".join(c for c in text if not unicodedata.combining(c)).lower()
    return re.sub(r"[^a-z0-9]+", " ", text).strip()


def known_brand(name):
    norm = normalize(name)
    words = norm.split()
    for key, keywords in KNOWN.items():
        for kw in keywords:
            if (" " in kw and kw in norm) or (len(kw) <= 3 and kw in words) or (len(kw) > 3 and any(w.startswith(kw) for w in words)):
                return key
    return None


qids_by_known = collections.defaultdict(collections.Counter)
all_qids = set()
for ref, (brand, qid) in data.items():
    if qid:
        all_qids.add(qid)
        key = known_brand(brand)
        if key:
            qids_by_known[key][qid] += 1

print("Identifiant le plus fréquent par enseigne connue :")
canonical = {}
for key in KNOWN:
    counter = qids_by_known.get(key)
    if counter:
        canonical[key] = counter.most_common(1)[0][0]
        print(f"  {key}: {counter.most_common(3)}")
all_qids |= set(canonical.values())

# Logos de toutes les marques, par lots de 50, via SPARQL
logos = {}
qids = sorted(all_qids)
for start in range(0, len(qids), 50):
    batch = qids[start:start + 50]
    query = "SELECT ?item ?logo WHERE { VALUES ?item { %s } ?item wdt:P154 ?logo }" % " ".join("wd:" + q for q in batch)
    url = "https://query.wikidata.org/sparql?" + urllib.parse.urlencode({"query": query, "format": "json"})
    request = urllib.request.Request(url, headers={"User-Agent": "PleinMalin-Android/1.0 (build data)"})
    with urllib.request.urlopen(request, timeout=60) as response:
        for row in json.load(response)["results"]["bindings"]:
            qid = row["item"]["value"].rsplit("/", 1)[-1]
            file_name = urllib.parse.unquote(row["logo"]["value"].split("Special:FilePath/", 1)[-1])
            logos.setdefault(qid, file_name)

with open(ASSETS + "/brands_fr.csv", "w", encoding="utf-8", newline="\n") as out:
    out.write("# Enseignes des stations-service françaises, extraites d'OpenStreetMap (© contributeurs OSM, licence ODbL)\n")
    out.write("# idStation;enseigne;idWikidata\n")
    for ref in sorted(data, key=int):
        brand, qid = data[ref]
        out.write(f"{ref};{brand.replace(';', ',')};{qid}\n")

with open(ASSETS + "/brand_logos.csv", "w", encoding="utf-8", newline="\n") as out:
    out.write("# Logos des marques (propriété P154 de Wikidata, fichiers Wikimedia Commons)\n")
    out.write("# idWikidata;fichierCommons (vide = pas de logo)\n")
    for qid in qids:
        out.write(f"{qid};{logos.get(qid, '')}\n")

print(f"{len(data)} enseignes, {len(qids)} marques, {len(logos)} logos")
print("CANONICAL=" + json.dumps(canonical))
