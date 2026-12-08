#!/usr/bin/env python3
"""Validate the pinned offline Karakalpakstan ADM3 boundary asset."""
from __future__ import annotations
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "android/app/src/main/assets/world/karakalpakstan-admin2.geojson"
PROVENANCE = ROOT / "android/app/src/main/assets/world/ADMIN_BOUNDARY_PROVENANCE.json"
ATTRIBUTION = ROOT / "android/app/src/main/assets/world/ATTRIBUTION.txt"
EXPECTED_COMMIT = "1df25e4df1ef582905bfb3f6e5c56a608953deb3"
EXPECTED_NAMES = {
    "Amudaryo tumani", "Beruniy tumani", "Bo‘zatov tumani", "Chimboy tumani",
    "Ellikqal’a tumani", "Kegeyli tumani", "Mo‘ynoq tumani", "Nukus shahri",
    "Nukus tumani", "Qanliko‘l tumani", "Qo‘ng‘irot tumani", "Qorao‘zak tumani",
    "Shumanay tumani", "Taxiatosh tumani", "Taxtako‘pir tumani", "To‘rtko‘l tumani",
    "Xo‘jayli tumani",
}

if not ASSET.is_file() or not PROVENANCE.is_file():
    raise SystemExit("Offline district GeoJSON/provenance asset is missing")

data = json.loads(ASSET.read_text(encoding="utf-8"))
provenance = json.loads(PROVENANCE.read_text(encoding="utf-8"))
if data.get("type") != "FeatureCollection":
    raise SystemExit("District asset is not a GeoJSON FeatureCollection")
metadata = data.get("metadata") or {}
if metadata.get("sourceCommit") != EXPECTED_COMMIT:
    raise SystemExit("District boundary source commit changed without review")
if metadata.get("sourceLicense") != "CC BY 4.0":
    raise SystemExit("District source license metadata is missing or changed")
if metadata.get("underlyingMapDataLicense") != "OpenStreetMap ODbL 1.0":
    raise SystemExit("OpenStreetMap ODbL attribution metadata is missing")

features = data.get("features")
if not isinstance(features, list) or len(features) != 17:
    raise SystemExit(f"Expected exactly 17 admin units, found {len(features) if isinstance(features, list) else 'invalid'}")

names = set()
osm_ids = set()
codes = set()
vertex_count = 0
for feature in features:
    props = feature.get("properties") or {}
    name = props.get("displayName")
    if name not in EXPECTED_NAMES:
        raise SystemExit(f"Unexpected district label: {name!r}")
    if name in names:
        raise SystemExit(f"Duplicate district label: {name}")
    names.add(name)
    osm_id = str(props.get("osm_id", ""))
    code = str(props.get("code", ""))
    if not osm_id or osm_id in osm_ids or not code or code in codes:
        raise SystemExit(f"Missing/duplicate OSM ID or district code for {name}")
    osm_ids.add(osm_id)
    codes.add(code)
    if int(props.get("obl_code", -1)) != 1735:
        raise SystemExit(f"District {name} is not in Karakalpakstan parent code 1735")
    normalized_source_name = " ".join(str(props.get("name_en", "")).split())
    if props.get("sourceName") != normalized_source_name:
        raise SystemExit(f"Source-name provenance mismatch for {name}")

    geometry = feature.get("geometry") or {}
    kind = geometry.get("type")
    coordinates = geometry.get("coordinates")
    if kind == "Polygon":
        polygons = [coordinates]
    elif kind == "MultiPolygon":
        polygons = coordinates
    else:
        raise SystemExit(f"Unsupported geometry type for {name}: {kind}")
    if not isinstance(polygons, list) or not polygons:
        raise SystemExit(f"Empty district polygon for {name}")
    for polygon in polygons:
        if not polygon or not isinstance(polygon[0], list) or len(polygon[0]) < 4:
            raise SystemExit(f"Invalid outer ring for {name}")
        ring = polygon[0]
        if ring[0][:2] != ring[-1][:2]:
            raise SystemExit(f"Unclosed outer ring for {name}")
        for point in ring:
            if not isinstance(point, list) or len(point) < 2:
                raise SystemExit(f"Invalid coordinate for {name}")
            lon, lat = float(point[0]), float(point[1])
            if not (55.0 <= lon <= 65.0 and 38.0 <= lat <= 47.0):
                raise SystemExit(f"District coordinate outside regional extent for {name}: {point}")
            vertex_count += 1

missing = sorted(EXPECTED_NAMES - names)
if missing:
    raise SystemExit(f"Missing administrative units: {missing}")
if provenance.get("sourceCommit") != EXPECTED_COMMIT or provenance.get("validatedCount") != 17:
    raise SystemExit("District provenance does not match the committed GeoJSON")
credits = ATTRIBUTION.read_text(encoding="utf-8") if ATTRIBUTION.is_file() else ""
if "Tolegen Akynzhanov" not in credits or "ODbL 1.0" not in credits or "CC BY 4.0" not in credits:
    raise SystemExit("Required boundary and OSM attribution is missing")

print(json.dumps({
    "status": "PASS",
    "region": "Republic of Karakalpakstan",
    "adminUnits": len(features),
    "districts": sorted(names),
    "osmRelations": len(osm_ids),
    "outerRingVertices": vertex_count,
    "sourceCommit": EXPECTED_COMMIT,
    "sourceLicense": "CC BY 4.0 + underlying OpenStreetMap ODbL 1.0",
}, ensure_ascii=False, indent=2))
