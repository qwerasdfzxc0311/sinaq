# SINNAQ — next implementation tasks

## Verified current state
- Branch: `realistic-nukus-world-foundation`; main remains unchanged; PR #1 is draft.
- Source-backed OSM regional map is committed. Manifest: `data/world/manifest.json`, status `ready`.
- Validated data: 13,566 chunks, 80,179,450 bytes, 61,784 road records, 169,340 building records, 11,514 waterways, 4,830 water-area records, 12,964 POI points and 7,662 named places. See `data/world/VALIDATION_REPORT.json`.
- Nearby chunks stream with flat ground and water surfaces. Building footprints render as shells; player collision and approximate perimeter entry points are active.
- NPCs/merchants, parked cars, road-segment traffic, POI destination search and mission targets bind to imported geographic coordinates.
- Latest quality checks passed after the startup syntax fix. Browser/Android runtime testing is still not verified.

## Priority sequence
1. Open and run the game from an HTTPS/localhost server. Verify WebGL, initial chunk loading, Nukus visuals, chunk transitions, collisions, building entry/exit, NPC dialogue, vehicle enter/drive/exit and POI destination search. Fix any runtime issues found.
2. Complete and validate the Copernicus GLO-90 terrain build. Inspect missing/no-data tiles, DSM artefacts and elevation ranges; then add separate Aral bathymetry and terrain LOD. Keep no-data explicit rather than fabricating seabed height.
3. Build a connected road graph from OSM ways: split intersections, snap shared nodes, preserve road class/direction and route with A*/Dijkstra.
4. Upgrade vehicle system with lane offsets, road-aware steering, junction behavior, vehicle-to-vehicle/building collision, traffic rules, parking and garages.
5. Improve NPC navigation along sidewalks/roads, crossings, schedules and crowd LOD; add item consumption, health/stamina, fuel use and vehicle repair on top of the now-working wallet/shop/inventory purchase loop.
6. Improve building triangulation, polygon holes/courtyards, building-type-specific generated rooms and real mapped door nodes where available.
7. Expand branching missions across all settlements and POIs; add route guidance, mission state persistence and save/load.
8. Add fictional police/wanted behavior, cinematic intro, character/vehicle animation, audio and accessibility.
9. Profile browser and Android performance, chunk memory and mobile controls; test on Samsung S22 Ultra. Do not mark features complete without runtime evidence.

## Accuracy limits
The map is based on OSM and a 2017 geoBoundaries reference polygon, not a cadastral survey or current legal border. OSM coverage may omit rural features. Copernicus GLO-90 terrain sampling pipeline is implemented; generated terrain must be confirmed in the manifest before considering it complete. GLO-90 is DSM data, and Aral seabed bathymetry remains unavailable. Interiors are generated. Building entry points are approximations. Traffic is segment-following rather than a full road-network simulator.
