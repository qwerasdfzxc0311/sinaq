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

## Android packaging foundation — 2026-12-08

- Added native Android Gradle project under `android/app`, with package `uz.sinnaq.game`, debug package suffix `.debug`, min SDK 26, compile/target SDK 35 and Java 17.
- Added Android WebView host using AndroidX WebViewAssetLoader at a secure local HTTPS origin. JavaScript, DOM storage and hardware-accelerated rendering are enabled; file access and mixed content are disabled.
- Added pinned Three.js dependency `three@0.160.0`; Android assets are prepared from the existing game modules and `data/world` folder. Import map is changed to a local vendor module and Google Fonts are removed from the packaged copy.
- Added offline asset package checks and GitHub Actions workflow `.github/workflows/android-apk.yml`. Workflow prepares the assets, runs existing logic checks, builds `:app:assembleDebug`, verifies APK output and uploads the debug APK artifact.
- Regional manifest currently has 13,566 chunk records. All chunk JSON and place index are included in the asset copy; this makes APK size/build duration a key verification point.
- Build run `48031272947` (#4) was still in progress at the time of this update. Do not mark APK built until the workflow finishes, artifact exists and is downloadable.
- This is the native Android packaging foundation, not yet a device-tested release. Samsung device installation, WebGL rendering, touch controls, memory/FPS, offline boot and save persistence remain to be verified.
