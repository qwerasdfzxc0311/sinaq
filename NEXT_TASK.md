# SINNAQ — next implementation tasks

## Current verified state
- Working branch: realistic-nukus-world-foundation. Main remains unchanged; PR #1 is still the review boundary.
- The regional chunk builder, chunk streamer and geographic anchor APIs are implemented.
- NPCs, parked cars, traffic, generated enterable interiors and mission targets now have code paths that bind to imported OSM building/road/place coordinates.
- The actual regional data has not yet been generated. data/world/manifest.json remains pending, so the current running game still falls back to the limited Nukus demo until source data is built and committed.
- GitHub Actions has a manual regional-data build workflow on this branch. GitHub manual workflow dispatch generally requires the workflow to exist on the default branch; do not merge the draft PR without explicit approval.

## Priority sequence
1. Review PR #1, then after explicit approval make the manual world-data workflow available on the default branch and run it. It downloads the Geofabrik Uzbekistan PBF and pinned geoBoundaries ADM1 boundary, clips the OSM features and commits 2 km chunks.
2. Review the generated manifest, feature counts, rural coverage, chunk sizes, OSM attribution and ODbL compliance. Keep manifest pending if validation fails.
3. Add Copernicus DEM terrain chunks and align terrain, water and road elevations to the same coordinate system.
4. Replace centroid entry anchors with robust building-edge door placement; improve footprint triangulation, courtyards and generated interior layouts by building type.
5. Build a connected road graph with junctions, lane direction, vehicle collision/physics, traffic lights, parking and garages.
6. Improve NPC navigation, pedestrian road crossings, schedules, crowd density, shops and economy.
7. Expand mission branching and bind quest chains to region/town POIs; add GPS routing and a world map.
8. Expand fictional police/wanted systems, save/load, cinematic sequence and audio.
9. Test browser runtime and Android Chrome/Samsung S22 Ultra; profile memory/FPS and do not mark complete without runtime evidence.

## Current limitations
No actual PBF-derived chunk assets are committed; the map is not yet all of Karakalpakstan. The boundary source represents 2017. OSM may omit buildings/roads. Entry points are centroid approximations. Interiors are generated. Road-following traffic is a first pass and not a road-network simulator. Desktop and Android runtime tests remain unverified.
