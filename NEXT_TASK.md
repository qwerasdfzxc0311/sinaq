# SINNAQ — next implementation tasks

## Current verified state
- Working branch: `realistic-nukus-world-foundation`; main remains unchanged and PR #1 remains draft.
- A source-backed Karakalpakstan OSM dataset is committed under `data/world`. The current manifest and provenance files are authoritative for counts, source checksums and licences.
- Nearby 2 km chunks stream into the Three.js scene; distant chunks are disposed.
- Player collision and approximate perimeter entry points use imported building footprints. Interior layouts are generated.
- NPCs, merchants, parked vehicles, ambient road-segment traffic, destination search and mission markers bind to imported building/road/POI coordinates.
- The next data rebuild is adding polygonal POIs, multilingual aliases and sharded chunk directories; verify its run and resulting manifest before treating that expanded dataset as current.

## Priority sequence
1. Finish the current regional build run, confirm its rebase/push succeeded, then verify manifest counts, chunk count, total bytes, place index, source checksums and all chunk URLs.
2. Run the browser game from an HTTPS/localhost server; test Nukus loading, chunk streaming, collision, building entry/exit, NPC interaction, vehicle enter/drive/exit and destination search. Fix runtime errors before expanding features.
3. Add Copernicus DEM elevation tiles for the full region, align water/roads/buildings and create terrain LOD.
4. Build a connected road graph from OSM ways with intersection splitting, turn restrictions where available and A*/Dijkstra route planning.
5. Upgrade vehicle control with road-aware steering, collision response, traffic lane offsets, junction behavior, parking and garages.
6. Improve NPC pedestrian paths, road crossings, schedules, crowd LOD, POI/service behavior and working shop/economy.
7. Improve building footprint triangulation, polygon holes/courtyards, tagged building-specific generated interior layouts and better door anchors.
8. Expand branching missions across settlements and landmarks, GPS routing, save/load and mission persistence.
9. Complete fictional police/wanted behavior, cinematic intro, animation, audio and mobile performance profiling.
10. Test Android Chrome/Samsung S22 Ultra. Do not mark a feature complete until it has actual runtime evidence.

## Current limitations
The OSM dataset is not a cadastral survey and may have rural coverage gaps. The boundary source represents 2017. Building entry positions are approximations; interiors are generated. Traffic follows individual road segments rather than a connected graph. Terrain DEM, full vehicle physics, economy/save systems and browser/Android runtime QA remain open.
