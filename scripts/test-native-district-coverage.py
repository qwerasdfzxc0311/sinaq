#!/usr/bin/env python3
"""Verify every ADM2 unit has real OSM POIs and appears in the authored campaign route."""
from __future__ import annotations
import json
import math
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
manifest = json.loads((ROOT / "data/world/manifest.json").read_text(encoding="utf-8"))
places_doc = json.loads((ROOT / "data/world/places-index.json").read_text(encoding="utf-8"))
boundary_doc = json.loads((ROOT / "android/app/src/main/assets/world/karakalpakstan-admin2.geojson").read_text(encoding="utf-8"))
mission_source = (ROOT / "android/app/src/main/java/uz/sinnaq/game/NativeMissionCatalog.kt").read_text(encoding="utf-8")
origin = manifest["origin"]
origin_lat, origin_lon = float(origin["lat"]), float(origin["lon"])
metres = 111320.0
lon_scale = metres * math.cos(math.radians(origin_lat))

def local(point):
    lon, lat = float(point[0]), float(point[1])
    return ((lon - origin_lon) * lon_scale, -(lat - origin_lat) * metres)

def area(ring):
    return abs(sum(
        ring[i][0] * ring[(i + 1) % len(ring)][1] -
        ring[(i + 1) % len(ring)][0] * ring[i][1]
        for i in range(len(ring))
    )) * .5

def contains(x, z, ring):
    inside = False
    j = len(ring) - 1
    for i, a in enumerate(ring):
        b = ring[j]
        if (a[1] > z) != (b[1] > z):
            cross_x = (b[0] - a[0]) * (z - a[1]) / (b[1] - a[1]) + a[0]
            if x < cross_x:
                inside = not inside
        j = i
    return inside

districts = []
for feature in boundary_doc.get("features", []):
    props = feature.get("properties") or {}
    name = props.get("displayName") or props.get("shapeName")
    geometry = feature.get("geometry") or {}
    kind = geometry.get("type")
    coordinates = geometry.get("coordinates") or []
    polygons = [coordinates] if kind == "Polygon" else coordinates if kind == "MultiPolygon" else []
    rings = []
    for polygon in polygons:
        if not polygon or len(polygon[0]) < 3:
            continue
        ring = [local(point) for point in polygon[0]]
        xs = [point[0] for point in ring]
        zs = [point[1] for point in ring]
        rings.append((ring, min(xs), max(xs), min(zs), max(zs), area(ring)))
    if name and rings:
        districts.append((name, rings, sum(r[5] for r in rings),
                          min(r[1] for r in rings), max(r[2] for r in rings),
                          min(r[3] for r in rings), max(r[4] for r in rings)))

place_records = places_doc.get("places", [])
if len(place_records) < 7000:
    raise SystemExit(f"Expected at least 7,000 named OSM POIs, found {len(place_records)}")
if places_doc.get("count") not in (None, len(place_records)):
    raise SystemExit("Global POI index count metadata does not match the actual records")

counts = {name: 0 for name, *_ in districts}
for place in place_records:
    coordinates = place.get("coordinates")
    if not isinstance(coordinates, list) or len(coordinates) < 2:
        continue
    try:
        x, z = local(coordinates)
    except (TypeError, ValueError):
        continue
    if not math.isfinite(x) or not math.isfinite(z):
        continue
    matches = []
    for name, rings, total_area, min_x, max_x, min_z, max_z in districts:
        if not (min_x <= x <= max_x and min_z <= z <= max_z):
            continue
        if any(rminx <= x <= rmaxx and rminz <= z <= rmaxz and contains(x, z, ring)
               for ring, rminx, rmaxx, rminz, rmaxz, _ in rings):
            matches.append((total_area, name))
    if matches:
        counts[min(matches)[1]] += 1

if len(districts) != 17:
    raise SystemExit(f"Expected 17 administrative units, found {len(districts)}")
empty = [name for name, count in counts.items() if count == 0]
if empty:
    raise SystemExit(f"Administrative units without indexed OSM places: {empty}")

route_match = re.search(r"private val districtRoute = listOf\((.*?)\n    \)", mission_source, re.S)
if not route_match:
    raise SystemExit("Campaign districtRoute block is missing")
route = re.findall(r'"([^"]+)"', route_match.group(1))
district_names = set(counts)
if len(route) != 30:
    raise SystemExit(f"Expected 30 campaign district assignments, found {len(route)}")
missing = sorted(district_names - set(route))
unknown = sorted(set(route) - district_names)
if missing or unknown:
    raise SystemExit(f"Campaign route mismatch; missing={missing}, unknown={unknown}")
if len(set(route)) != 17:
    raise SystemExit(f"Campaign route must visit all 17 units; found {len(set(route))}")

print(f"District POI coverage and campaign route validation passed ({len(place_records)} global POIs)")
for name in sorted(counts):
    print(f"{name}: {counts[name]} indexed POIs")
print(f"Campaign missions: {len(route)} across {len(set(route))} administrative units")
