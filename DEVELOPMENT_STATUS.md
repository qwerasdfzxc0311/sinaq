# SINNAQ Development Status

Last updated: 2026-12-08
Repository: https://github.com/qwerasdfzxc0311/sinaq
Active branch: realistic-nukus-world-foundation
Default branch: main (leave unchanged during feature work)

## Current scope
Continue the existing Karakalpakstan open-world game in this repository. Do not replace it with a mockup or unrelated prototype. Preserve real OSM geography, district/village coverage, streamed world chunks, and the existing Three.js module architecture.

## Repository audit baseline
The active branch contains a Three.js 0.160.0 ES-module game. The regional manifest reports 61,784 road records, 169,340 building records, 11,514 waterways, 4,830 water areas, and 12,964 place records. Data is divided into 2 km chunks. OSM-derived data is attributed under ODbL; provenance records the Geofabrik extract, geoBoundaries ADM1 (2017), and Copernicus DEM GLO-90 DSM. Aral seabed bathymetry is not included and must not be fabricated.

Existing modules include regional streaming, character movement, NPC spawning/dialogue, vehicles, road routing, a 10-chapter campaign with 30 authored missions and branching choices, procedural interiors, basic police pursuit, economy, vitals, local save/load, weather, minimap and mobile controls. These are foundations, not evidence of a complete production game. Dedicated combat, cinematic/audio, advanced NPC schedules, realistic vehicle physics, district-specific authored content, and real-device QA remain incomplete.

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


## Android installable game clarification — 2026-12-08

The intended deliverable is an installable Android game package (APK), not a browser-only HTML deliverable. The current architecture keeps the Three.js gameplay code as bundled local assets inside a native Android Activity/WebView host. The APK itself is a native Android application package with launcher entry point, immersive mode, hardware-accelerated WebView and Android asset loading. This is the current packaging stage; a fully native 3D renderer is not yet implemented.

### Android pipeline audit
- `.github/workflows/android-apk.yml` prepares offline assets, runs JS regression tests, builds `:app:assembleDebug`, runs emulator instrumentation test `GameLaunchTest`, verifies APK output and uploads the APK artifact.
- `scripts/prepare-android-assets.mjs` copies JS/CSS and all `data/world` chunks, vendors Three.js 0.160.0 locally, and removes the Google Fonts network import.
- `GameLaunchTest.java` checks local manifest fetch, regional chunk index, local Three.js module revision, game canvas and WebGL context in an Android emulator.
- Android package config: application ID `uz.sinnaq.game` (debug suffix `.debug`), min SDK 26, target SDK 35, Java 17, Android Gradle Plugin 8.7.3, Gradle 8.9.

### Build failure / cancellation and workflow repair
- Android workflow run #4 (`48031272947`) completed asset preparation and all game logic tests, installed JDK and Gradle, but the APK build step was cancelled. APK verification, emulator test and artifact upload were skipped. Therefore no installable APK was produced by that run.
- The workflow had `cancel-in-progress: true`, which could cancel Gradle builds when a later push arrived. Changed it to `false` so ongoing APK builds are allowed to finish while code work continues. Also corrected the concurrency group expression to use the GitHub Actions ref expression.
- Workflow edit commit: `019ccf742da3e345759a254db92c356f2231b288`.
- This workflow edit did not return a new run ID in the GitHub connector; check Actions directly or the next triggered run before claiming a successful APK build.

### Android packaging risks to resolve
- The current asset-preparation script copies the entire `data/world` tree into the base APK, including 13,566 manifest chunk records. APK size, build time, install time and device storage need measured results. If the full world exceeds practical base APK limits, split the regional world into downloadable/offline region packs or Play Asset Delivery; do not silently omit chunks or fake offline coverage.
- The Android host is currently WebView-based. It can be installed as a native APK and run offline with packaged assets, but this does not mean the renderer is a native Android 3D engine. Do not describe it as a fully native renderer.
- Required real-device tests: Samsung Galaxy S22 Ultra launch/install, WebGL context, touch UI, rotation/resume, local storage persistence, airplane-mode startup, long-distance chunk streaming, thermal/memory/FPS profiling.

### Next work sequence
1. Obtain a non-cancelled APK workflow run; inspect the final APK size and artifact. Confirm emulator test result.
2. Fix any Android compile, startup, asset or WebGL errors.
3. Add a size report and chunk asset integrity check (all manifest chunk paths resolve) to the packaging workflow.
4. Build region-pack strategy if the whole-world APK is too large.
5. Continue game systems in parallel: terrain/streaming, districts, vehicles, NPC, missions, combat, interiors, save and cinematics. Do not wait idle for CI; run independent coding and data audits while it executes.
6. Update Notion and this file with every commit, CI result and verified/unverified device state.


## Android APK build failure found and repaired — 2026-12-08

### Actual CI failure
- Rerunning Android workflow run #4 (`48031272947`) moved past asset preparation and JS tests. Both stages succeeded, including `npm run check` (vitals, economy, road routing, world-data, place-index and terrain tests).
- Gradle then failed at `gradle :app:assembleDebug`: `Cannot locate tasks that match ':app:assembleDebug' as task 'assembleDebug' not found in project ':app'.`
- Root cause: root `settings.gradle` included `:app` but did not point it at the actual `android/app` directory. Gradle looked for a root-level `app/` folder.

### Code fix
- Updated root `settings.gradle` with `project(":app").projectDir = file("android/app")`.
- Fix commit: `69bd7354ccb663421b52506a10c6cc5f3bfea09e`.
- APK build has not yet been rerun on this corrected commit. Do not claim the APK builds or exists until a new CI run verifies it.

### Emulator startup test strengthened
- `js/game.js` now exposes `window.__SINNAQ_BOOT__` with starting/ready/failed state and regional chunk counts for automated Android QA.
- `GameLaunchTest.java` now waits for actual game startup and asserts regional offline mode, at least one loaded chunk, Three.js 0.160, canvas and WebGL. A simple manifest-only test is no longer sufficient.
- Commits: `14d6c2c17ef13dc562a6b5a7ea536d9886d0dda5`, `8e619b7c632c28df8947696724a38cca2ecb54ed`.

### Offline asset integrity and size report
- `scripts/test-android-assets.mjs` now verifies every manifest chunk path exists, rejects duplicate chunk IDs and path traversal, bounds filesystem concurrency, and prints world/renderer asset size estimates.
- Commit: `6645881115e1d56a05fb4730308499cec0c33755`.
- This new full-chunk integrity test has not yet been confirmed by a CI run.

### Workflow concurrency
- Android workflow concurrency now has `cancel-in-progress: false` so an APK build is not intentionally cancelled by the next push. Commit: `019ccf742da3e345759a254db92c356f2231b288`.

### Current verification status
- Run #4 attempt 1: cancelled at Gradle build; no APK artifact.
- Run #4 rerun: failed at Gradle task discovery; asset preparation and JS regression tests passed; no APK artifact.
- Corrected Gradle module path is committed but no successful assembleDebug, emulator instrumentation test or uploaded APK has been confirmed yet.
- The latest code commits have no returned Android workflow run ID through the GitHub connector. Do not invent one; verify the next Actions run/artifact before calling this fixed.

### Resume point
1. Trigger/obtain an Android workflow run against commit `69bd7354` or later.
2. Confirm Gradle finds `:app:assembleDebug`; fix any compile errors.
3. Confirm APK output and size, then run emulator `GameLaunchTest`.
4. Confirm uploaded artifact and checksum.
5. Continue Samsung S22 Ultra install/offline/WebGL/touch/save/FPS/memory testing.

## User delivery clarification and Android build hardening — 2026-12-08

### Required deliverable
The user explicitly clarified that the target is a game installed on an Android phone, not a standalone HTML file or browser-only demo. Continue the existing Android Gradle project and deliver a tested installable APK. Do not ask for confirmation between independent implementation/test steps. Keep Notion and this file updated as the source of truth between chats.

### Verified Android architecture
- Android launcher Activity: `android/app/src/main/java/uz/sinnaq/game/MainActivity.java`.
- Package ID: `uz.sinnaq.game.debug` for debug build; min SDK 26; target SDK 35; Java 17; Gradle 8.9.
- Android uses a native Activity + secure `WebViewAssetLoader` host. Three.js and all game JS/CSS/world chunks are copied into the APK as local assets; CDN Three.js and Google Fonts imports are removed from the Android asset copy.
- Be precise: this is an installable native Android APK hosting the current Three.js renderer in WebView, not a fully native Android 3D renderer yet.
- Game save currently persists through WebView DOM storage/localStorage; `MainActivity` enables DOM storage. An earlier `GameSaveStore.kt` appeared in an intermediate commit but is not present at the current branch tip, so do not claim a native SharedPreferences save layer is integrated.
- The 10-chapter campaign and branching mission logic are present in the current branch and have a JS regression test. This supersedes the older audit statement that the mission skeleton has only four generic steps; update stale status text when next editing the status section.

### Android build pipeline hardening
- Commit `ec39ae6468100b1ff98ecdb0e6c844f5083d8f94` updates `.github/workflows/android-apk.yml`:
  - Gradle APK build and emulator instrumentation commands now use `--stacktrace` for actionable failure logs.
  - APK verification reports exact byte size and human-readable size.
  - APK ZIP is inspected for the packaged game entry HTML, local Three.js module and regional world manifest before artifact upload.
- This workflow edit should trigger an Android APK build on the active branch. Fetch the run, inspect every step, and only report APK success if build, emulator smoke test, ZIP verification and artifact upload all succeed.
- Earlier run #4 failed before producing an APK because Gradle could not find `:app:assembleDebug`; root settings was later fixed to point `:app` at `android/app`. The corrected Gradle path still needs a fresh confirmed APK run.

### Current verification state
- JS regression checks passed in prior quality runs (#360, #363 and #364), but these do not prove APK build success.
- No verified APK artifact from the corrected Android workflow is recorded yet.
- No Samsung Galaxy S22 Ultra installation/airplane-mode/WebGL/touch/save/FPS/memory test has been performed.

### Immediate resume sequence
1. Fetch the Android workflow run triggered by commit `ec39ae6468100b1ff98ecdb0e6c844f5083d8f94` and inspect build, emulator, APK size, packaged assets, checksum and uploaded artifact.
2. Fix any failure immediately and keep independent game work moving while CI runs.
3. Audit Android WebView lifecycle, immersive controls, touch input, local save persistence and offline startup.
4. Keep the native-vs-WebView renderer distinction explicit; do not claim full native 3D until the renderer is actually ported.
5. Continue improving regional terrain/chunk performance, collision, NPC/vehicle behavior, campaign content, combat and district/village geography.
6. Update Notion and this file with exact commit, run IDs, artifact link, checksums and test limitations.


## APK workflow debugging — 2026-12-08 15:47+05

- User reconfirmed final deliverable: installable Android game APK; not a standalone HTML file. Keep the existing Android Gradle app and bundled offline game assets.
- Android build run #27 (`48043605414`) passed offline asset preparation and all game logic regression tests, then failed at Java compilation.
- Exact compiler error: `MainActivity.java:62` attempted to override final `WebViewClientCompat.onReceivedError(WebView, WebResourceRequest, WebResourceError)`.
- Fixed by using `android.webkit.WebViewClient` while retaining `WebViewAssetLoader` request interception and main-frame error logging.
- Fix commit: `f320b3d55a2ec492ade91220dfec471590dd2da8`.
- New Android APK run #28 (`48043817559`) is running on the corrected commit; build/emulator/APK artifact result is not yet confirmed.
- Quality run #419 (`48043605390`) exposed missing dependency install before the campaign test imports Three.js. Updated `.github/workflows/quality.yml` to run `npm install --no-audit --no-fund` before `npm run check`.
- Quality fix commit: `db826be71f0ee6493d4b54cc3deec2d9171096ae`; quality run #423 (`48043732058`) completed SUCCESS, including the full regression suite.
- APK workflow diagnostics commit: `ec39ae6468100b1ff98ecdb0e6c844f5083d8f94` adds Gradle stacktraces, APK size reporting and ZIP inspection for local game entry/Three.js/world manifest.
- Current APK is a native Android launcher/Activity with a secure local WebViewAssetLoader hosting the bundled Three.js renderer. It is installable Android packaging, but not a fully native Android 3D renderer. Game progress currently uses WebView DOM storage/localStorage; do not claim a separate Kotlin SharedPreferences save layer is integrated.
- Notion project log updated with this clarification, exact failure, fix commit, CI run IDs and next steps.

### Immediate continuation
1. Inspect Android run #28 until final. If build fails, read the exact compiler/Gradle log and fix it on this branch.
2. If build succeeds, verify emulator startup test, packaged asset ZIP listing, APK bytes/MiB, checksum and uploaded artifact.
3. Do not claim APK is available until artifact upload is successful and the artifact can be downloaded.
4. Continue independent Android lifecycle/touch/offline and game-system work while CI executes; keep Samsung device QA clearly marked pending until actually tested.


## Mobile touch regression and follow-up CI — 2026-12-08

- Reworked `js/mobile-controller.js` to isolate joystick pointer IDs, clamp movement axes, preserve sprint independently of joystick release, handle jump hold/cancel, and clear all active input on window blur or app backgrounding.
- Added `scripts/test-mobile-controller.mjs` for joystick, competing pointer, sprint, jump, action dispatch and lifecycle reset.
- Initial test run #431 (`48043994589`) exposed signed negative zero (`-0`) at the joystick center; the controller now normalizes near-zero axes to positive zero.
- Commits: `d8296e59f33e03d06a320bb5998f510584baa665`, `d786b4d1c440d632d446a2fcefe7f1ad3c4a47f4`, `20b685db5bde8075476ad1a5460fa8f13b437758`, `6c2a1a264b0bb0c3f8a8ac4c1bcc8a0564439e88`.
- Quality run #433 (`48044096830`) — **SUCCESS** with the mobile controller regression test included.
- Android APK run #28 (`48043817559`) has successfully compiled the debug APK and is currently running the Android emulator launch/WebGL/world-startup smoke test. APK ZIP verification and artifact upload remain pending; no downloadable APK is confirmed yet.
- Android run #31 (`48043994658`) and run #32 (`48044096996`) are queued behind the active Android build due to workflow concurrency; #32 includes the signed-zero correction.

### Next immediate actions
1. Wait for run #28 emulator test conclusion. If it fails, inspect instrumentation logs and correct the startup issue.
2. Verify APK size, ZIP contents, checksum and artifact upload.
3. Ensure run #32 passes the newly added mobile-controller test and builds the same corrected code into the APK.
4. Only after artifact upload, provide the APK artifact download link; real Samsung device QA remains separate and pending.


## APK strict offline-world behavior — 2026-12-08

- In the installed Android APK origin (`appassets.androidplatform.net`), a failed regional manifest/chunk startup no longer falls through to the synthetic demo-grid city or live OSM network fallback. It sets boot state `failed` and leaves a visible offline-world error on screen.
- Browser preview retains the existing optional fallback path.
- Added asset-package assertions that require the Android-origin detection and explicit offline-world failure message.
- Commits: `079b447e0d1f70eb1b0073452b9006612a2923b0`, `0ece31379a1dc886b4e7d6c0329d74c3042c23ae`, `4ad30041d531dc5fc9bea7667fd522ce906fde50` (regex correction).
- Android run #28 (`48043817559`) has built the APK successfully and is still executing emulator startup/WebGL/world smoke test; ZIP verification and artifact upload are pending.
- Android run #35 (`48044665858`) is queued for the strict-offline fallback checks and latest mobile fixes.
- Quality run #437 (`48044449386`) — **SUCCESS**.

### Resume point
Continue polling Android run #28 until emulator test completes; then inspect ZIP/size/checksum/artifact. Run #35 must pass strict-offline asset tests and include the final game.js change. Real Samsung device test remains outstanding.


## Android emulator save-storage assertion — 2026-12-08

- Extended `android/app/src/androidTest/java/uz/sinnaq/game/GameLaunchTest.java` to write/read/remove a temporary `localStorage` key and assert WebView DOM storage works in the emulator. This checks save-storage availability, not cross-restart persistence.
- Commit: `8a9a9d82bb921b930b72fa174637fd7441275924`.
- Android run #28 (`48043817559`) remains in emulator smoke-test step after successful Gradle APK compilation; its final outcome is still pending.
- Android run #35 (`48044665858`) is queued for the APK strict-offline and mobile-control changes. A later build must include this storage assertion.
