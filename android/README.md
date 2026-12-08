# SINNAQ — native Android game

The installable target is a native Kotlin Android game using OpenGL ES. It does not load the browser prototype in a WebView and does not require a web server or CDN at runtime.

## Build the complete offline APK

Requirements: JDK 17, Android SDK platform 35, Android build-tools 35.0.0, Gradle 8.9, Python 3.12.

Run from the repository root:

1. python scripts/build-native-admin-boundaries.py
2. python scripts/build_native_world_bundle.py
3. cd android
4. gradle :app:testDebugUnitTest :app:assembleDebug

The first script fetches pinned geoBoundaries ADM1/ADM2 source files, verifies their SHA-256 hashes, selects the 2020 ADM2 polygons inside the Karakalpakstan parent, then supplements missing Bozatau and Taxiatosh boundaries from current OpenStreetMap administrative relations. It requires 17 units (16 districts plus Nukus city) and writes source/license provenance. The second script validates every regional chunk against the manifest, feature totals, coordinate extent and DEM grid, then creates the compressed offline ZIP archive and SHA-256 sidecar in Android assets.

GitHub Actions runs the same preparation, JVM tests, APK build and Android emulator smoke tests. The installable debug APK is uploaded as the SINNAQ-native-debug-apk artifact.

APK output: app/build/outputs/apk/debug/app-debug.apk

Debug builds are for installation/testing; a Play Store release requires a separately configured signing key.

## Current native game foundation

- Native landscape Android Activity and OpenGL ES 3 rendering context.
- Full offline regional world source: 13,566 2 km chunks, 61,784 roads, 169,340 building footprints, 11,514 waterways, 4,830 water areas and 12,964 place features.
- ZIP-backed world storage with SHA-256 verification, random-access chunk reads and player-nearby chunk selection. The renderer reloads its nearby chunk set as the player travels.
- Copernicus DEM GLO-90 DSM terrain samples, OSM roads/building shells/water features and OSM place records.
- 17 administrative units (16 districts plus Nukus city) from geoBoundaries ADM2 2020 and current OSM supplements for Bozatau and Taxiatosh; current-district HUD label and local terrain-draped boundary lines.
- Third-person player movement, jump, sprint, touch joystick and camera drag.
- Polygon-aware building collision using a spatial hash; concave roof/water polygon triangulation.
- Native A* road routing, GPS route line and HUD minimap.
- Drivable vehicle foundation, pedestrian/hostile NPC foundations, melee combat and health state.
- Native mission catalog: 10 chapters, 30 mission steps and player choices/story flags.
- Local save state for player, mission progress, vehicle, camera and story flags.

## Geography and source limitations

- OSM data is © OpenStreetMap contributors and licensed under ODbL 1.0. Attribution and share-alike obligations must be preserved.
- Elevation uses Copernicus DEM GLO-90 DSM, not a bare-earth survey. No Aral seabed bathymetry is included; do not fabricate underwater terrain.
- District boundaries use geoBoundaries Uzbekistan ADM2 (2020; upstream OCHA ROCCA, CC BY 3.0 IGO) plus current OpenStreetMap administrative relations for Bozatau and Taxiatosh (ODbL 1.0). They are reference boundaries, not a 2026 cadastral/legal survey. Source and license metadata are packaged with the app.
- OSM coverage of remote desert/village tracks may be incomplete. Missing roads/buildings must not be invented as surveyed facts.

## Not release-ready yet

This is a native playable foundation, not a finished GTA-scale production game. OSM building footprints are extruded shells, not photorealistic architecture. NPC routines and dialogue remain limited; vehicle handling is not full tyre/suspension simulation; combat is an early melee foundation. Full interiors, ranged combat, police/faction systems, cinematic intro/cutscenes, voice/audio, advanced NPC schedules, high-detail character/vehicle assets, graphics presets and sustained thermal/FPS profiling remain open work.

Chunk parsing and geometry upload still need profiling during long-distance travel; a chunk transition may cause a frame-time spike. Android emulator tests are not a substitute for a physical Samsung device test. Do not mark the device QA complete until installation, offline boot, touch controls, save persistence, memory, FPS and thermal behavior are tested on the actual phone.
