#!/usr/bin/env python3
"""Fetch pinned geoBoundaries ADM1/ADM2 sources and package Karakalpakstan districts."""
from __future__ import annotations
import hashlib
import json
import re
import urllib.request
import urllib.parse
from datetime import datetime, timezone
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
DISPLAY_ALIASES = {
    "amudarya": "Amudaryo", "beruni": "Beruniy",
    "bozatau": "Bo‘zatov", "bozataw": "Bo‘zatov", "bozatov": "Bo‘zatov",
    "ellikqala": "Ellikqal’a", "ellikkala": "Ellikqal’a",
    "kegeyli": "Kegeyli", "chimbay": "Chimboy",
    "karauzyak": "Qorao‘zak", "karauzek": "Qorao‘zak",
    "kungrad": "Qo‘ng‘irot", "qongirot": "Qo‘ng‘irot",
    "kanlikul": "Qanliko‘l", "kalykyl": "Qanliko‘l", "qanlikul": "Qanliko‘l",
    "muynak": "Mo‘ynoq",
    "taxiatosh": "Taxiatosh", "takhiatash": "Taxiatosh", "taqiyatas": "Taxiatosh",
    "takhtakupyr": "Taxtako‘pir", "takhtakupir": "Taxtako‘pir",
    "turtkul": "To‘rtko‘l",
    "khodjeili": "Xo‘jayli", "khojeyli": "Xo‘jayli",
    "shumanay": "Shumanay",
}
EXPECTED_NAMES = [
    "Amudaryo", "Beruniy", "Bo‘zatov", "Chimboy", "Ellikqal’a",
    "Qanliko‘l", "Qorao‘zak", "Kegeyli", "Xo‘jayli", "Qo‘ng‘irot",
    "Mo‘ynoq", "Nukus tumani", "Shumanay", "Taxiatosh",
    "Taxtako‘pir", "To‘rtko‘l", "Nukus shahri",
]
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

def outer_rings(feature: dict) -> list:
    geometry = feature.get("geometry") or {}
    kind = geometry.get("type")
    coordinates = geometry.get("coordinates")
    if kind == "Polygon":
        return [polygon[0] for polygon in [coordinates] if polygon]
    if kind == "MultiPolygon":
        return [polygon[0] for polygon in coordinates if polygon]
    return []

def point_in_ring(lon: float, lat: float, ring: list) -> bool:
    inside = False
    j = len(ring) - 1
    for i, point in enumerate(ring):
        x1, y1 = float(point[0]), float(point[1])
        x2, y2 = float(ring[j][0]), float(ring[j][1])
        cross = (lon - x1) * (y2 - y1) - (lat - y1) * (x2 - x1)
        if abs(cross) < 1e-10 and min(x1, x2) - 1e-10 <= lon <= max(x1, x2) + 1e-10 and min(y1, y2) - 1e-10 <= lat <= max(y1, y2) + 1e-10:
            return True
        if (y1 > lat) != (y2 > lat):
            at_x = (x2 - x1) * (lat - y1) / (y2 - y1) + x1
            if lon < at_x:
                inside = not inside
        j = i
    return inside

parent_rings = outer_rings(parent)
if not parent_rings:
    raise RuntimeError("Karakalpakstan ADM1 parent has no exterior polygon")
def in_parent(point: list) -> bool:
    return any(point_in_ring(float(point[0]), float(point[1]), ring) for ring in parent_rings)

def polygon_area(feature: dict) -> float:
    area = 0.0
    for ring in outer_rings(feature):
        for i, point in enumerate(ring):
            nxt = ring[(i + 1) % len(ring)]
            area += float(point[0]) * float(nxt[1]) - float(nxt[0]) * float(point[1])
    return abs(area) * 0.5

def canonical_name(source_name: str, feature: dict | None = None) -> str:
    normalized = norm(source_name)
    if normalized.startswith("nukus"):
        return "Nukus shahri" if feature is not None and polygon_area(feature) < 0.12 else "Nukus tumani"
    return next((label for key, label in DISPLAY_ALIASES.items() if key in normalized), source_name)

def same_point(a: list, b: list) -> bool:
    return abs(float(a[0]) - float(b[0])) < 1e-7 and abs(float(a[1]) - float(b[1])) < 1e-7

def stitch_outer_rings(members: list) -> list:
    segments = []
    for member in members:
        if member.get("type") != "way" or member.get("role", "outer") not in ("outer", ""):
            continue
        geometry = member.get("geometry") or []
        points = [[float(point["lon"]), float(point["lat"])] for point in geometry if "lon" in point and "lat" in point]
        if len(points) >= 2:
            segments.append(points)
    rings = []
    while segments:
        ring = segments.pop(0)
        guard = len(segments) + 2
        while not same_point(ring[0], ring[-1]) and guard > 0:
            guard -= 1
            joined = False
            for index, segment in enumerate(segments):
                if same_point(ring[-1], segment[0]):
                    ring.extend(segment[1:])
                elif same_point(ring[-1], segment[-1]):
                    ring.extend(reversed(segment[:-1]))
                elif same_point(ring[0], segment[-1]):
                    ring = segment[:-1] + ring
                elif same_point(ring[0], segment[0]):
                    ring = list(reversed(segment[1:])) + ring
                else:
                    continue
                segments.pop(index)
                joined = True
                break
            if not joined:
                raise RuntimeError("OSM district relation has an unclosed outer ring")
        if len(ring) >= 4 and same_point(ring[0], ring[-1]):
            rings.append(ring)
    return rings

def osm_district_name(raw_name: str) -> str | None:
    normalized = norm(raw_name)
    raw_lower = raw_name.lower()
    if any(alias in normalized for alias in ("taxiatosh", "takhiatash", "taqiyatas", "tahiyatash")) or "тахиаташ" in raw_lower:
        return "Taxiatosh"
    if any(alias in normalized for alias in ("bozatau", "bozataw", "bozatov")) or "бозатау" in raw_lower:
        return "Bo‘zatov"
    return None

def fetch_osm_district_relations() -> list:
    regex = "Taxiatosh|Takhiatash|Taqiyatas|Takhiyatash|Bozatau|Bozataw|Bozatov|Тахиаташ|Бозатау"
    all_parent_points = [point for ring in parent_rings for point in ring]
    min_lon = min(float(point[0]) for point in all_parent_points) - .05
    max_lon = max(float(point[0]) for point in all_parent_points) + .05
    min_lat = min(float(point[1]) for point in all_parent_points) - .05
    max_lat = max(float(point[1]) for point in all_parent_points) + .05
    bbox = f"({min_lat:.5f},{min_lon:.5f},{max_lat:.5f},{max_lon:.5f})"
    query = (
        '[out:json][timeout:90];'
        f'relation["boundary"="administrative"]["name"~"{regex}",i]{bbox};'
        'out geom;'
    )
    body = urllib.parse.urlencode({"data": query}).encode("utf-8")
    errors = []
    for endpoint in (
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
        "https://overpass.private.coffee/api/interpreter",
        "https://overpass.nchc.org.tw/api/interpreter",
    ):
        try:
            request = urllib.request.Request(
                endpoint, data=body,
                headers={"User-Agent": "SINNAQ-world-data-builder/1.0", "Content-Type": "application/x-www-form-urlencoded"},
                method="POST",
            )
            with urllib.request.urlopen(request, timeout=120) as response:
                return json.load(response).get("elements", [])
        except Exception as error:
            errors.append(f"{endpoint}: {error}")
    raise RuntimeError("All Overpass endpoints failed: " + " | ".join(errors))

selected = []
all_adm2 = downloaded["ADM2"].get("features", [])
for feature in all_adm2:
    rings = outer_rings(feature)
    points = [point for ring in rings for point in ring]
    if not points:
        continue
    inside_count = sum(1 for point in points if in_parent(point))
    if inside_count / len(points) >= 0.50:
        valid_geometry(feature)
        props = feature.get("properties") or {}
        source_name = str(props.get("shapeName", ""))
        props["displayName"] = canonical_name(source_name, feature)
        props["sourceName"] = source_name
        selected.append(feature)

if not selected:
    print("ADM1 parent properties:", json.dumps(parent.get("properties", {}), ensure_ascii=False))
    print("ADM2 sample properties:", json.dumps(
        [feature.get("properties", {}) for feature in all_adm2[:8]], ensure_ascii=False
    ))
    raise RuntimeError("No ADM2 features intersect the Republic of Karakalpakstan parent polygon")

existing_names = {norm(feature.get("properties", {}).get("displayName", "")) for feature in selected}
osm_candidates = {}
for relation in fetch_osm_district_relations():
    if relation.get("type") != "relation":
        continue
    tags = relation.get("tags") or {}
    raw_name = str(tags.get("name", tags.get("official_name", "")))
    display_name = osm_district_name(raw_name)
    if display_name is None or norm(display_name) in existing_names:
        continue
    admin_level = str(tags.get("admin_level", ""))
    if admin_level and admin_level not in ("6", "7"):
        continue
    rings = stitch_outer_rings(relation.get("members", []))
    if not rings:
        continue
    geometry = (
        {"type": "Polygon", "coordinates": [rings[0]]}
        if len(rings) == 1
        else {"type": "MultiPolygon", "coordinates": [[ring] for ring in rings]}
    )
    feature = {
        "type": "Feature",
        "properties": {
            "shapeID": f"osm-relation-{relation.get('id')}",
            "shapeName": raw_name,
            "sourceName": raw_name,
            "displayName": display_name,
            "source": "OpenStreetMap",
            "osmRelationId": relation.get("id"),
            "admin_level": admin_level,
            "wikidata": tags.get("wikidata", ""),
        },
        "geometry": geometry,
    }
    valid_geometry(feature)
    area = polygon_area(feature)
    if display_name not in osm_candidates or area > osm_candidates[display_name][0]:
        osm_candidates[display_name] = (area, feature)

osm_added = []
for display_name, (_, feature) in osm_candidates.items():
    selected.append(feature)
    osm_added.append(display_name)

selected.sort(key=lambda feature: norm(feature.get("properties", {}).get("displayName", "")))
found = {norm(feature.get("properties", {}).get("displayName", "")) for feature in selected}
missing_names = [name for name in EXPECTED_NAMES if norm(name) not in found]
if missing_names:
    raise RuntimeError(
        f"Missing current Karakalpakstan administrative units: {missing_names}; "
        f"selected={[(feature.get('properties') or {}).get('displayName') for feature in selected]}"
    )
if len(selected) != len(EXPECTED_NAMES):
    raise RuntimeError(f"Expected {len(EXPECTED_NAMES)} administrative units, found {len(selected)}")
output = {
    "type": "FeatureCollection",
    "metadata": {
        "region": "Republic of Karakalpakstan",
        "parentShapeId": parent_id,
        "parentShapeName": parent_name,
        "selectionMethod": "ADM2 polygon vertex containment in pinned Karakalpakstan ADM1 polygon plus current OSM district relations",
        "districtCount": len(selected),
        "expectedDistrictCount": len(EXPECTED_NAMES),
        "osmSupplementalDistricts": osm_added,
        "missingExpectedNames": missing_names,
        "geoBoundariesCommit": COMMIT,
        "ADM1": SOURCES["ADM1"],
        "ADM2": SOURCES["ADM2"],
        "OSMOverpass": {"retrievedAt": datetime.now(timezone.utc).isoformat(), "license": "ODbL 1.0"},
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
    "districtSourceNames": [f.get("properties", {}).get("sourceName") for f in selected],
    "osmSupplementalDistricts": osm_added,
    "missingExpectedNames": missing_names,
    "sources": SOURCES,
    "geoBoundariesCommit": COMMIT,
    "parentShapeId": parent_id,
    "parentShapeName": parent_name,
    "selectionMethod": "ADM2 polygon vertex containment in pinned Karakalpakstan ADM1 polygon plus current OSM district relations",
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
    "Current supplemental district relations: OpenStreetMap contributors, ODbL 1.0. "
    "Citation: Runfola et al. (2020), PLOS ONE 15(4): e0231866.\n"
)
if "geoBoundaries, Uzbekistan ADM2" not in existing_attribution:
    attribution_file.write_text(existing_attribution.rstrip() + boundary_credit, encoding="utf-8")
print(json.dumps(provenance, ensure_ascii=False, indent=2))
