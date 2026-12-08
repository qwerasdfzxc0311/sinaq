# SINNAQ regional map data pipeline

## Source and provenance

- Roads, building footprints, waterways and mapped POIs: OpenStreetMap through the daily Geofabrik Uzbekistan PBF extract.
- Administrative boundary: geoBoundaries `gbOpen/UZB/ADM1`; metadata reports boundary ID `UZB-ADM1-4885205`, boundary year 2017 and ODbL 1.0. It is a reference boundary, not a legal cadastral survey.
- The exact PBF and boundary GeoJSON SHA-256 values, build timestamp, boundary ID/year/licence and OSM attribution are written to `data/world/SOURCE_PROVENANCE.md`.
- OSM-derived data is ODbL 1.0: preserve © OpenStreetMap contributors attribution and share-alike obligations.

## Generated dataset

A source-backed dataset has been generated and committed to this branch. The current checked-in `data/world/manifest.json` is the source of truth for the latest feature counts and chunk count. The first validated build contained 10,632 2 km chunks, 61,784 clipped road records, 169,339 clipped building records, 11,514 waterways and 7,309 place/POI records. Those are clipped records, not unique OSM objects. The provenance report also records unique IDs and total chunk bytes.

The latest validated build (2026-12-08 07:25 UTC) contains 13,566 chunks and 80,179,450 bytes of chunk JSON (largest chunk 1,651,148 bytes). Clipped records: 61,784 roads, 169,340 buildings, 11,514 waterways, 4,830 water-area polygons and 12,964 place/POI points. Unique OSM feature IDs: 41,025 roads, 166,193 buildings, 4,574 waterways, 843 water areas and 12,964 POIs. The searchable multilingual index contains 7,662 named places. Coordinate, chunk-boundary, manifest and POI-index validation passed in GitHub Actions run 48010375606. Full report: `data/world/VALIDATION_REPORT.json`; source checksums: `data/world/SOURCE_PROVENANCE.md`. Always read the manifest rather than hardcoding counts in the game.

## Automated build

GitHub Actions workflow `.github/workflows/build-regional-world.yml`:
1. Downloads the Geofabrik Uzbekistan PBF and geoBoundaries ADM1 metadata/GeoJSON.
2. Selects exactly one Karakalpakstan boundary feature; fails on zero or multiple matches.
3. Clips the PBF to that boundary and filters roads, buildings, waterways and POIs.
4. Exports GeoJSON and converts features into 2 km chunks.
5. Builds the searchable multilingual place index.
6. Validates every chunk coordinate against its chunk bounds and checks manifest counts and POI index coverage.
7. Records checksums/provenance and commits the generated data to the feature branch. Before pushing, the workflow rebases the generated commit onto the latest branch head to avoid losing concurrent code commits.

The chunk builder clips line and outer building rings to chunk rectangles. It retains WGS84 longitude/latitude for feature geometry and uses local equirectangular metres centred on Nukus for chunk indexing. Chunk files are sharded by x-coordinate under `data/world/chunks/<x>/` so no single folder has thousands of files.

## Runtime integration

`js/regional-world-stream.js` loads nearby chunks when the manifest has `status: ready`, disposes distant geometry and exposes cached geographic anchors for gameplay. The game prefers the regional dataset and falls back to the limited Nukus demo only when regional data is unavailable.

- Roads are rendered as simplified tubes; buildings as extruded footprint shells.
- NPCs and merchant characters spawn near imported building/POI coordinates.
- Parked vehicles and ambient traffic use imported road polylines.
- Building entry points are estimated from the footprint perimeter; OSM does not reliably supply private door positions.
- Interior rooms are generated gameplay content, not surveyed interior plans.
- Mission and destination markers use named POI coordinates.

## Remaining accuracy and gameplay limits

OSM coverage is community-maintained and may omit rural roads/buildings. The 2017 boundary source is not a current legal border determination. Building height is estimated if tags are absent. Polygon holes/courtyards, DEM terrain and elevation alignment, connected road graph routing, lane directions, traffic rules, full vehicle physics and runtime browser/Android QA remain incomplete. Do not label the map as cadastral, survey-grade, photorealistic or fully navigable until those are separately implemented and verified.

## Elevation data pipeline

A separate workflow, `.github/workflows/build-terrain.yml`, attaches terrain samples to the existing regional OSM chunks without downloading the Uzbekistan PBF again.

- Source: public Copernicus DEM GLO-90 COG tiles from the AWS bucket `copernicus-dem-90m`.
- GLO-90 is a 3-arc-second Digital Surface Model (DSM), approximately 90 m sampling; it is not a bare-earth DTM and may contain vegetation/building surface influence.
- Each existing 2 km chunk receives a 26 × 26 grid of integer-metre samples. `-32768` is explicit no-data.
- The runtime builds a subdivided terrain mesh, interpolates player ground height and aligns roads, building bases, NPCs, vehicles, mission markers, route lines and estimated building doors.
- Tiles unavailable over ocean or points outside the 2017 reference boundary remain no-data. Copernicus GLO-90 does not provide Aral seabed bathymetry; do not invent those heights.
- The terrain workflow validates that every chunk has a complete grid before it commits the new dataset. The manifest reports source, valid sample count and missing source tiles.
- Source registry: https://registry.opendata.aws/copernicus-dem/; GLO-90 is available under the Copernicus free/open licence.
