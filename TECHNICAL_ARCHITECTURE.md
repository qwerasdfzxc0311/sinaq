# SINNAQ technical architecture — current foundation

## Runtime
- Browser ES modules; Three.js 0.160.0 loaded from unpkg import map.
- Core owns WebGLRenderer, scene, camera, lights, clock and frame loop.
- WorldEngine owns terrain surface, city group, OSM data fetch, procedural fallback, season/weather effects.
- CharacterEngine owns player mesh, keyboard input, camera orbit/follow and jump/movement.
- MobileController maps pointer events to CharacterEngine movement state.
- NPCWorld owns simple ambient pedestrian loops.
- MissionEngine owns sequential objectives and marker interaction.
- game.js composes modules, UI state, clock, weather, mission interaction.

## Coordinate system
Nókis origin = 42.4619°N, 59.6166°E. Local X approximates east-west meters using cos(latitude); local Z approximates north-south meters. Current OSM query bbox is intentionally limited to a small central Nókis area. It is not the whole Karakalpakstan map.

## Data sources
- OpenStreetMap Overpass API for road/building ways. OSM ODbL attribution is required.
- Open-Meteo current forecast API for live weather. It requires network access and has non-commercial free-use terms; verify terms before commercial release.
- Procedural geometry is a temporary fallback and must not be mistaken for surveyed data.

## Next architecture gates
1. Add GeoJSON polygon parsing and proper road widths/road surfaces.
2. Import licensed DEM elevation and create chunked terrain.
3. Stream geographic regions by spatial chunks; dispose geometry/materials on unload.
4. Replace procedural people with rigged glTF assets and AnimationMixer.
5. Add collision/navigation, vehicles, mission persistence, audio/cinematics.
6. Add automated unit checks and Playwright browser/device smoke tests before claiming stable.
