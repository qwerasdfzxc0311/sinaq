#!/usr/bin/env python3
"""Build a compressed, random-access archive of all committed Karakalpakstan world chunks."""
from __future__ import annotations
import hashlib
import json
import os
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

ASSETS.mkdir(parents=True, exist_ok=True)
temporary = ARCHIVE.with_suffix(".zip.tmp")
seen = set()
missing = []
total_bytes = 0
with zipfile.ZipFile(temporary, "w", compression=zipfile.ZIP_DEFLATED,
                     compresslevel=9, allowZip64=True) as bundle:
    for item in chunks:
        relative = item.get("file")
        if not isinstance(relative, str) or not relative.startswith("chunks/") or ".." in Path(relative).parts:
            raise SystemExit(f"Unsafe or missing chunk path in manifest: {relative!r}")
        if relative in seen:
            raise SystemExit(f"Duplicate chunk path in manifest: {relative}")
        seen.add(relative)
        source = (WORLD / relative).resolve()
        if WORLD.resolve() not in source.parents or not source.is_file():
            missing.append(relative)
            continue
        size = source.stat().st_size
        total_bytes += size
        bundle.write(source, arcname=relative)
    if missing:
        raise SystemExit(f"Missing {len(missing)} chunk files; first: {missing[:5]}")
    for optional in ("places-index.json", "SOURCE_PROVENANCE.md"):
        source = WORLD / optional
        if source.is_file():
            bundle.write(source, arcname=optional)
if len(seen) != len(chunks):
    raise SystemExit(f"Chunk manifest mismatch: {len(seen)} indexed vs {len(chunks)}")

temporary.replace(ARCHIVE)
manifest_copy = ASSETS / "manifest.json"
manifest_copy.write_text(json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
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
    if len([name for name in bundle.namelist() if name.startswith("chunks/") and name.endswith(".json")]) != len(chunks):
        raise SystemExit("Archive chunk count does not match the manifest")
print(json.dumps({
    "chunks": len(chunks),
    "uncompressedBytes": total_bytes,
    "archiveBytes": ARCHIVE.stat().st_size,
    "compressionRatio": round(ARCHIVE.stat().st_size / max(1, total_bytes), 4),
    "sha256": digest,
    "archive": str(ARCHIVE.relative_to(ROOT)),
}, indent=2))
