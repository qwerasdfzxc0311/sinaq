# SINNAQ — next implementation tasks

## Current verified state
- Working branch: `realistic-nukus-world-foundation`; PR #1 remains open and draft. Main remains unchanged.
- Real OSM-derived Karakalpakstan regional data is committed under `data/world/`: 10,632 2 km chunks (~72.1 MB) and a ready manifest.
- Manifest chunk-fragment counts: 61,784 road records, 169,339 building records, 11,514 waterway records and 7,309 place/POI records. Counts are clipped per-chunk records, not deduplicated source-object totals.
- Source provenance records the Geofabrik PBF checksum, geoBoundaries boundary ID/year/licence and boundary checksum.
- Regional game startup prefers these real chunks. Geometry is streamed near the player and merged per chunk to reduce draw calls. NPCs, parked cars, road-following traffic, generated interiors and mission markers have initial geographic anchor integration.
- The game has not yet been browser-tested or profiled on the target Android phone. A successful CI check only verifies syntax and the GeoJSON builder regression fixture.

## Priority sequence
1. Verify actual regional chunk loading in a browser and on Samsung S22 Ultra; measure FPS, memory, load time and chunk transitions. Fix any geometry/streaming errors.
2. Build a connected road graph and A* route planner for region-wide GPS; the searchable POI index and straight-line waypoint are now implemented.
3. Add Copernicus DEM elevation tiles and align terrain, water and road elevations; replace the flat provisional regional ground.
4. Build a connected road graph with junctions, lane direction, pathfinding, collision, traffic lights, parking and garages.
5. Improve NPC navigation, road crossing, schedules, crowd density, shops and working economy.
6. Replace centroid entry points with building-edge doors; handle courtyards/holes and create building-type-aware generated interiors.
7. Expand region-spanning mission chains, GPS route guidance and location-specific events.
8. Add save/load, improved vehicle physics, cinematic sequence, audio and mobile performance profiles.
9. Keep PR #1 separate until reviewed and explicitly approved; do not merge automatically.

## Accuracy and licensing limits
OSM coverage is community-maintained and can omit rural buildings/roads. Building heights may be approximated when tags are absent. The geoBoundaries boundary represents 2017 and is not a cadastral/legal survey. Interiors are generated rather than surveyed. Current road-following vehicles are not a full traffic simulator. The regional ground is flat until DEM terrain is added. Preserve © OpenStreetMap contributors attribution and ODbL 1.0 obligations.
