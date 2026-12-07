# SINNAQ regional map data pipeline

## Source data

- Regional roads, building footprints, waterways and named place features: OpenStreetMap (OSM), downloaded as a Geofabrik Uzbekistan PBF at build time.
- Administrative boundary: geoBoundaries UZB ADM1, gbOpen snapshot `1c423398df24ddf6e730b116567d2181c9782778d0459c3f3b76ca2f9f12b6bc`. The source metadata identifies Karakalpakstan among 14 ADM1 units, boundary year 2017 and ODbL 1.0. The build job selects the feature by its name attributes and fails unless exactly one match exists.
- OSM database licence: ODbL 1.0. Preserve © OpenStreetMap contributors attribution and share-alike obligations. Keep the boundary snapshot and OSM source provenance recorded separately.

## Automated build

1. Open GitHub Actions in this repository.
2. Run **Build real Karakalpakstan world data** using `workflow_dispatch`.
3. The workflow downloads the Geofabrik Uzbekistan PBF and pinned geoBoundaries ADM1 snapshot, extracts the Karakalpakstan polygon, clips OSM, filters roads/buildings/waterways/places, and exports GeoJSON.
4. `scripts/build-world-data.mjs` clips line and building-footprint geometry into 2 km chunks. It keeps source coordinates in WGS84 (longitude, latitude) and stores local projected chunk bounds centred on Nukus.
5. The workflow validates that a non-empty ready manifest was produced, records source checksums/provenance, and commits the generated `data/world` chunks to this branch when the input option is enabled.

The job does not download private building interiors or invent missing rural features. OSM coverage gaps remain gaps. Building heights are approximate when source tags are absent; interior layouts remain generated game content, not surveyed real interiors.

## Runtime integration

`js/regional-world-stream.js` loads nearby chunks only when `manifest.json` has `status: ready`, and unloads distant chunks. The manifest intentionally remains `pending` until the workflow has actually completed and the generated source-backed data has been reviewed.

## Known data limitations

- The boundary is a 2017 administrative representation, not a legal cadastral survey; verify against an authoritative current source before treating it as an official border.
- OSM is community-maintained and may omit buildings, roads or rural tracks.
- The first renderer uses simplified road tubes and extruded building shells. It is not yet a navigable road graph or a full traffic-routing network.
- Polygon holes/courtyards, elevation/terrain, lane-level road topology and door positions require subsequent implementation.
