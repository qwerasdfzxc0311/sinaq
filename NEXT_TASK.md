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


## Product acceptance target clarified — 2026-12-08

The product is NOT merely an offline map viewer. Offline capability is a reliability feature; the primary deliverable is a fully playable, large-scale, open-world native Android game. Its movement freedom, systemic depth and presentation should be benchmarked against modern open-world action games such as GTA 6, without claiming parity until independently demonstrated.

### World fidelity and scale
- Preserve the complete Karakalpakstan region as one connected playable world. Do not replace it with a small Nukus-only map or shrink geographic coverage to improve frame rate.
- Use real, attributable geographic source data for district boundaries, roads, settlements, building footprints, waterways and elevation. Clearly distinguish sourced geometry from designed/procedural additions.
- Include Nukus, all 16 districts, Mo‘ynoq and the Aral region, Ustyurt and inter-district road travel. Stream world tiles/regions with stable transitions and no invisible walls at chunk edges.
- Build a living world layer on top of geography: traversable streets, accessible selected buildings/interiors, landmarks, traffic, pedestrian areas and points of interest. OSM building footprints alone do not count as finished buildings or interiors.
- Never invent real-world roads, settlements, building interiors, bathymetry or elevation and label them as verified. Procedural game content must be visibly treated as fictional/gameplay content.

### Playability and systemic acceptance
- Seamless third-person movement with responsive acceleration, stopping, turning, jumping, sprinting, collision and camera control.
- Drivable vehicles with believable steering, suspension/road response, braking, reverse, collisions, enter/exit, parking, garages and persistence.
- NPCs with navigation, schedules/states, reactions, dialogue/interactions and crowd-distance LOD.
- Mission system with objectives, branching choices, fail/retry states, world-state changes and persistent progress; missions must work when the player is far from the currently loaded region.
- Combat and threat systems with readable feedback, AI perception/chase/cover or retreat behaviours, health/damage cooldowns, equipment and later police/faction response.
- Buildings with entrances, door transitions and interiors; not every OSM footprint must be enterable, but selected important buildings must be fully playable.
- Day/night, weather, audio, animation, UI/map/GPS, inventory and save/load must be integrated into the same game state rather than isolated mock screens.

### Visual and performance acceptance
- Replace the current flat unlit single-colour shader and primitive-only presentation with a real material/lighting pipeline: textured terrain, terrain normals, sky/fog, directional lighting, shadows, material variation, detailed building facades/roofs, animated character/vehicle meshes and readable environment props.
- Use LOD, frustum/distance culling, instancing/batching, background CPU parsing/mesh generation and GL-thread-only GPU uploads. Do not reduce geographic coverage to hide performance problems.
- Profile sustained travel across multiple districts on the target Samsung Galaxy S22 Ultra class device. Record FPS/frame-time percentiles, memory, thermal throttling, chunk load latency and missing-chunk counts.
- Provide scalable graphics settings and graceful fallback quality while preserving world size, mission logic and core gameplay.

### Mandatory verification gates for every milestone
1. JVM unit tests for movement, vehicle dynamics, collision, mission progression, save/load, NPC navigation and streaming.
2. Android emulator launch and interaction tests; test remote mission-target chunk loading and district transitions, not only initial Nukus launch.
3. Build and upload APK from the exact tested commit; record commit SHA, artifact size and SHA-256.
4. Physical-device QA before release: install, offline/online launch, touch controls, long-distance driving, save/restart, heat, memory and frame-time stability.
5. Do not call the game complete, realistic, GTA 6-equivalent or release-ready while any required system is only a placeholder, static mesh or untested prototype.
## CI and rocket-physics follow-up — 2026-12-08

- Run #317 (48117067952) passed real-world asset validation, all 17 district coverage checks, JVM unit tests and APK assembly. Emulator installation failed before tests ran: Android reported `cmd: Can't find service: package` while installing the app. This is an emulator/package-manager readiness failure, not an application assertion failure.
- Updated `.github/workflows/android-native.yml` to use a clean software-rendered emulator and wait for Android's package service before invoking connected tests. Workflow fix commit: `ceb9c04eacf003691e89f87aa6fb524794f11e33`.
- Rocket dynamics correction: engine thrust is now integrated only for the actual propellant burn duration. If fuel runs out partway through a frame, the remainder of that frame is simulated as unpowered flight. Added regression tests for mid-frame fuel exhaustion and the 0.25-second frame-delta cap.
- Rocket physics commits: `c9a63318ede8a417674ef03fc8cd8e9eb7b6dc3d` and `6716489a203e2836410a10d2c3ede82b051810aa`.
- Latest branch head: `6716489a203e2836410a10d2c3ede82b051810aa`. Run #325 (48118717989) was still executing emulator smoke tests at the last check; run #326 (48120026673) is queued for the latest rocket-physics changes. Do not treat either as passed until APK artifact upload and emulator test completion are confirmed.
- Next: inspect #325 emulator result; then #326 for Kotlin/unit-test and emulator results. If package-manager readiness still fails, preserve the failure logs and adjust emulator setup rather than weakening or skipping the tests. Next game-engine milestone remains a rocket session/controller, world launchpad/vehicle rendering, touch flight controls, and explicit non-integrated feature boundaries until those parts are implemented.


## CI emulator package-install failure and correction — 2026-12-09

- Run #334 (48132933219), commit 102d72586c2ba66e8f5515a77dcde80000a7e56b: regional data validation, all 17 district coverage checks, offline world archive creation, JVM unit tests and debug APK assembly all passed.
- Emulator setup failed before Android instrumentation tests could start. The runner's SDK image install reported: `Error reading Zip content from a SeekableByteChannel` while preparing the API 35 Google APIs x86_64 system image. No app assertion failed; the emulator image did not finish installing, and artifact upload was skipped.
- Updated `.github/workflows/android-native.yml` to use the base `default` Android system image instead of `google_apis`. The game and instrumentation tests do not use Google Play Services, so the Google APIs image is unnecessary. Keep API level 35 and software rendering.
- New workflow run must pass emulator launch, connected instrumentation tests and APK artifact upload before this milestone is considered verified. The exact APK from run #334 was not published as an artifact.
- PR #2 remains open and unmerged. No physical Samsung Galaxy S22 Ultra test has been performed.

- Follow-up CI reliability improvement: the workflow now uploads a separately named `SINNAQ-native-debug-apk-candidate` immediately after successful APK assembly and before emulator boot. This preserves a build candidate if the emulator image fails; it must not be treated as emulator-verified. The final `SINNAQ-native-debug-apk` upload remains after the emulator tests and is the verified artifact gate.


## 2026-12-09 — emulator finding and render-thread bootstrap fix

### What run #335 proved
- Run #335 (`48245676971`, commit `a34c9cf5d688979cc940faa2e645b406d0a692d3`) successfully booted the API 35 default emulator and reached `:app:connectedDebugAndroidTest`.
- The instrumentation test `rendererLoadsOfflineNukusRoadsAndBuildings` failed with an AssertionError. The run later timed out at 25 minutes while the suite was still running. This disproves the earlier assumption that only emulator image provisioning was the blocker: the base image works, but initial world loading/test execution is too slow or its telemetry assertion is unmet.
- Run #336 (`48245737052`, commit `3e71f0e6ec8078aeb55df3588e1b5948e57d26bd`) passed unit tests and APK build, and uploaded an unverified candidate APK: 24,083,862 bytes, SHA-256 `78d0963a2925f8b54867b9f70d16af5481d44e55d279889fd9fee9e002e519d1`. Emulator tests remained in progress at last check; no final verified APK was uploaded.

### Code changes after diagnosis
- `GameRenderer.kt`: added a background `SINNAQ-WorldBootstrap` worker to open/verify the offline ZIP, load the 17-district boundary index, parse the global POI index and read initial nearby chunks away from the OpenGL render thread. The render thread now applies the prepared bootstrap and creates GPU buffers.
- `GameLaunchTest.kt`: reduced repeated Activity launches by combining regional-world assertions into one test and reading the static Nukus asset directly from instrumentation context. Added explicit assertion diagnostics and a 180-second world-load deadline.
- Corrected the Karakalpak-language loading status string.

### Commits
- `e11d1be4e6bc3c87a3b6ec8920f98748f0d5d1d3` — background world bootstrap.
- `1bf2cb18ea8f1b780e40eefc03279e96726fdfbc` — consolidate offline world instrumentation checks.
- `2d7b9d017339e6ee34ccb0ec57420e75c4b9ebec` — correct loading label.

### Verification still required
- Runs #337–#339 must compile the background bootstrap, pass unit tests, complete emulator world-load assertions, install and launch the native game, and upload the final verified APK.
- Candidate artifact from #336 is not emulator-verified and must not be described as release-ready.
- PR #2 remains open/unmerged; physical Samsung Galaxy S22 Ultra QA has not been performed.


## 2026-12-09 — latest implementation and resume point

- Procedural humanoid presentation and smooth sunrise/twilight/moonlight model have been committed to android-native-game.
- Latest code commit: a2a0602f1067fd13b4f2f8979c1f76acb57a333e. Documentation commits may follow this resume update.
- Current CI run #345: 48309619947, pending. Earlier run #339 passed asset checks, district coverage, world archive build, JVM tests and APK assembly, but emulator verification timed out after 2 of 3 instrumentation tests; do not mark it as a verified APK.
- Emulator test now checks the native surface and full regional world in one ActivityScenario, with a 240-second world-load deadline.
- Immediate task: inspect #345. If tests pass, continue with authored skinned humanoid meshes/rigging and animation blending; then building exterior detail (windows, doors, roof silhouettes, material variation) and usable interiors. Keep all content native Android/OpenGL ES 3; no WebView/HTML shipping runtime.
- Current procedural humanoids are still low-poly box assemblies and lighting is ambient/sky response only. These are foundations, not final realism.


## 2026-12-09 — latest building-detail resume point

- Added generated entrance panels to the longest facade edge of sufficiently wide OSM building footprints and rooftop utility housings to larger multi-storey buildings. These are procedural visual details, not verified OSM door metadata.
- Latest code commit: 22a7e14ce7d300c0fe82f2402e90214ab80c48d3.
- Latest native Android workflow run #347: 48310127754, pending. No current CI/emulator pass is claimed for these changes.
- Next: verify run #347 end-to-end, then continue with facade material variation, actual entrance-coordinate metadata, detailed interior modules and mobile performance QA.


## 2026-12-09 — night lighting resume point

- Added cached roadside lamp props sampled from loaded road geometry; up to 10 nearby poles refresh every 2 seconds and their heads use emissive night color. No dynamic point-light illumination or shadow maps are claimed yet.
- Corrected solar regression test sampling: Nukus at June solstice 06:00 is already at saturated daylight; use 04:00 pre-dawn and 05:00 sunrise.
- Latest code commit: `78ef6f1c7c6815edf87369aa7396fce5b50bd4b4` (includes prior test correction `3fc78c7a17963419906e6dd43f0769118d614ad8`).
- Run #347 failed one unit test at `CelestialSimulationTest.kt:96` after 108 tests; geographic validation and APK packaging completed, emulator/artifact gates were skipped. Latest commit must pass the full pipeline before further visual features are layered on.
- Next: verify current CI; then add bounded weather particle effects / seasonal environment variation, improve material response and character mesh/rigging, expand building interiors, and profile on real Android hardware. Keep the native app offline-capable and no HTML runtime.


## 2026-12-09 — weather and save security resume point

- Added bounded rain/snow/dust particle rendering using one dynamic GL line draw and a preallocated direct buffer. Particle generation is deterministic and local to the player; it uses no network access.
- Hardened local save identifier validation: story flags allow only safe bounded identifier characters; POI IDs reject control chars; sets are normalized/deduplicated/sorted/capped. Added regression tests for malformed and oversized values.
- Android manifest was reviewed: backup disabled, cleartext traffic disabled, no INTERNET permission declared.
- Latest relevant commits: `f68b983880d9030c42cbfe524fefb2c28fc6ae63`, `f4161d90567ad047b8354994edc051a47f57a393`, `dc1fa4f6ca582543b457391ac93bf9ccb26a9843`.
- CI validation is queued behind earlier native runs. Do not claim these latest changes verified until their unit tests, APK assembly, emulator tests and artifact upload complete.
- Next: verify CI; then true skinned character assets/rigging, PBR-like material response, interior modules, NPC daily schedules, traffic behavior and sustained device profiling.


## 2026-12-09 — CI retry note

- Run #348 (`48328543663`) failed during Gradle dependency resolution before JVM tests: Maven Central HTTP 429 Too Many Requests for multiple Android Gradle Plugin transitive artifacts. No source compile/test failure was emitted.
- Runs #349 (street lamps) and #353 (weather + save sanitization tests) are queued; inspect #353 after it starts/completes. If Maven 429 repeats, add bounded Gradle retry/backoff or use dependency cache rather than changing game code to mask an external outage.


## 2026-12-09 — humanoid mesh refinement

- Added one reusable low-poly UV sphere VBO and ellipsoid draw path; heads, necks, hair caps and forearms now use rounded geometry. Torso and other body segments remain procedural and low-poly; this is not yet a skinned production character rig.
- Commit: `1f4fdc159381e25d2a9b6c2fac401a5ec8ba576a`.
- Verify compile/unit tests and emulator on the queued latest workflow. Next character task: proper limb joints, shoulder/hip pivots, walk/run blend, facial mesh and varied clothing meshes/materials.


## 2026-12-09 — NPC daily schedule resume point

- Added offline NPC schedules for school, market, restaurant, residential and general public activity. After closing time pedestrians return to their source POI and rest; inactive distant NPCs are culled. Schedule tests cover opening/closing, midnight wrap and invalid input.
- Commits: `3efe1efeb7e2653e289bad7ddc4417b29d56a6cd`, `08a95ebcb567ac607837e024b62813090203793d`, `8f630c77fffea9751a7187a7b6f8a3f099431f34`.
- Next: verify queued CI, then build navigation-aware NPC path following, pedestrian crossing/traffic awareness, richer dialogue state and indoor/outdoor transitions.


## 2026-12-09 — ambient traffic continuation

- Added up to four ambient cars following loaded OSM road polylines, with 12-second refresh and local range culling. Player vehicle slows/stops near traffic; on-foot movement avoids overlapping cars.
- Commits: `bb54194283dbf338e49da2e5cadd27a185a76e54`, `b2bb43a9ed3a59878c7c0a71f988cb715de7dadd`.
- Still needed: lane direction metadata, traffic signals, junction priority, overtaking, pedestrian crossings, car-to-car collision handling, varied vehicle models and traffic performance profiling. Verify queued CI before extending this system.


## 2026-12-09 — vehicle lighting and pedestrian safety

- Added night front/rear lamps to player and ambient traffic vehicles; front lamps are emissive, rear lamps red. No projected beam or dynamic road lighting is claimed.
- Pedestrians avoid ambient traffic within a 2 m local radius while wandering and returning to their POI.
- Commit: `a74171f2b07646d1fe76193fa97994bcf521964b`.
- Next: verify latest native CI, then junction-aware traffic, crosswalks, vehicle types and animation/performance tuning.


## 2026-12-09 — graphics settings resume point

- Added LOW/MEDIUM/HIGH graphics preset to persistent game settings and HUD settings panel. Presets cap pedestrian distance/detail, local traffic cars, night lamps and weather particle count (65/85/105 m; 2/3/4 cars; 4/7/10 lamps; 50/75/100% particles).
- Commits: `b32e55f51a31d8f675d304cfcca01cfe2ba9e35c`, `97e370d01d48dc9ba8cb3a4cec9f38d40e727f09`, `d7058874ceccf84480d5e2398e2b303323def1d0`.
- Next: verify queued CI, then add adaptive FPS controller with hysteresis, sustained thermal/load profiling, and test settings persistence across app restarts.


## CI #349 checkpoint

- Run #349 (`48328742702`, commit `78ef6f1c7c6815edf87369aa7396fce5b50bd4b4`) passed geographic validation, offline world archive, native unit tests, APK assembly and candidate APK upload. Emulator smoke test is still in progress; no final verified APK claim.
- This run predates the later weather/save hardening, rounded humanoid mesh, NPC schedules, ambient traffic, vehicle lamps and graphics presets.
- Latest queued run #363 (`48331193417`, commit `d7058874ceccf84480d5e2398e2b303323def1d0`) covers the latest preset changes and their ancestors. Verify #363 after #349 finishes.


## 2026-12-09 — latest rendering refinement

- Weather particle count now also scales with precipitation intensity and uses alpha blending for translucent rain/snow/dust streaks; GL blend state is disabled immediately after the pass.
- Commit: `3509364c609bd756ca9ff4f00f75776516fbb510`.
- Latest CI run #364 (`48331568927`) is pending behind the active #349 emulator run. #349 already passed unit tests/APK candidate upload but has not completed emulator verification. Check #364 after the queue advances.


## 2026-12-09 — graphics profiles

- Centralized LOW/MEDIUM/HIGH render budgets in `GraphicsProfiles` and changed renderer to use the shared profile for NPC distance/detail, traffic cap, lamp cap and weather particle density.
- Added JVM tests for monotonic budgets and invalid-level clamping.
- Commits: `6f066171fd24a26b7ad2225667294045923f4e29`, `07257dc5f090b52e69cac4757e54f8fc4811281a`, `86a438e1addba1fb5932eaf3a4e6046f3b603063`.
- Verify latest queued workflow before further tuning; then add sustained FPS/thermal profiling and adaptive quality hysteresis.


## 2026-12-09 — road routing performance continuation

- `RoadGraph` now indexes vertices into spatial buckets for endpoint snapping; it no longer scans every graph node for each route request. The bucket index is rebuilt and cleared with the road graph.
- Added tests for bucket boundaries, NaN coordinates, distant snap rejection and graph rebuild correctness. Existing connected/disconnected and 900+ node grid route tests remain.
- Commits: `437bd3ae96a7b9fd07ba83c1ce58cd7afaf7b95a`, `b7f7db3ebf2cc529cabe65abfbe4d55bf8953dbd`, `d5fb36a42b0d6d9b930a875ceeb639e8f79e94be`.
- CI #349 ended with emulator-step failure after all data checks, JVM tests, APK assembly and candidate upload passed. Exact emulator failure detail was not exposed in the returned job data. CI #367 passed unit tests/build/candidate upload and was still running emulator smoke tests at last check. New road-graph commits require their own fresh CI run.
- Next: wait/check latest CI result; wire `RoadGraph` into mission GPS route calculation and NPC path-following without doing path search on the GL render thread; add bounded background route requests and route-result telemetry; then add junction priority/crosswalk behavior and regression tests. Do not weaken emulator assertions to manufacture a pass.


## 2026-12-09 — startup and routing performance next step

- CI #349 log inspection: emulator boot succeeded; Android instrumentation began; 1/2 tests completed, but the remaining test stalled until the 25-minute step timeout. No explicit app assertion or crash appeared in the captured output.
- RoadGraph nearest-node snapping now uses spatial buckets; route A* executes on a dedicated background executor, with synchronized graph access and GL-thread-only VBO updates. Stale route results are discarded.
- District POI assignment uses precomputed coarse lookup rings for high-volume queries and exact full-resolution boundary checks near the boundary; original geometry remains intact. Regression tests cover detailed rings and near-edge classifications.
- New commits: `437bd3ae96a7b9fd07ba83c1ce58cd7afaf7b95a`, `b7f7db3ebf2cc529cabe65abfbe4d55bf8953dbd`, `d5fb36a42b0d6d9b930a875ceeb639e8f79e94be`, `f570dd18808ebbbefecc84b44ea98b5ccfbc9f99`, `edb0cf7be572454d7d39db194ba9fa948c862b73`, `b74a0401273b60c2aa4481a0c54b753362c4ba72`, `5d57a9a3e18c6a1b4ffbd0092e4c3824a1520285`, `83dc83499eae82b64305717df1ab793e8f1ffe02`.
- Next engineering task: move the CPU-heavy per-chunk JSON parsing, building triangulation, road graph build and vertex-array preparation off the GL render thread. Keep GL buffer creation/upload on GL only. Add stage timings and chunk progress telemetry, then rerun connected emulator tests without weakening the regional coverage assertions.
- Continue after the active #367 run and inspect the latest queued run. Do not claim the current code is emulator-verified.


## 2026-12-09 — world loading architecture resume

- CI #367 failed at emulator smoke tests after data checks, JVM tests, APK assembly and candidate upload passed. Emulator test runner started two tests, one completed, and the second did not finish before the 25-minute timeout; no explicit assertion/crash was visible in the log tail.
- New refactor moves regional JSON parsing, geometry generation, district boundary mesh preparation, building spatial indexing and road graph construction to a CPU worker. Direct FloatBuffers are prepared there too; only GLES buffer upload is left on the GL thread. Renderer shows a loading frame while CPU preparation is running and sets worldLoaded only after GPU upload.
- Commits: `3316842f296e07eb4c62e7ab35cd4414618d8f18`, `b3e6fde94fbe9f3565a37eab4cc0e296441b7146`.
- #376 tests commit 331; #377 is queued for commit b3e. Check #376 first, then #377. Do not push more Android code while #376/#377 are the active/queued CI pair unless a blocking compile defect is found, to avoid cancelling the latest queued run.
- After CI: if world loading still stalls, capture instrumentation progress and split mesh preparation by chunk/stage with bounded memory; do not remove regional assertions. Then add progress telemetry and test mission-target chunk loading/district transitions. Physical S22 Ultra QA remains required.


## CI #376 current checkpoint

- #376 (`48340726521`, commit `3316842f296e07eb4c62e7ab35cd4414618d8f18`) passed regional asset checks, 17 district checks, offline bundle build, JVM unit tests, APK assembly and candidate APK upload. Emulator smoke tests are active; no final PASS yet.
- #377 (`48340849321`, commit `b3e6fde94fbe9f3565a37eab4cc0e296441b7146`) is queued with CPU-side direct FloatBuffer preparation.
- Next: inspect #376 emulator result and logs; then validate #377 full pipeline. Keep current code stable until these runs finish.


## 2026-12-09 — POI bootstrap startup bottleneck fix

- #377 emulator test timed out after 240 seconds with chunks=0 and loadMs=0. It reached instrumentation; regional geometry preparation had not started.
- Found eager district point-in-polygon assignment across all 7,662 global POIs on bootstrap. Removed eager mapping in both bootstrap and regional world build; district lookup now happens only for the active mission target, while player district remains periodic.
- Fix commit: `a14e5159788461289ba0e42346214c8691078125`.
- Next run must verify world bootstrap, chunk load and full-region assertions. If startup remains slow, instrument stage durations for ZIP copy/hash, manifest parse, district boundary parse, global POI index read and chunk reads. Preserve all 17-district and regional content assertions.


## 2026-12-09 — traffic continuity follow-up

- Added endpoint-reversing ambient traffic path motion on OSM road polylines; cars no longer wrap from an open way's end to its start. Four JVM tests cover endpoints, reverse travel, multiple segments and invalid paths.
- Removed a full road-polyline validation scan from each car update; only active segment endpoints are checked each frame.
- Commits: `e94564c3a00c6dc96b704df8ad7cc604be425777`, `961379e5d4a2039fe7520f5d3942d04ab3ff1280`, `346c69e79d67991eb3708f348c73366b2f296946`, `6897fa1ee8cb46335436fc20d9f393bad7bd323d`, `f3ebf29fe128569686e429952d446b955e5f112f`, `20212a7bf69cd51e4409919f6703e5ec2adfacb7`.
- Verify latest CI including startup and traffic changes. #378 has passed unit tests/APK candidate upload and is in emulator testing; its source predates traffic changes. Do not mark traffic or the latest APK as verified until a fresh run completes.
- After verification, continue police/wanted-system integration with actual NPC dispatch, pursuit and line-of-sight checks; keep it separate from existing hostile combat behavior and add end-to-end deterministic tests.


## Latest resume point — 2026-12-09, native police integration

- Latest branch HEAD: `bc246c75458273a4ebf3964b8680483d226fa305`.
- Police/wanted gameplay is now wired into the native renderer: civilian assault event, fleeing pedestrian, OSM-road dispatch point, officer pursuit, building line-of-sight sampling, wanted HUD, arrest freeze and police-station respawn.
- New helper/tests: `PolicePursuitMotion.kt`, `PolicePursuitMotionTest.kt` (five tests). Existing `PoliceSystemTest.kt` still covers wanted heat, pursuit, arrest and escape decay.
- Follow-up commit `bc246c7` also searches a wider safe dispatch radius, avoids unvalidated fallback spawns, freezes player input during arrest, and adds failure-only emulator logcat/memory/activity diagnostics to the workflow.
- CI #385 failed because Android instrumentation crashed before any test was counted (0/0); JVM tests and APK assembly passed. #386 is currently running on the police feature commit; #387 is queued on the follow-up commit. Do not claim emulator PASS or a verified APK.
- Immediate sequence: (1) inspect #386 compile/unit/APK result; (2) inspect #387 emulator diagnostics if instrumentation crashes again; (3) fix the root cause without weakening full-region checks; (4) verify latest APK artifact; (5) continue police vehicle pathing, patrol and junction navigation.
- Physical Samsung Galaxy S22 Ultra QA remains outstanding.


## 2026-12-10 — police geometry hardening and CI queue diagnosis

- Added finite-input guards to officer movement and dispatch, bounded local line-of-sight sampling to 250 m, and skip invalid road coordinates.
- Regression tests added for NaN/overflow inputs and remote visibility queries.
- Commits: `64e4dc106afcc9e65ed875c49af08dfee3371457`, `f69fde2c7a31e6eb8bf24077d7329ce0d84c4cae`.
- Workflow runs #391 (`48360474108`) for the code commit and #392 (`48360481683`) for the test commit were both cancelled. This indicates the repository's Actions concurrency/queue policy is cancelling the prior run when a new push arrives; it does not indicate a Kotlin test failure.
- The session log was committed as `4510f81f39df4f31792c8cd0812757532b778eaf`.
- Latest code and test commits are not verified. Wait for a single uninterrupted workflow on the latest branch head. Do not push additional commits while it is running.
- Once CI is stable, inspect the workflow's concurrency group/cancel-in-progress setting and consider changing it to avoid cancelling the newest validation run; retain cancellation for superseded commits only if the group is deliberately keyed by branch and the newest commit is guaranteed to run.


## 2026-12-10 — latest handoff: interior doorway safety

- Current code commit: `618929b984e868ce3a2e68508b01d256c3340816` (interior exit bounds + regression tests); session-log commit: `2888e5ba0261f55956c654105807d90ef428e261`.
- `InteriorEngine.canMove` rejects invalid room dimensions and malformed collision geometry. `InteriorEngine.atExit` now activates only in a narrow front-door corridor; side-wall positions, far-outside coordinates and NaN input are rejected.
- Added tests for lateral/outside/NaN exits and invalid room dimensions.
- Latest queried push workflow run list and combined commit status both returned empty. Do not infer that Actions ran: JVM tests, APK assembly, emulator smoke test and artifact upload are NOT VERIFIED.
- Notion project log updated with this milestone.
- Immediate next task: diagnose why the native Android workflow is not starting for pushes to `android-native-game` (inspect workflow enabled state, repository Actions settings/permissions and trigger eligibility). Do not keep pushing gameplay commits while the CI trigger problem remains unresolved.
- After CI is restored, continue NPC sidewalk/path navigation, schedules and crowd LOD; then road-junction vehicle/police navigation and selected building-interior interaction. Keep PR #2 unmerged until the full native verification gates pass.


## 2026-12-10 — distance-based pedestrian AI LOD

- Added `NpcUpdateCadence`: ambient pedestrian decision/movement updates now use distance tiers: 0–28 m = 0.10 s, 28–65 m = 0.28 s, 65–120 m = 0.65 s, beyond 120 m = 1.20 s.
- Rendering remains independent from simulation cadence, so NPCs can still be drawn every frame within the graphics profile's draw distance.
- Added per-pedestrian elapsed-time accumulation; time is preserved until the distance tier is due. Catch-up is bounded to 0.75 s per update and invalid elapsed/distance values are sanitized.
- Integrated cadence in `GameRenderer.updatePedestrians`; panic response, return-home schedules and ambient wandering use the bounded simulation delta.
- Added five JVM regression tests covering distance tiers, invalid distances, accumulation threshold and bounded catch-up.
- Commits: `2735d963774b76b349ad37f761bd8566f242e399` (cadence helper), `36fc2ed2ffd4681192a54e3bde1866df23d5776f` (renderer integration), `4f961a0e388abb2b4cb2d555aeda354e43d0fdd5` (initial tests), `d38011a4b236eba857465146450e51552c3f4428` and `ca68d268d6cdddb20d8a42250472bf0744bd7b75` (accumulation threshold correction), `fb6efd6abd7c200e2c7ab348becbc4a8406bc0f0` and `7d7f9440a5a324e5b3e1b3bc27a5da8497e045d0` (test corrections).
- Verification: latest queried workflow run `48492401581` remains pending with zero jobs and zero artifacts; combined commit status is empty. The earlier #399 run also remains pending. No test, APK or emulator pass is claimed.
- Next: restore reliable Actions runner execution; then implement validated OSM-sidewalk waypoint routes for pedestrians with collision-safe local wandering fallback, route endpoint reversal and deterministic NPC schedule tests. Preserve independent render/simulation LOD.


## 2026-12-10 — OSM-aligned pedestrian sidewalk waypoint pass

- Added `PedestrianSidewalkPath`, which finds the nearest valid local OSM road segment, projects the pedestrian origin onto it and builds a short parallel offset guide (2.4 m default). This is an approximation from road geometry, not a claim that OSM supplies mapped sidewalks.
- Road guides reject invalid coordinates, degenerate/overlong segments, invalid side/offset values and origins outside a 32 m snap radius.
- Ambient pedestrians spawn on the derived guide when one is available; otherwise the existing safe local wandering fallback remains.
- Pedestrians follow waypoints and reverse at route endpoints. If a waypoint is blocked by buildings or traffic, the route is discarded and safe local wandering takes over. Return-home behavior clears the stale route.
- Added six JVM regression tests for projection, side offset, snap limits, invalid input, degenerate and overlong segments.
- Commits: `3f1810dc` helper, `a1b1b543` renderer integration, `11e1c18e` tests, `cbedbba4` input bounds, `3bd639fc` test hardening, `7aaeee1f` return-home reset, `56936bc9` local segment bound, `2ba4250d` long-segment regression test.
- Latest workflow run `48492699438` is pending and has no jobs/artifacts yet. The immediately preceding runs `48492655967` and `48492687180` were cancelled. No test or APK pass is claimed.
- Next: check #400's runner status; after validation, improve sidewalk offset handling at bends/intersections and add explicit route-motion tests, then NPC schedule variety and crowd density controls.


## 2026-12-10 continuation — pedestrian route geometry and motion
- Created isolated working branch `npc-route-geometry-hardening` from `android-native-game`.
- Corrected sidewalk offset geometry: each vertex now uses incoming/outgoing segment normals, a true angle-aware miter, and a bounded miter scale to prevent spikes at acute/reversing bends.
- Added `PedestrianRouteMotion` as a deterministic pure-Kotlin waypoint stepper. It validates finite coordinates/speed/delta, caps catch-up to 0.75 seconds, prevents waypoint overshoot, and reverses direction at route endpoints. Renderer still owns collision and traffic-clearance checks.
- Integrated the helper into `GameRenderer.updatePedestrians`; collision rejection clears the approximate route and returns to the safe local fallback.
- Added regression coverage for left/right corner offsets, route continuity, endpoint reversal, movement bounds, catch-up cap, malformed inputs, and degenerate paths.
- Added workflow branch/PR filters so the native Android workflow can validate this isolated branch against `android-native-game`.
- Opened draft PR #4: https://github.com/qwerasdfzxc0311/sinaq/pull/4. It is intentionally unmerged.
- Previous run #48493034562 remains pending with zero jobs and zero artifacts. No successful CI/APK/emulator result is claimed for the new branch yet. Check PR #4 checks and run logs before merge.
- Next: confirm PR #4 native CI starts; resolve compile/test/emulator failures; then continue pedestrian schedules/crowd density, route-based police navigation, traffic interaction, building entrances/interiors, vehicle handling, mission cutscenes/audio, and device performance profiling.
