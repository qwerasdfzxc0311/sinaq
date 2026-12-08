# SINNAQ — native Android development resume point

Last updated: 2026-12-08
Primary branch: `android-native-game`
Primary product: installable native Android APK (Kotlin + OpenGL ES 3), not HTML/WebView.
Browser/Three.js remains a separate reference branch: `realistic-nukus-world-foundation`.

## Confirmed native foundation
- 13,566 offline 2 km world chunks; 61,784 roads; 169,340 buildings; 11,514 waterways; 4,830 water areas; 12,964 place features; 7,662 named places.
- ZIP-backed world archive with SHA-256 validation, nearby chunk streaming and offline launch.
- 17 administrative units (16 districts + Nukus city) from pinned boundary source, local district HUD and boundary geometry.
- Native Kotlin Activity, OpenGL ES 3 renderer, touch joystick/camera, third-person movement, jump/sprint.
- Road graph/A* route, minimap, polygon-aware building collision, terrain, water and building geometry.
- Vehicle movement foundation, pedestrians, hostile NPCs, melee combat, player health.
- Ten story chapters and thirty mission steps with dialogue, branch choices and local save data.
- Android emulator smoke test validates the full world archive, loaded chunks, district boundaries and native surface.

## Verified APK evidence
- Native Actions run #14 (48029225174): SUCCESS, APK uploaded.
- Native Actions run #17 (48029557375): SUCCESS, APK uploaded. Artifact `SINNAQ-native-debug-apk`, 2,034,683-byte APK, SHA-256 `46150b12b979db41c62a0504f80fdd5e35159d6ce9b5bb329fbcfe896f1c3b47`, built from commit `57c5e2eaeac1f177b8e8c809d5d11a90ed54da2b`. ZIP inspection confirms this older APK includes only four Nukus chunks, not the full-region archive.
- Latest run #180 (`48042590033`) is running against the full-region/global-mission-index changes. Asset validation, boundary generation, full offline archive build, JVM unit tests and APK assembly passed; Android emulator smoke test is in progress. Do not call run #180 passed until emulator and artifact upload complete.
- Later combat fallback/damage cooldown commits are newer than run #180 and require the next native CI run.

## Changes in current session
1. Added a cached global offline POI index reader from `places-index.json` inside the world ZIP. This allows missions to target the full region rather than only POIs from the currently loaded Nukus chunks.
2. Added district metadata to mission POIs and assigned the 30-step story route across all 17 administrative units.
3. Optimized district lookup with polygon bounding boxes and smallest-containing-polygon selection so Nukus city is not confused with the surrounding district.
4. Added emulator assertions for 7,000+ global POIs and the first chapter's Nukus city target.
5. Added deterministic fallback hostile spawn placement so combat missions do not silently lose encounters when OSM road points are sparse.
6. Added a shared player damage cooldown so several nearby hostiles cannot drain health in the same frame.
7. Updated PR #2 description to match native product scope and current QA state. PR #2 remains open and unmerged. PR #3 (the temporary WebView validation PR) was closed; do not continue that WebView track.

## Immediate next actions
1. Check run #180 until emulator tests and APK artifact upload finish. Inspect failure logs if any.
2. Check the next native CI run for hostile spawn planner and damage cooldown changes.
3. Confirm global POI count and target district on emulator. Verify all 17 chapter districts are selected in the intended order and mission targets load their remote chunks.
4. Profile world chunk transition: current renderer reads/parses chunk JSON and rebuilds geometry synchronously on the GL thread. This may cause frame-time spikes; design a background parse/geometry queue with GL-thread-only buffer uploads.
5. Add NPC sidewalk/path graph, schedules, crowd LOD and non-hostile interactions.
6. Improve vehicle model, braking, collision response, road-aware steering, parking and garage persistence.
7. Add ranged combat, equipment/inventory, police/wanted/faction AI and encounter balancing.
8. Add building interior types, mapped entrances, doors and enter/exit transitions.
9. Add cinematic intro, mission cutscenes, audio and animation.
10. Add graphics presets, frame-time/RAM/thermal telemetry and sustained travel tests.
11. Install and test on physical Samsung Galaxy S22 Ultra: offline startup, controls, save/load, streaming, FPS, memory and thermal stability.

## Release gates
- Debug APK build succeeds on latest commit.
- Emulator test passes with zero missing world chunks and 17 boundaries.
- APK artifact is uploaded and checksum recorded.
- Physical Samsung device test passes.
- OSM ODbL and boundary CC BY 4.0 attribution remain packaged.
- No claim of production-ready or GTA 6 equivalence until those requirements and remaining game systems are complete.

## Accuracy constraints
OSM coverage is not guaranteed complete. District polygons are reference boundaries, not a 2026 cadastral/legal survey. Copernicus GLO-90 is a DSM, not bare-earth survey. No Aral seabed bathymetry exists; never fabricate seabed elevation. Missing villages, roads, buildings or interiors must not be represented as verified real-world data.
