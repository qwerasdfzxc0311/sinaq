#!/usr/bin/env python3
"""Fetch pinned geoBoundaries ADM1/ADM2 sources and package Karakalpakstan districts."""
from __future__ import annotations
import hashlib
import json
import re
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "android/app/src/main/assets/world"
COMMIT = "9469f09"
REPO = "wmgeolab/geoBoundaries"
SOURCES = {
    "ADM1": {
        "path": f"releaseData/gbOpen/UZB/ADM1/geoBoundaries-UZB-ADM1.geojson",
        "oid": "32552c187bd709f4f7d18e191d724edb8fcd2215d4519ffaa8ff02adcc16bca5",
        "size": 505441,
        "year": "2017",
        "license": "Open Data Commons Open Database License 1.0",
        "upstream": "OpenStreetMap, Wambacher",
    },
    "ADM2": {
        "path": f"releaseData/gbOpen/UZB/ADM2/geoBoundaries-UZB-ADM2.geojson",
        "oid": "b7ffa2f946cd0274052548f196115055af77519552a3155d4ccc12d9e297033f",
        "size": 822611,
        "year": "2020",
        "license": "Creative Commons Attribution 3.0 Intergovernmental Organisations (CC BY 3.0 IGO)",
        "upstream": "OCHA ROCCA",
    },
}
PARENT_SHAPE_ID = "4885205B61406292800140"
EXPECTED = {
    "amudarya": "Amudaryo",
    "beruniy": "Beruniy",
    "bozatau": "Bo‘zatov",
    "ellikqala": "Ellikqal’a",
    "kegeyli": "Kegeyli",
    "chimbay": "Chimboy",
    "karauzyak": "Qorao‘zak",
    "kungrad": "Qo‘ng‘irot",
    "kanlikul": "Qanliko‘l",
    "muynak": "Mo‘ynoq",
    "nukus": "Nukus",
    "taxiatosh": "Taxiatosh",
    "takhtakupyr": "Taxtako‘pir",
    "turtkul": "To‘rtko‘l",
    "khodjeili": "Xo‘jayli",
    "shumanay": "Shumanay",
}

def download_lfs(path: str, oid: str, size: int) -> bytes:
    media_url = f"https://media.githubusercontent.com/media/{REPO}/{COMMIT}/{path}"
    request = urllib.request.Request(media_url, headers={"User-Agent": "SINNAQ-world-data-builder/1.0"})
    try:
        with urllib.request.urlopen(request, timeout=90) as response:
            data = response.read()
        if len(data) == size and hashlib.sha256(data).hexdigest() == oid:
            return data
    except Exception:
        pass

    endpoint = f"https://github.com/{REPO}.git/info/lfs/objects/batch"
    payload = json.dumps({
        "operation": "download",
        "transfers": ["basic"],
        "objects": [{"oid": oid, "size": size}],
    }).encode("utf-8")
    request = urllib.request.Request(
        endpoint,
        data=payload,
        headers={
            "Accept": "application/vnd.git-lfs+json",
            "Content-Type": "application/vnd.git-lfs+json",
            "User-Agent": "SINNAQ-world-data-builder/1.0",
        },
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=45) as response:
        batch = json.load(response)
    item = batch["objects"][0]
    if item.get("error"):
        raise RuntimeError(f"Git LFS download negotiation failed: {item['error']}")
    action = item["actions"]["download"]
    request = urllib.request.Request(action["href"], headers=action.get("header", {}))
    with urllib.request.urlopen(request, timeout=90) as response:
        data = response.read()
    if len(data) != size or hashlib.sha256(data).hexdigest() != oid:
        raise RuntimeError(f"geoBoundaries {path} checksum/size mismatch")
    return data

def norm(value: object) -> str:
    text = str(value or "").lower()
    replacements = {"’": "", "‘": "", "'": "", "ʻ": "", "ı": "i", "ö": "o", "ü": "u", "ğ": "g", "ş": "s", "ç": "c"}
    for source, target in replacements.items():
        text = text.replace(source, target)
    return re.sub(r"[^a-z0-9]+", "", text)

def valid_geometry(feature: dict) -> None:
    geometry = feature.get("geometry") or {}
    kind = geometry.get("type")
    coordinates = geometry.get("coordinates")
    if kind == "Polygon":
        polygons = [coordinates]
    elif kind == "MultiPolygon":
        polygons = coordinates
    else:
        raise RuntimeError(f"Unsupported district geometry type: {kind}")
    if not isinstance(polygons, list) or not polygons:
        raise RuntimeError("District geometry has no polygon rings")
    for polygon in polygons:
        if not isinstance(polygon, list) or not polygon:
            raise RuntimeError("District polygon has no exterior ring")
        ring = polygon[0]
        if not isinstance(ring, list) or len(ring) < 4:
            raise RuntimeError("District exterior ring has fewer than four coordinates")
        for point in ring:
            if not isinstance(point, list) or len(point) < 2:
                raise RuntimeError("Invalid district coordinate")
            lon, lat = float(point[0]), float(point[1])
            if not (55.0 < lon < 65.0 and 38.0 < lat < 46.0):
                raise RuntimeError(f"District coordinate outside Karakalpakstan source extent: {point}")

OUT.mkdir(parents=True, exist_ok=True)
downloaded = {}
for level, meta in SOURCES.items():
    raw = download_lfs(meta["path"], meta["oid"], meta["size"])
    downloaded[level] = json.loads(raw.decode("utf-8-sig"))

adm1_features = downloaded["ADM1"].get("features", [])
parent = next((feature for feature in adm1_features
               if str(feature.get("properties", {}).get("shapeID")) == PARENT_SHAPE_ID
               or str(feature.get("properties", {}).get("shapeISO", "")).upper() == "UZ-QR"), None)
if parent is None:
    raise RuntimeError("Could not identify Republic of Karakalpakstan ADM1 parent polygon")
parent_props = parent.get("properties", {})
parent_id = str(parent_props.get("shapeID", PARENT_SHAPE_ID))
parent_name = str(parent_props.get("shapeName", "Republic of Karakalpakstan"))

selected = []
missing_parent_fields = 0
for feature in downloaded["ADM2"].get("features", []):
    props = feature.get("properties") or {}
    parent_id_value = str(props.get("ADM1_ID", ""))
    parent_name_value = str(props.get("ADM1_NAME", ""))
    if not parent_id_value and not parent_name_value:
        missing_parent_fields += 1
        continue
    if parent_id_value == parent_id or norm(parent_name_value) in {
        norm(parent_name), "republicofkarakalpakstan", "karakalpakstan"
    }:
        valid_geometry(feature)
        source_name = str(props.get("shapeName", ""))
        props["displayName"] = EXPECTED.get(norm(source_name), source_name)
        props["sourceName"] = source_name
        selected.append(feature)

if not 14 <= len(selected) <= 20:
    raise RuntimeError(f"Unexpected Karakalpakstan ADM2 count: {len(selected)}")
selected.sort(key=lambda feature: norm(feature.get("properties", {}).get("displayName", "")))
found = {norm(f.get("properties", {}).get("sourceName", "")) for f in selected}
missing_names = [label for key, label in EXPECTED.items() if not any(key in name or name in key for name in found)]

output = {
    "type": "FeatureCollection",
    "metadata": {
        "region": "Republic of Karakalpakstan",
        "parentShapeId": parent_id,
        "parentShapeName": parent_name,
        "districtCount": len(selected),
        "missingExpectedNames": missing_names,
        "geoBoundariesCommit": COMMIT,
        "ADM1": SOURCES["ADM1"],
        "ADM2": SOURCES["ADM2"],
        "citation": "Runfola et al. (2020), geoBoundaries: A global database of political administrative boundaries, PLOS ONE 15(4): e0231866.",
    },
    "features": selected,
}
target = OUT / "karakalpakstan-admin2.geojson"
target.write_text(json.dumps(output, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
provenance = {
    "region": "Republic of Karakalpakstan",
    "districtCount": len(selected),
    "districtNames": [f.get("properties", {}).get("displayName") for f in selected],
    "missingExpectedNames": missing_names,
    "sources": SOURCES,
    "geoBoundariesCommit": COMMIT,
    "parentShapeId": parent_id,
    "parentShapeName": parent_name,
}
(OUT / "ADMIN_BOUNDARY_PROVENANCE.json").write_text(
    json.dumps(provenance, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
)
attribution_file = OUT / "ATTRIBUTION.txt"
existing_attribution = attribution_file.read_text(encoding="utf-8") if attribution_file.exists() else ""
boundary_credit = (
    "\nAdministrative boundaries: geoBoundaries, Uzbekistan ADM2 (2020), "
    "upstream OCHA ROCCA, CC BY 3.0 IGO; geoBoundaries release commit 9469f09. "
    "ADM1 parent-name reference: geoBoundaries Uzbekistan ADM1 (2017), "
    "OpenStreetMap/Wambacher, ODbL 1.0; parent geometry is not redistributed. "
    "Citation: Runfola et al. (2020), PLOS ONE 15(4): e0231866.\n"
)
if "geoBoundaries, Uzbekistan ADM2" not in existing_attribution:
    attribution_file.write_text(existing_attribution.rstrip() + boundary_credit, encoding="utf-8")
print(json.dumps(provenance, ensure_ascii=False, indent=2))
