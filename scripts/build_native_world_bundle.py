#!/usr/bin/env python3
"""Package the complete OSM/DEM chunk dataset as an offline Android asset."""
from __future__ import annotations

import hashlib
import json
from pathlib import Path, PurePosixPath
from zipfile import ZIP_DEFLATED, ZipFile, ZIP64_LIMIT

ROOT = Path(__file__).resolve().parents[1]
WORLD = ROOT / "data" / "world"
ASSETS = ROOT / "android" / "app" / "src" / "main" / "assets" / "world"
MANIFEST = WORLD / "manifest.json"


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()


def main() -> None:
    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    if manifest.get("status") != "ready":
        raise SystemExit("World manifest is not marked ready")
    chunks = manifest.get("chunks")
    if not isinstance(chunks, list) or len(chunks) < 1000:
        raise SystemExit("World manifest does not contain the expected regional chunk coverage")

    ASSETS.mkdir(parents=True, exist_ok=True)
    archive_path = ASSETS / "world-data.zip"
    world_root = WORLD.resolve()
    seen: set[str] = set()
    total_source_bytes = 0

    with ZipFile(archive_path, "w", compression=ZIP_DEFLATED, compresslevel=6, allowZip64=True) as archive:
        for item in chunks:
            relative = PurePosixPath(item["file"])
            if relative.is_absolute() or ".." in relative.parts or not relative.parts:
                raise SystemExit(f"Unsafe chunk path: {relative}")
            name = relative.as_posix()
            if name in seen:
                raise SystemExit(f"Duplicate chunk path: {name}")
            seen.add(name)
            source = (WORLD / Path(*relative.parts)).resolve()
            if world_root not in source.parents or not source.is_file():
                raise SystemExit(f"Missing or unsafe world chunk: {name}")
            size = source.stat().st_size
            if size <= 0 or size > 32_000_000:
                raise SystemExit(f"Invalid source chunk size for {name}: {size}")
            total_source_bytes += size
            archive.write(source, arcname=name)

    if len(seen) != len(chunks):
        raise SystemExit("Not all manifest chunks were packaged")

    (ASSETS / "manifest.json").write_text(
        json.dumps(manifest, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )
    provenance = WORLD / "SOURCE_PROVENANCE.md"
    if provenance.is_file():
        (ASSETS / "SOURCE_PROVENANCE.md").write_text(
            provenance.read_text(encoding="utf-8"), encoding="utf-8"
        )
    digest = sha256(archive_path)
    (ASSETS / "WORLD_BUNDLE_SHA256.txt").write_text(digest + "\n", encoding="ascii")
    info = {
        "chunks": len(chunks),
        "sourceBytes": total_source_bytes,
        "archiveBytes": archive_path.stat().st_size,
        "sha256": digest,
        "featureCounts": manifest.get("featureCounts", {}),
    }
    (ASSETS / "WORLD_BUNDLE_INFO.json").write_text(
        json.dumps(info, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    print(json.dumps(info, ensure_ascii=False))


if __name__ == "__main__":
    main()
