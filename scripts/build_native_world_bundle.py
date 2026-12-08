#!/usr/bin/env python3
"""Validate and bundle every committed Karakalpakstan world chunk for offline Android use."""
from __future__ import annotations
import hashlib
import json
import math
from pathlib import Path
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
WORLD = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "data/world"
ASSETS = Path(sys.argv[2]) if len(sys.argv) > 2 else ROOT / "android/app/src/main/assets/world"
MANIFEST = WORLD / "manifest.json"
ARCHIVE = ASSETS / "world-data.zip"

with MANIFEST.open("r", encoding="utf-8") as handle:
    manifest = json.load(handle)
chunks = manifest.get("chunks")
if manifest.get("status") != "ready" or not isinstance(chunks, list) or not chunks:
    raise SystemExit("World manifest is not ready or has no chunk list")
origin = manifest.get("origin") or {}
try:
    origin_lat = float(origin["lat"])
    origin_lon = float(origin["lon"])
    chunk_bounds = [item["bounds"] for item in chunks]
    min_x = min(float(bounds[0]) for bounds in chunk_bounds)
    min_z = min(float(bounds[1]) for bounds in chunk_bounds)
    max_x = max(float(bounds[2]) for bounds in chunk_bounds)
    max_z = max(float(bounds[3]) for bounds in chunk_bounds)
except (KeyError, TypeError, ValueError, IndexError) as error:
    raise SystemExit(f"Invalid geographic extent in world manifest: {error}")
# Validate coordinates against the actual manifest chunk extent, not a hard-coded
# latitude/longitude box. A 2 km tolerance allows clipped boundary geometries.
margin_m = 2000.0
metres_per_degree = 111320.0
lon_scale = metres_per_degree * math.cos(math.radians(origin_lat))
MIN_LON = origin_lon + (min_x - margin_m) / lon_scale
MAX_LON = origin_lon + (max_x + margin_m) / lon_scale
MIN_LAT = origin_lat - (max_z + margin_m) / metres_per_degree
MAX_LAT = origin_lat - (min_z - margin_m) / metres_per_degree

FEATURES = {
    "roads": 2,
    "buildings": 4,
    "waterways": 2,
    "waterAreas": 4,
    "places": 2,
}
totals = {key: 0 for key in FEATURES}
seen_ids = set()
seen_files = set()
missing = []
total_bytes = 0

def valid_coordinate(point: object, context: str) -> None:
    if not isinstance(point, list) or len(point) < 2:
        raise SystemExit(f"Invalid coordinate in {context}")
    try:
        lon, lat = float(point[0]), float(point[1])
    except (TypeError, ValueError):
        raise SystemExit(f"Non-numeric coordinate in {context}")
    if not math.isfinite(lon) or not math.isfinite(lat) or not (MIN_LON <= lon <= MAX_LON and MIN_LAT <= lat <= MAX_LAT):
        raise SystemExit(f"Coordinate outside Karakalpakstan source extent in {context}: {point}")

ASSETS.mkdir(parents=True, exist_ok=True)
temporary = ARCHIVE.with_suffix(".zip.tmp")
with zipfile.ZipFile(temporary, "w", compression=zipfile.ZIP_DEFLATED,
                     compresslevel=9, allowZip64=True) as bundle:
    for item in chunks:
        relative = item.get("file")
        chunk_id = item.get("id")
        if not isinstance(relative, str) or not relative.startswith("chunks/") or ".." in Path(relative).parts:
            raise SystemExit(f"Unsafe or missing chunk path in manifest: {relative!r}")
        if relative in seen_files or chunk_id in seen_ids:
            raise SystemExit(f"Duplicate chunk path or ID in manifest: {relative}")
        seen_files.add(relative)
        seen_ids.add(chunk_id)
        source = (WORLD / relative).resolve()
        if WORLD.resolve() not in source.parents or not source.is_file():
            missing.append(relative)
            continue
        with source.open("r", encoding="utf-8") as handle:
            chunk = json.load(handle)
        if chunk.get("id") != chunk_id:
            raise SystemExit(f"Chunk ID mismatch: manifest {chunk_id}, file {relative} has {chunk.get('id')}")
        bounds = chunk.get("bounds")
        expected_bounds = item.get("bounds")
        if not isinstance(bounds, list) or len(bounds) != 4 or not isinstance(expected_bounds, list) or len(expected_bounds) != 4:
            raise SystemExit(f"Invalid bounds in {relative}")
        if any(abs(float(a) - float(b)) > 0.01 for a, b in zip(bounds, expected_bounds)):
            raise SystemExit(f"Chunk bounds mismatch: {relative}")
        for key, minimum_points in FEATURES.items():
            features = chunk.get(key)
            if not isinstance(features, list):
                raise SystemExit(f"Missing {key} array in {relative}")
            totals[key] += len(features)
            for feature in features:
                coords = feature.get("coordinates") if isinstance(feature, dict) else None
                if not isinstance(coords, list) or len(coords) < minimum_points:
                    raise SystemExit(f"Invalid {key} geometry in {relative}")
                if key == "places":
                    valid_coordinate(coords, f"{relative}:{key}")
                else:
                    for point in coords:
                        valid_coordinate(point, f"{relative}:{key}")
        terrain = chunk.get("terrain")
        if not isinstance(terrain, dict):
            raise SystemExit(f"Missing DEM grid in {relative}")
        width, height = int(terrain.get("width", 0)), int(terrain.get("height", 0))
        heights = terrain.get("heights")
        if width < 2 or height < 2 or not isinstance(heights, list) or len(heights) != width * height:
            raise SystemExit(f"Invalid DEM sample grid in {relative}")
        if any(not isinstance(value, int) for value in heights):
            raise SystemExit(f"Non-integer DEM sample in {relative}")
        total_bytes += source.stat().st_size
        bundle.write(source, arcname=relative)
    if missing:
        raise SystemExit(f"Missing {len(missing)} chunk files; first: {missing[:5]}")
    expected_counts = manifest.get("featureCounts", {})
    for key, actual in totals.items():
        expected = expected_counts.get(key)
        if expected is not None and int(expected) != actual:
            raise SystemExit(f"{key} total mismatch: manifest={expected}, validated={actual}")
    for optional in ("places-index.json", "SOURCE_PROVENANCE.md"):
        source = WORLD / optional
        if source.is_file():
            bundle.write(source, arcname=optional)

if len(seen_ids) != len(chunks):
    raise SystemExit(f"Chunk manifest mismatch: {len(seen_ids)} indexed vs {len(chunks)}")
temporary.replace(ARCHIVE)
(ASSETS / "manifest.json").write_text(
    json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8"
)
provenance_source = WORLD / "SOURCE_PROVENANCE.md"
if provenance_source.is_file():
    (ASSETS / "SOURCE_PROVENANCE.md").write_text(
        provenance_source.read_text(encoding="utf-8"), encoding="utf-8"
    )
attribution = ASSETS / "ATTRIBUTION.txt"
if not attribution.exists():
    attribution.write_text(
        "© OpenStreetMap contributors. OSM-derived data is licensed under ODbL 1.0.\n"
        "Elevation source: Copernicus DEM GLO-90 DSM. No Aral seabed bathymetry is included.\n",
        encoding="utf-8",
    )
digest = hashlib.sha256(ARCHIVE.read_bytes()).hexdigest()
(ASSETS / "WORLD_BUNDLE_SHA256.txt").write_text(digest + "\n", encoding="ascii")
with zipfile.ZipFile(ARCHIVE, "r") as bundle:
    corrupt = bundle.testzip()
    if corrupt:
        raise SystemExit(f"ZIP CRC validation failed at {corrupt}")
    archived_chunks = [name for name in bundle.namelist() if name.startswith("chunks/") and name.endswith(".json")]
    if len(archived_chunks) != len(chunks):
        raise SystemExit(f"Archive chunk count mismatch: {len(archived_chunks)} vs {len(chunks)}")
info = {
    "chunks": len(chunks),
    "features": totals,
    "uncompressedBytes": total_bytes,
    "archiveBytes": ARCHIVE.stat().st_size,
    "compressionRatio": round(ARCHIVE.stat().st_size / max(1, total_bytes), 4),
    "sha256": digest,
    "archive": str(ARCHIVE.relative_to(ROOT)),
    "coordinateExtent": {"minLon": MIN_LON, "minLat": MIN_LAT, "maxLon": MAX_LON, "maxLat": MAX_LAT},
}
(ASSETS / "WORLD_BUNDLE_INFO.json").write_text(
    json.dumps(info, indent=2) + "\\n", encoding="utf-8"
)
print(json.dumps(info, indent=2))
