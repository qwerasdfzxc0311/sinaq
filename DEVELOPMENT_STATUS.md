# SINNAQ Development Status

Last updated: 2026-12-08
Repository: https://github.com/qwerasdfzxc0311/sinaq
Active branch: realistic-nukus-world-foundation
Default branch: main (leave unchanged during feature work)

## Current scope
Continue the existing Karakalpakstan open-world game in this repository. Do not replace it with a mockup or unrelated prototype. Preserve real OSM geography, district/village coverage, streamed world chunks, and the existing Three.js module architecture.

## Repository audit baseline
The active branch contains a Three.js 0.160.0 ES-module game. The regional manifest reports 61,784 road records, 169,340 building records, 11,514 waterways, 4,830 water areas, and 12,964 place records. Data is divided into 2 km chunks. OSM-derived data is attributed under ODbL; provenance records the Geofabrik extract, geoBoundaries ADM1 (2017), and Copernicus DEM GLO-90 DSM. Aral seabed bathymetry is not included and must not be fabricated.

Existing modules include regional streaming, character movement, NPC spawning/dialogue, vehicles, road routing, four-step mission skeleton, procedural interiors, basic police pursuit, economy, vitals, local save/load, weather, minimap and mobile controls. These are foundations, not evidence of a complete production game. Combat, cinematic/audio, full 10-chapter branching story, advanced NPC schedules, realistic vehicle physics, district-specific authored content, and real-device QA remain incomplete.

## Changes made in this session
- Added `js/terrain-height.js` to convert DEM metre samples into PlaneGeometry local-Z offsets. With the existing `rotation.x = -Math.PI / 2`, positive local Z maps to positive world Y.
- Updated `js/regional-world-stream.js` to use the helper instead of negating every valid DEM elevation.
- Added `scripts/test-terrain-height.mjs` covering positive elevation, negative elevation, no-data and invalid samples.
- Added the new regression test to `npm run check` in `package.json`.

## Commits on the active branch
- `a9262bbe2ba1dd16568e8af799db176c2bd26a49` — add terrain height conversion helper
- `a2881ed5091fb521e0f12caca02751ad3b33b35a` — add terrain orientation regression test
- `d96c18db6504453046827f1a7184a7ce2144820c` — correct DEM terrain height orientation
- `7769d24951efb5a85d8e0ec9a88546c4a3c83125` — include terrain test in project checks

## Verification status
- GitHub Actions run 48026674351 (run #350, “SINNAQ quality checks”) was observed in progress after the package.json update.
- Do not mark CI as passed until its final conclusion is fetched.
- `npm run check` has not been run in a local runtime in this session.
- No browser or Samsung Android real-device test has been performed.
- DEM row/column orientation against the terrain-generation pipeline still needs confirmation. The height sign correction is committed, but visual terrain validation remains open.

## Next tasks
1. Fetch the final status and logs for GitHub Actions run 48026674351. Fix failures before adding more systems.
2. Inspect the DEM generation workflow and confirm row/column order, chunk ID mapping and interpolation agree with the render mesh.
3. Add regression coverage for chunk lifecycle, terrain sampling, collision, and streaming boundaries.
4. Profile chunk geometry/memory and reduce mobile rendering cost without dropping geographic fidelity.
5. Improve vehicle physics and road-following traffic, then add pedestrian pathing and NPC state machines.
6. Replace the four-step mission skeleton with the agreed 10-chapter original story and branching mission state.
7. Build dedicated combat, cinematic and audio systems; integrate them into touch and keyboard controls.
8. Add district/village content coverage checks, save migration, graphics settings, browser smoke tests, and Android device tests.

## Session discipline
Each session must compare the active branch HEAD with this file, inspect the current GitHub Actions result, and continue from the first unfinished task. Record exact changed files, commit SHAs, CI outcome, device-test status, and remaining blockers. Never claim a test passed unless it was actually run and its result was checked.


## Follow-up engineering — 2026-12-08

### Road routing changes
- Replaced the A* open-set full scan in `js/road-navigation.js` with a binary min-heap priority queue.
- Added a connected 30×30 road-grid regression fixture in `scripts/test-road-navigation.mjs`. The first fixture incorrectly represented each road as a two-point line, so intersections were not graph nodes; CI exposed the bad fixture. The fixture was corrected to include explicit intersection vertices.
- Updated `js/game.js` to rebuild the road graph only when `regional.anchorVersion` changes, rather than rebuilding it on every periodic route refresh.

### Commits
- `a8db07722a934777e1d977268b897c6b60ceee2c` — heap-based A* routing
- `872afb59b3ef267b94e882598546f4b01dc340df` — large road graph regression test (initial fixture failed)
- `cd3d77f99350f4575f9289b13ab9448772415f40` — cache route graph by regional anchor version
- `1e6850ad20d976f5e2b4ca787f90f9fede491b1f` — correct connected grid fixture

### CI verification
- Run `48026867475` (#356) failed because the initial synthetic road-grid fixture omitted intermediate intersection vertices; the assertion expected 900 graph nodes from only line endpoints. This was a test-fixture error, not a production-code failure.
- Run `48026993382` (#360, SINNAQ quality checks) completed successfully after the fixture correction. Its `npm run check` step passed, including road navigation and terrain regression tests.
- No browser or Android device QA has been performed.

### Current resume point
Next: inspect the DEM generation pipeline for row/column orientation; then add regression tests for regional chunk load/unload boundaries, elevation interpolation and building collision. Keep PR #1 in draft; do not merge it as part of this work.


## Geography coverage audit note — 2026-12-08

- `js/regions.js` currently contains 17 named region/landscape labels and priorities only. It does not contain district polygons, boundary geometry, or district-to-village membership. It must not be presented as a complete administrative map.
- `data/world/places-index.json` contains 7,662 named OSM places/POIs with coordinates and available name variants. The regional manifest separately reports 12,964 place feature records, including unnamed/place-kind records.
- Next geography task: obtain and validate authoritative ADM2 district boundary polygons and village/settlement points, preserve source/license/provenance, and render/select districts without inventing coordinates or assuming that OSM administrative coverage is complete.
- GitHub Actions run #362 (`48027125929`) on this status update completed successfully.


# Native Android product track — 2026-12-08

## Product decision
The user's explicit delivery target is an installable Android game, not a browser-only HTML game. The Three.js web prototype remains a reference implementation. The primary product track is the native Kotlin Android application in `android/`; it uses an Android Activity and OpenGL ES renderer, not a WebView. Do not describe the web page as the final game.

## Native branch
- Repository: `qwerasdfzxc0311/sinaq`
- Native work branch: `android-native-game`
- Base commit: `22ac67fccc7a3a0750644c922a596632955b4007`
- Existing web prototype branch remains separate: `realistic-nukus-world-foundation`
- Keep `main` unchanged; keep PR #1 (web prototype) Draft.

## Native Android files added
- `android/settings.gradle.kts`, `android/build.gradle.kts`, `android/gradle.properties`
- `android/app/build.gradle.kts`, `android/app/src/main/AndroidManifest.xml`
- `MainActivity.kt`: native landscape Android Activity + GLSurfaceView.
- `GameRenderer.kt`: third-person OpenGL ES world renderer, terrain, OSM roads/building extrusions/waterways, player, vehicle and NPC placeholders.
- `GameInput.kt`, `HudOverlay.kt`: touch joystick, camera drag, jump, sprint, interaction and native HUD.
- `WorldProjection.kt`, `PlayerMotion.kt`, `RoadGraph.kt`: coordinate projection, movement and A* road routing.
- JVM tests for world projection, movement and connected/disconnected road routes.
- Four OSM chunk JSON assets around Nukus, plus OSM/ODbL and Copernicus attribution.
- `scripts/test-native-world-assets.mjs`: checks bundled chunk structure, coordinate ranges, terrain grid shape and attribution.
- `.github/workflows/android-native.yml`: native unit tests, APK assembly and artifact upload.

## Bundled first region
The Android app currently bundles four real 2 km Nukus chunks:
- `chunk--1_0.json`
- `chunk--1_-1.json`
- `chunk-0_0.json`
- `chunk-0_-1.json`

Combined records: 3,068 roads, 10,697 buildings, 143 waterways and 3,759 places. Four terrain grids provide 2,704 Copernicus DEM samples. The complete regional dataset remains in the web/reference data directory; native streaming across all districts is not yet ported.

## Native implementation status
Implemented as an early native vertical slice:
- Native Android Activity, landscape full-screen mode, OpenGL ES context.
- GPU VBO upload for static terrain/road/building/water geometry.
- Real Nukus OSM chunk assets and basic DEM terrain interpolation.
- Third-person player movement, jump, sprint and building AABB collision.
- Basic vehicle enter/drive/exit state with collision bounds.
- NPC visual placeholders spawned near sampled OSM place records.
- Native A* road graph, 3D GPS route line and HUD minimap.
- Three starter objective markers.

Not yet production-ready: photorealistic art/characters, robust vehicle physics, full NPC schedules/dialogue/AI, full building interiors, combat, police pursuit, complete 10-chapter story, save system, sound/cinematics, district boundary polygons and full-world chunk streaming. Terrain DEM row/column orientation still needs visual QA against a trusted map. The app has not yet been tested on the user's physical Samsung Android device.

## CI history
- First Android workflow run #6 (`48028864456`) failed before Gradle because setup-android attempted to install the removed SDK package `tools`. This was a CI setup issue; Gradle did not run.
- Workflow was corrected to install explicit SDK packages: `platform-tools`, `platforms;android-35`, and `build-tools;35.0.0`.
- Run #8 (`48029013617`) — SUCCESS: Android unit tests, APK assembly and artifact upload completed. Artifact `SINNAQ-native-debug-apk`, about 2.0 MB, was produced from commit `d8a0432193b7a630e5c03d2cf84c556b39fa44ac`.
- Run #14 (`48029225174`) — SUCCESS: includes Node validation of all four bundled world chunks, Android JVM tests, APK assembly and artifact upload. This run includes the native map asset validation and building collision update.
- Run #17 (`48029557375`) — at last check, native Gradle tests/build still in progress. It includes the native A* road graph and its tests.
- Later commits adding the route line/minimap and VBO performance path have not yet received a confirmed CI result. Do not mark them passed until a new run completes.

## Immediate next tasks
1. Fetch final status of run #17 and inspect Gradle logs; fix any compile/test failure.
2. Verify a fresh CI run for route integration, HUD minimap and VBO changes.
3. Retrieve the newest successful APK artifact and keep it associated with its exact commit SHA.
4. Improve player collision (polygon-aware), road-aligned vehicle steering/braking, pedestrian pathing and interaction.
5. Port native district/village chunk streaming, using verified boundaries and source provenance.
6. Add native save/load, mission state, combat, interiors, audio/cinematics and graphics/performance settings.
7. Run emulator smoke tests, then physical Samsung device install, touch, FPS, thermal and memory tests. Do not claim device QA before performed.

## Session handoff rule
On every new chat: read this native section and the Notion project log; inspect current `android-native-game` HEAD and latest Android Actions run; continue from the first unfinished task. Work through code, tests, fixes and next tasks without waiting for user confirmation. Update this file and the same Notion page after each meaningful stage. Never claim completion or a passing test without evidence.


## Native gameplay and full-region offline bundle — 2026-12-08

### Full offline world data
- The native renderer already supports `WorldDataStore`, `WorldChunkIndex`, nearby 2 km chunk selection, and streaming when the player moves more than 700 m.
- The source manifest contains 13,566 chunks across approximately 564 km × 564 km, with 61,784 roads, 169,340 buildings, 11,514 waterways, 4,830 water areas and 12,964 places.
- Added `scripts/build_native_world_bundle.py`: validates all manifest chunk paths, packages all chunks into `android/app/src/main/assets/world/world-data.zip`, copies the manifest, and writes a SHA-256 sidecar and bundle info. The ZIP is generated in CI, not committed as a huge binary.
- Android workflow now runs the Python bundle step before Gradle build. It also enables KVM for emulator tests after the first emulator attempt failed because software CPU emulation was disabled.

### Native game systems added
- Native road graph A*, 3D GPS route and HUD minimap; static geometry is uploaded to GPU VBOs.
- Player movement, sprint, jump, polygon-aware building collision and vehicle collision.
- NPC wandering near OSM POIs, simple context dialogue and hostile NPC AI.
- Melee combat hit cone, range, cooldown, enemy health and player health.
- Vehicle acceleration, braking, reverse, speed-sensitive steering, drag and persistent vehicle position/speed.
- Versioned save system: player position, camera, mission progress, health, vehicle state, active mission POI, campaign completion and story branch flags; 15-second autosave plus manual save control.
- Ten-chapter native mission catalog with 30 steps, OSM POI-based destinations and two-option branches at selected story beats.
- Polygon collision, road graph, vehicle dynamics, combat, mission catalog and save data have JVM regression tests.

### Mission streaming consistency
- Active mission POI identity and coordinates are saved so a restart does not silently move the active destination.
- Streaming keeps the active mission destination chunk loaded alongside the player’s nearby chunks; visited POI IDs survive chunk reloads.

### CI and emulator verification
- Run #40 (`48031325987`) completed native Node data validation, Gradle JVM tests and APK assembly successfully. Its emulator smoke step did not boot because the action disabled Linux hardware acceleration and the runner reported software CPU emulation was unsupported. This was an emulator-runner configuration failure, not an app test failure.
- Workflow was changed to `disable-linux-hardware-acceleration: false` to use KVM.
- A full-region bundle build step was added after run #40. Its result is not yet confirmed.
- Latest native code includes mission, combat, vehicle dynamics, full-region bundle, stable POI target and campaign save changes. It needs a fresh completed Android Actions run before being marked verified.
- Physical Samsung device install/FPS/thermal/memory QA remains outstanding.

### Next actions
1. Ensure the latest Android Actions run executes on the current branch; inspect Python bundle output, Gradle tests, APK size and emulator boot.
2. If KVM emulator boots, run instrumentation tests verifying Activity launch, offline map asset and full 13,566-chunk index load. If hosted runner cannot boot, preserve the failure evidence and keep physical-device QA as a separate required gate.
3. Retrieve the newest successful APK artifact and bind it to its exact commit SHA.
4. Continue improving the 10-chapter missions with full dialogue, branching consequences, cutscenes and audio; current catalog is a functional mission foundation, not a finished story.
5. Add district boundary polygons and verified village-to-district relationships; the current OSM/DEM chunk grid is not an administrative boundary dataset.
6. Continue vehicle, NPC and combat QA, then add full interior, economy, garage, police and graphics settings.

### Current branch discipline
Keep `android-native-game` as the native product branch, keep `main` unchanged, and keep PR #2 Draft until the APK, runtime and device checks are reviewed. Read this file and the Notion page at every new chat; continue without waiting for confirmation, but never claim a failed or unrun test passed.


## Native Android continuation — 2026-12-08

### Product target

The installable product is the Kotlin + OpenGL ES Android game on branch `android-native-game`, not the HTML/Three.js browser prototype. PR #2 remains open and unmerged. Keep `main` unchanged until the native APK and device tests are reviewed.

### Full-region offline data

- World manifest: 13,566 chunks, each nominally 2 km; 61,784 roads, 169,340 building footprints, 11,514 waterways, 4,830 water areas and 12,964 place features.
- Canonical build script: `scripts/build_native_world_bundle.py`. It validates every chunk file, feature arrays, coordinate bounds, DEM dimensions/sample counts and manifest totals; builds a DEFLATE ZIP archive; verifies ZIP CRCs; writes manifest and SHA-256 metadata into Android assets.
- Runtime: `WorldDataStore.kt` copies the packaged archive to private app storage, verifies SHA-256, opens it with ZipFile and reads selected chunk entries by path.
- `WorldChunkIndex.kt` selects chunks by player-to-bounds distance. `GameRenderer.kt` initially loads nearby chunks and refreshes the set after the player travels about 700 m. Old world VBOs are deleted before re-upload.
- Current limitation: parsing and GPU buffer rebuild still happen on the GL thread during a regional reload. Profile frame-time spikes and move CPU parsing to a worker queue before treating streaming as production-ready.

### Districts and map layers

- `scripts/build-native-admin-boundaries.py` downloads pinned geoBoundaries ADM1/ADM2 files, verifies LFS SHA-256 and selects ADM2 polygons by spatial containment within the Karakalpakstan ADM1 polygon.
- ADM2 data is from 2020, upstream OCHA ROCCA, CC BY 3.0 IGO. ADM1 parent reference is from 2017, OpenStreetMap/Wambacher, ODbL 1.0. Attribution and source metadata are packaged; parent ADM1 geometry is not redistributed.
- `DistrictBoundaryStore.kt` and `DistrictBoundaryIndex.kt` parse polygons and resolve the player's current district. Local district boundary lines are draped over loaded DEM terrain and shown in the native HUD.
- First ADM2 selection attempt failed because the GeoJSON did not expose the assumed ADM1_ID/ADM1_NAME properties. The pipeline was changed to spatially test district polygon vertices against the pinned Karakalpakstan parent polygon. This corrected method is awaiting the next CI run; do not claim district coverage passed until it finishes and the feature count/names are inspected.

### Geometry and collision improvements

- `BuildingSpatialIndex.kt` replaces a full scan of every building footprint on each movement collision query with a 64 m spatial hash.
- `PolygonTriangulator.kt` uses ear clipping for concave building roofs and OSM water-area surfaces.
- Native renderer now includes water-area polygons; road ribbons and waterways use DEM elevation rather than a fixed world Y.
- Active mission POI identity is retained across nearby-chunk reloads; the POI cache is cleared and rebuilt without duplicating old chunk entries.
- Chunk telemetry reports available, successfully loaded and failed chunks. Emulator smoke tests require the full manifest, at least four nearby chunks, zero skipped chunks and all 17 current administrative units.

### Added tests

- `WorldChunkIndexTest.kt`: bounds-distance selection, nearest ordering, radius and chunk budget.
- `BuildingSpatialIndexTest.kt`: cross-cell collisions, deduplication, distant candidate filtering and invalid geometry.
- `PolygonTriangulatorTest.kt`: concave polygon area preservation, clockwise/counter-clockwise rings, collinear points and invalid geometry.
- `DistrictBoundaryIndexTest.kt`: point-in-polygon, edge handling, disjoint polygons and invalid coordinates.
- `GameLaunchTest.kt`: native offline launch, full regional chunk archive and district layer availability.

### CI status at this checkpoint

- Earlier native APK/JVM runs #14 and #17 passed, but they predate full-region archive and district-boundary integration.
- Run #137 failed because the initial district filter returned zero features; run #138 failed for the same filter version.
- Runs #139–#141 were cancelled by newer pushes before the full test suite.
- Run #142 (`48035508419`) is queued for commit `9f39d3ed244ce68f609c3cb21f489821be722345`, which includes the spatial ADM2 filter correction. Its result is pending.
- No current APK artifact is verified for this full-region/district build. Emulator and physical Samsung device QA remain pending.

### Next actions

1. Verify run #142: district download, selected district count/names, full chunk archive checksum/count, JVM tests, APK build, emulator smoke test and uploaded artifact.
2. Fix any failure before marking the relevant stage complete.
3. Add a district-name coverage report against the expected 16 district names; resolve spelling aliases from source metadata rather than inventing labels.
4. Move regional chunk JSON parsing and mesh preparation off the GL thread; upload VBOs incrementally on the GL thread.
5. Add village/settlement labels and POI filters, then extend the world map with Ustyurt and Aral shoreline context using source-backed geometry.
6. Continue vehicle physics, pedestrian schedules, ranged combat, interiors, cinematic/audio, graphics settings and device performance profiling.


### District coverage correction — 2026-12-08

The geoBoundaries 2020 ADM2 dataset returned 15 polygons. It included two Nukus records but did not contain the current Bozatau and Taxiatosh district polygons. The first label check also compared source spellings rather than canonical display names; aliases and area-based separation of Nukus city vs Nukus district are now used.

The boundary builder now supplements the 2020 ADM2 polygons with current OSM administrative relations for Bozatau and Taxiatosh, using Overpass with three fallback endpoints. The output must contain all 17 expected administrative units (16 districts plus Nukus city); the Android parser and emulator smoke test now require 17, not 14. OSM supplemental polygons are attributed under ODbL 1.0.

Run #142 (`48035508419`) failed in the world bundle coordinate validator because the earlier fixed latitude/longitude extent was too narrow for a valid water-area feature at latitude 46.001246. The canonical bundle builder was changed to derive coordinate bounds from the actual chunk manifest with a 2 km margin. This corrected version has not yet completed CI.

The next CI run must verify: (1) Overpass returns valid closed polygons for Bozatau and Taxiatosh; (2) exactly 17 expected district/city units are present; (3) all 13,566 world chunks validate and ZIP CRC passes; (4) JVM tests, APK build and Android emulator tests pass. If an OSM relation is missing or incomplete, do not fabricate a boundary; keep the build failing and locate a verified source.


### District source replaced with complete pinned dataset — 2026-12-08

The geoBoundaries/Overpass experiment was discarded. geoBoundaries 2020 contained only 15 Karakalpakstan polygons, and Overpass endpoints returned 502/400 errors in CI. No boundary is being fabricated.

A complete 17-feature level-3 GeoJSON asset is now committed directly at:
- `android/app/src/main/assets/world/karakalpakstan-admin2.geojson`
- `android/app/src/main/assets/world/ADMIN_BOUNDARY_PROVENANCE.json`

Source: `negeloT/uzbekistan_borders`, pinned commit `1df25e4df1ef582905bfb3f6e5c56a608953deb3`. The filtered region code is 1735 and contains 16 districts plus Nukus city, including Bo‘zatov and Taxiatosh. Canonical Uzbek Latin display labels are stored alongside original source names and OSM relation IDs. Dataset license: CC BY 4.0; underlying OSM data: ODbL 1.0. The full attribution is in Android assets.

`scripts/build-native-admin-boundaries.py` is now a deterministic offline validator; it does not contact geoBoundaries or Overpass during APK builds. It checks exactly 17 expected names, unique OSM IDs/codes, closed polygon rings, coordinate bounds, source commit, and attribution. `DistrictBoundaryStore` and `GameLaunchTest` both require all 17 units.

Run #150 failed because the old world-bundle coordinate envelope rejected a valid water-area point at 46.001246° latitude. Run #151 and #155 failed during the temporary geoBoundaries/Overpass network pipeline. Those network steps have been removed and the complete 17-feature asset is committed. Runs #152–#156 were cancelled by subsequent pushes. Run #157 (`48037473935`) is pending on the latest commit `c0e363ba4031e356c3e9f4402ea563a1be2ef25b`; final CI result is not yet known.

Next CI must confirm the offline boundary validator, full 13,566-chunk archive validation/CRC, JVM tests, APK build, emulator smoke tests and uploaded APK artifact. Physical Samsung device QA remains pending.


### Run #158 partial verification — 2026-12-08

GitHub Actions run #158 (`48037599023`) on commit `50f3829e09d8556014d1c37ab2c616b1367c1166` has passed the first three data-preparation stages:

- Existing native world asset checks: SUCCESS.
- Offline 17-unit Karakalpakstan boundary validator: SUCCESS.
- Full 13,566-chunk regional archive builder, manifest/feature/DEM checks and ZIP CRC: SUCCESS.

The first run of the offline boundary validator (#157) exposed a source-name whitespace mismatch in the Beruniy record (two spaces in upstream name_en). The validator now normalizes whitespace; run #158 passed.

Android SDK setup is currently in progress. Gradle/JVM tests, APK build, emulator smoke tests and artifact upload have not yet completed. Do not mark the native APK as verified until all remaining stages finish.


### Run #158 test result and correction — 2026-12-08

Run #158 passed the world asset validator, 17-unit district validator and full 13,566-chunk ZIP/CRC build. Gradle compilation completed, but the JVM suite reported 44 tests with one failure: `BuildingSpatialIndexTest.rejectsDistantBuildingsWithoutScanningWholeWorld`.

The production spatial hash was behaving as designed: broad-phase lookup returns a possible candidate from the same 64 m cell even when the exact footprint does not overlap; the narrow-phase collision test correctly rejects it. The test incorrectly expected an empty broad-phase list. It now expects one same-cell candidate and verifies that a far-away cell returns no candidates. This was a test expectation error, not a collision false-positive in the final block decision.

Also made the RoadGraph priority-queue poll explicitly null-safe to remove Kotlin nullable warnings. The correction is committed; next CI must rerun the complete JVM suite and continue to APK/emulator stages.


### Run #160 verification update — 2026-12-08

Run #160 (`48038077994`), commit `e6eb10155f0bda46501f157c777dfbb741778edf`:
- Real-world map asset validation: PASS.
- 17 administrative-unit boundary validation: PASS.
- 13,566-chunk offline world archive build and ZIP CRC: PASS.
- JVM unit tests: PASS.
- Native installable APK build: PASS.
- Android emulator smoke tests: IN PROGRESS.
- APK artifact upload: PENDING.

The APK build is real and installable, but the complete workflow is not green until emulator smoke tests and artifact upload finish successfully.
