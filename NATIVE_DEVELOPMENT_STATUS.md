# SINNAQ Native Android Development Status

Updated: 2026-12-08
Repository: qwerasdfzxc0311/sinaq
Primary branch: android-native-game
Primary deliverable: installable Android APK (Kotlin + OpenGL ES 3). No WebView/HTML runtime.

## Product architecture
- Native Android Activity, landscape immersive mode and GLSurfaceView/OpenGL ES 3 renderer.
- Local offline world ZIP archive with SHA-256 verification; no server/CDN required at runtime.
- Browser/Three.js code is a separate reference prototype and is not the shipping product.

## World data
- 13,566 regional 2 km chunks.
- 61,784 road features; 169,340 building footprints; 11,514 waterways; 4,830 water areas; 12,964 place features.
- 7,662 named places/POIs in places-index.json.
- Copernicus DEM GLO-90 DSM.
- 17 administrative units: Amudaryo, Beruniy, Bo‘zatov, Chimboy, Ellikqal’a, Kegeyli, Mo‘ynoq, Nukus city, Nukus district, Qanliko‘l, Qo‘ng‘irot, Qorao‘zak, Shumanay, Taxiatosh, Taxtako‘pir, To‘rtko‘l and Xo‘jayli.
- OSM ODbL 1.0 attribution and boundary dataset CC BY 4.0 provenance are packaged. Boundaries are reference data, not a legal/cadastral survey.

## Implemented native systems
- Third-person movement, jump, sprint, touch joystick and camera drag.
- Native terrain, roads, building shells, water geometry and district boundary lines.
- ZIP-backed chunk index, SHA-256 integrity, nearby chunk selection and streaming.
- Polygon-aware building collision and triangulation.
- Native A* road graph, route line and minimap.
- Basic vehicle dynamics and interaction.
- Pedestrian/hostile NPC foundations, melee combat, health and damage.
- Ten-chapter, thirty-step campaign with dialogue, player choices and story flags.
- Native local save data for player, mission, vehicle and story state.

## Verified CI and APK
- Run #14 (48029225174): SUCCESS, native unit tests, APK build and artifact upload.
- Run #17 (48029557375): SUCCESS, native unit tests, APK build and artifact upload.
- Artifact #17: SINNAQ-native-debug-apk; APK 2,034,683 bytes; SHA-256 46150b12b979db41c62a0504f80fdd5e35159d6ce9b5bb329fbcfe896f1c3b47; source commit 57c5e2eaeac1f177b8e8c809d5d11a90ed54da2b. APK ZIP inspection confirmed it contains only four Nukus-area chunk JSON files and no full-region ZIP; it proves native APK packaging, not full-region offline coverage.
- Run #180 (48042590033): asset validation, boundary build, full offline world archive, JVM tests and APK assembly succeeded; emulator smoke test was in progress at last check. Final result and full-region APK artifact upload not yet confirmed.
- Changes after run #180: deterministic hostile spawn planner and global player damage cooldown. They require a subsequent CI run.

## Current-session implementation
### Global district-aware mission targeting
- Added WorldDataStore.readPlaceIndex() to read/cache the complete 7,662-entry offline POI index from the world ZIP.
- GameRenderer now maps global POIs to the 17 district polygons and uses them for mission target selection instead of restricting missions to currently loaded chunk POIs.
- MissionPoi stores its district; NativeMissionCatalog assigns the campaign route through all 17 administrative units.
- DistrictBoundaryIndex now uses bounding boxes and chooses the smallest containing polygon when city/district geometries overlap.
- Emulator test asserts global POI count >= 7,000 and that chapter 1 targets Nukus city.
- Commits: 188c99241855aa81303363154a802326c1b99af8; 2c5e14864f4e68d7e6cc01deb5cc9cd7bbd96142; 9063819d59eda4047d28e863c8d9178757a2b328; 8dc4fddfcace878bdc9ed31fd170c1e4e3c1dd80; 8bf8c0ef4feed823bf3805e40d50a396650bd616; 700eaa9abbdadee1e28f380e2ad5fb1f9a876d54; f0ae56dcdcba86f8a10cac5ca98db865090e4577; ef48bf962f8a62c23e304069b5c20044570795aa; 04bc20406f230b67b90530c99bfdcd197c8e4dc0; fb2d831c9cdd008793390c74e73336eed5498d5e.
### Combat reliability
- Added HostileSpawnPlanner with deterministic open-ground fallback when local OSM road vertices are sparse.
- Added unit tests for fallback count, collision rejection and blocked terrain.
- Added global player damage cooldown to prevent multiple hostiles dealing damage in one frame.
- Commits: 1a8bf9c90dc6833ecaf598010108cfacd9969bc3; 2d9ed85ccb08a9cacc5c7dc55cbf47347bc3190d; 325969f500016122434c22f88cd574dacf9967d5; 1708d835af309ad422d2214948d5ce188084498f.

## Known limitations
This is an early native playable foundation, not a completed GTA-scale game. Buildings are extruded OSM footprints, pedestrians are simple local walkers, hostiles have basic chase behavior, combat is melee-only, and vehicle physics are simplified. Full interiors, ranged weapons, police/faction systems, cinematic cutscenes, audio, detailed character/vehicle models, traffic rules and sustained mobile profiling remain incomplete.
Chunk parsing and geometry rebuilding currently happen synchronously in the OpenGL render path during streaming and may cause frame-time spikes. This is the next major performance task.

## Next actions
1. Confirm run #180 emulator test and APK artifact upload.
2. Confirm CI for combat fallback and damage cooldown.
3. Validate district mission targets and remote chunk loading during a full campaign route.
4. Move chunk reading/parsing and geometry construction off the GL thread; keep GPU buffer upload on GL thread.
5. Add pedestrian routing/schedules, traffic, vehicle collision/parking/garage, ranged combat, police/wanted systems, building interiors, cinematic/audio.
6. Run physical Samsung Galaxy S22 Ultra tests: install, airplane-mode startup, touch, save persistence, all-district travel, FPS, RAM and thermal stability.

## Release rule
Do not merge PR #2 or call the game release-ready until current native CI, emulator tests, APK artifact verification and physical Samsung device QA are complete. Never invent missing geographic data or underwater Aral bathymetry.


## Follow-up native gameplay and navigation work — 2026-12-08

- Added `HostileSpawnPlanner`: combat encounters first use valid road vertices, then deterministic open-ground fallback points when remote OSM road data is sparse. Building collision is checked and duplicate spawn points are rejected.
- Added unit tests for fallback count, collision rejection and fully blocked terrain.
- Added a shared player damage invulnerability window. Multiple nearby enemies can no longer remove several health hits in the same render frame.
- Added a minimap target-bearing line and explicit `ROAD` versus `DIR` state. When the currently loaded local road graph cannot connect a long-distance mission target, the UI shows a direction indicator rather than drawing a false road route.
- Saved mission targets are reconciled against the new global POI index on load; legacy target IDs are discarded and reselected safely if they cannot be found.
- Commits: `1a8bf9c90dc6833ecaf598010108cfacd9969bc3`, `2d9ed85ccb08a9cacc5c7dc55cbf47347bc3190d`, `325969f500016122434c22f88cd574dacf9967d5`, `1708d835af309ad422d2214948d5ce188084498f`, `c8f474fc8c726f6341842deb447eca11946b894f`, `0b0b1e4b4577bd72f26de22e44092da3460e0d24`, `bf15121b86b83a7175b774b027951b7eb241c66e`, `a4ad935b00ead7e5efa9734c0d05e1744695ba6e`.
- These changes are newer than run #180 and must be validated by the next native CI run. The native workflow allows a running job to finish; newer pending runs may replace older pending runs in the same concurrency group.


## Streaming and district coverage hardening — 2026-12-08

- Added a background chunk-read worker for regional streaming. ZIP-backed chunk reads now happen off the OpenGL render thread; prepared data is applied on the GL thread, and stale requests are discarded if the player/mission target moved before completion.
- Mission-target changes now trigger chunk selection even if the player has not yet moved 700 metres. This ensures a newly selected remote mission chunk is prefetched immediately.
- Added a regression test proving that the remote mission target chunk remains in the desired set alongside nearby player chunks.
- Added `scripts/test-native-district-coverage.py` and a native CI step after boundary generation. It checks all 17 boundary units have indexed OSM POIs and the 30 campaign assignments include every administrative unit exactly as intended.
- Source data was independently inspected: 7,662 named POIs; all 17 district/city names match the campaign route, with non-zero POI coverage in each.
- Commits: `8a55d51b183bd5cfaaa3f43d3944978ea454255a`, `a4f6690417fc59c5dfb1c53494d95b1307310522`, `eeeafb0ea918e5800331ad3dc5c0b41c64a10014`, `14747d934296b88081ff3016cc677bf676f8cef1`.
- The background reader moves ZIP file I/O off the GL thread, but JSON parsing, geometry construction and GPU uploads are still synchronous. A further background geometry build/GL upload queue remains necessary for stable long-distance streaming.
- Latest native run #180 still had its emulator smoke-test step in progress at last check. Later commits and the new district-coverage CI step require the subsequent native run; do not mark them tested until then.


## Emulator CI timeout safeguards — 2026-12-08

- The full-region run #180 (`48042590033`) has remained in the Android emulator smoke-test step beyond the expected startup window; the step has not returned a final conclusion or artifact upload. It is not marked as passed.
- Increased the emulator startup wait inside `GameLaunchTest.kt` from 30s to 90s to account for first-time full-region ZIP verification, POI mapping and native geometry initialization.
- Added a 15-minute timeout to the emulator CI step and a 30-minute overall Android job timeout so future runs cannot hang indefinitely.
- Commits: `27399cca4dd6e53bf1e84fcf85236330c8d30025`, `86a60e83f7fbb6a248229eb605e7031e5c784b4b`.
- Native Actions run #197 (`48044625003`) is pending against the timeout-adjusted workflow and latest source. It should be checked after the older run #180 concludes.


## CI failure analysis and corrective changes — 2026-12-08

- Run #180 (`48042590033`) completed with failure only at emulator startup. Log evidence: emulator launched with `-accel off`, then exited with “Software CPU emulation (-accel off) is not supported” because `ANDROID_I_WANT_MY_TCG=yes` was not set. World-data validation, 17-boundary generation, full offline archive build, JVM tests and APK assembly all succeeded before this infrastructure failure.
- Runs #197 (`48044625003`) and #199 (`48044871052`) stopped at the new district-coverage step because `scripts/test-native-district-coverage.py` was created on the wrong branch. It is now committed on `android-native-game` (commit `935ca6f212c4bb93a0659a1355d30576833eebdc`) and strengthened with a global POI count check (commit `193fbc978cfa5937a321a358a8a38b2c3f25ac47`).
- Updated emulator action environment to `ANDROID_I_WANT_MY_TCG=yes` while retaining software acceleration, and kept the 15-minute emulator step / 30-minute job timeouts (workflow commit `ae56d28d96829a065dd344595ec51da44a4a2aba`).
- Native Actions run #202 (`48045197431`) is pending against the corrected script and emulator configuration. It must be checked for district validation, JVM tests, APK, emulator startup and artifact upload.


## Native performance telemetry — 2026-12-08

- Added live FPS, raw frame time and Java heap usage telemetry to the native renderer and HUD. FPS is computed from wall-clock frame intervals, not the simulation delta capped at 50 ms.
- Recorded total initial world-load time and background ZIP chunk-read time in `GameTelemetry` for future device profiling.
- Commits: `492ea41957cf86f17406b1f91a7cb0852bb51477`, `89c152e25ec4e2adca1e202e3458f00b20b42554`.
- These metrics are for diagnosis; no performance target is marked as passed until sustained testing on a physical Samsung device.


## Interior collision and regression-test correction — 2026-12-08

- Updated `InteriorEngine.canMove`: the floor slab is not treated as a blocker, while raised furniture and fixed interior fixtures now block player movement.
- Corrected the clinic furniture-count assertion in `InteriorEngineTest.kt`. The previous assertion counted all non-furniture structural objects and therefore failed despite the room having 20 furniture pieces.
- Added a regression test proving that a floor slab remains walkable, a raised fixture blocks movement, and a clear aisle remains traversable.
- Kept restaurant chair orientation unchanged after correcting an accidental parameter mismatch.
- Commits: `819d14bafdf45bac8e7adb18a5553e76d78dd69a`, `e8d92d2a07174cc4b4c53cc0543ebcf71dda4408`, `1e8f5eff0ae84fe9b698b7616e4ed1aa7f20922c`.
- Run #248 (`48059457043`, prior commit `ee29efea9391ec546ae4ff23bee9d7d00e154e41)) failed at `InteriorEngineTest.kt:17`: 69 tests ran, one assertion failed. Regional asset validation, boundary validation, district POI/campaign coverage and offline archive generation succeeded. APK task was stopped by the unit-test failure; emulator and artifact upload were skipped.
- Run #249 (`48090829312`, commit `819d14bafdf45bac8e7adb18a5553e76d78dd69a`) was in progress at the last check and predates the assertion correction.
- Run #251 (`48090906479`, current HEAD `1e8f5eff0ae84fe9b698b7616e4ed1aa7f20922c`) is pending and contains the corrected test. Do not mark the new code or APK as passed until this run completes, including emulator and artifact upload.
- Next: inspect #249/#251 conclusions and logs; then continue door/footprint interaction and move chunk parsing/mesh generation to background work while keeping OpenGL uploads on the GL thread.


## Procedural building access — 2026-12-08

- Added nearest-edge search to `BuildingSpatialIndex`. It uses the spatial grid to inspect only nearby footprint candidates, projects the player position onto each polygon edge, and computes an exterior approach point facing the player.
- Integrated generic footprint access into the on-foot interaction flow. A nearby mapped building can now open a generated residential interior even when it has no named OSM POI; named POIs retain priority and continue to select their type-specific interior.
- Added regression coverage for closest-footprint selection, search-radius rejection, exterior approach direction and multiple nearby footprints.
- Commits: `63c97aaed33cae4e81ae167cd4508a6803d17fd2`, `c9a40d7f4caca9fdf287fe0623ecde2b7e395975`, `c1c1c57d41b855bbeea73d12e89a012f6c422772`, `c57819529b43ad7dbf920e29d84f8b45e551db35`, `3dfc2914c83feb7ad6eece286fb26216b42ef75b`.
- This is procedural interaction against OSM building footprints, not verified real-world door data. Interiors remain generated room layouts and the renderer still uses primitive geometry.
- Run #255 (`48092344360`) was cancelled when a newer push superseded it. The latest commit does not yet have a confirmed CI result. Do not mark the new tests or APK as passed until a fresh run completes.

## Interior exit-lane regression — 2026-12-08

- Runs #257 (48093957696) and #258 (48093990650) both compiled the Kotlin source successfully but failed the same unit test: InteriorEngineTest.everyBuildingTypeGetsTwentyFurniturePiecesAndAnOpenExitLane (72 tests, 1 failure).
- Root cause: several room-specific fixed fixtures occupied the center route from the room spawn point to the exit. The test was correctly exposing a gameplay collision/layout defect, not a Kotlin compiler problem.
- Repositioned/split bank counters to leave a central passage; moved clinic beds, school desks and museum display fixtures away from the central aisle; split the public-service desk into two side counters.
- README now documents the complete intended open-world gameplay scope, current control mapping, honest implementation states, acceptance criteria and the distinction between geographic source data and generated gameplay.
- Fix commit: 13900c61b84b1e30c1da03233e63d8a57e0587f8. Documentation commit: 7f69082ab941fe0fb49d5d5320e5d9384fe97bb8.
- Native CI run #259 (48095217337) was in progress after the interior fix. The interior fix is not marked passed until JVM tests, APK assembly, emulator smoke test and artifact upload finish successfully.

## Crouch / stealth foundation — 2026-12-08

- Added a dedicated hold-to-crouch touch zone and EGIL HUD control. Releasing the touch pointer restores standing movement; cancel events clear the held state.
- Crouch speed is 1.55 m/s versus 3.6 m/s walking and 7.2 m/s sprinting. Hostile chase awareness radius is reduced from 34 m to 18 m while crouched.
- Player primitive silhouette lowers while crouched. This is a functional gameplay foundation, not a finished character animation or full stealth system; civilian reactions, cover, prone, noise propagation and line-of-sight perception remain incomplete.
- Added JVM tests for movement speed and awareness range. The changes require the current native CI run before they can be marked verified.
- Commits: c165886d547b9fd3602c954c70582cb5519e84fc, 68c7b1f469a2c87e478e824b859370ca48787053, 3616d697612491e19d9ff0311cbc9670853f7096, 617212c16948770effe9a95170498292faf1d66b, 4fb16e72a8e73cbb54c07835bb0679d1d5e167c7.

## Stamina and sprint management — 2026-12-08

- Added a deterministic stamina model: sprint drains 24 stamina units/second; walking restores 11/s; standing still restores 16/s; crouching restores 18/s. Frame delta is bounded to prevent large simulation jumps from corrupting state.
- Sprint now stops when stamina is exhausted and is gated consistently in outdoor and interior movement. HUD displays a separate stamina meter alongside health.
- Added JVM coverage for sprint drain, exhaustion, recovery, crouch recovery, invalid values and large frame deltas.
- This remains a simple stamina foundation; animation blending, fatigue effects, injuries, swimming breath and equipment weight are not yet integrated.
- Commits: 5b535abd5486372f5fad172575c09a073c71472c, 12a0ef0c7c1084e91e058052d2aff70945e78b3b, 08d02a6e1bb0e6a2c32878ceff584a7e72306c15, 31b1d95038ebaa9e353bd7879caee26cb8d78e34, 69546a389358eac183f621d60be9b08c1fbdf00f, 1fb392352203c244f3be571adbbbf0714811c5cb.

## Renderer depth and daylight response — 2026-12-08

- Cube-based world objects now carry per-face shade values in an interleaved vertex buffer, adding consistent top/side/bottom tonal separation without multiplying each object into six draw calls.
- Basic ambient intensity now follows the existing daylight cycle, affecting static meshes and box objects together.
- Static regional terrain/building meshes still use flat colors; this is a modest readability/depth improvement, not PBR, authored textures, real-time shadows or photorealism.
- Renderer change commit: d5b5afa1a5762854231fa907576372ccd07501b5. Await native CI/emulator verification before treating it as validated.

## Follow-up diagnosis of remaining interior corridor failures — 2026-12-08

- Run #259 (48095217337) still failed the same aisle test after the first layout correction. The test was still exercising shop and residential layouts whose central counters/seating obstructed the spawn-to-exit route.
- Split the shop checkout counter into two side counters and moved the residential seating fixtures to the room sides, preserving the central passage. Commit: 82ec4fcbbeb5933c16cecde200e84b0920377d1e.
- Later run #265 (48095977049) was queued after this fix; run #271 (48096267920) includes the crouch and stamina implementation and is being used for the next validation. Run #272 (48096517482) includes the renderer shading change. All remain unverified until final CI conclusions and artifact evidence are inspected.

## Vehicle exit collision safety — 2026-12-08

- Added VehicleExitPlanner. It checks side, front, rear and diagonal exit candidates against building collision before placing the player outside a vehicle.
- If every candidate is blocked or the vehicle pose is invalid, the player remains in the vehicle and receives a clear notice instead of being moved through a wall or into a building.
- Applied the same safe-exit path to ordinary dismount and mission-triggered dismount.
- Added JVM tests for first-clear candidate selection, all-candidates-blocked and invalid coordinates.
- Commits: caa4fb4511bf9e5268cfed83f68ca94f46f9bed7, e868536f5424a020a292bff937a2a30ea9571444, 73d0cc8db7c2cb5ae89c98a35127343ae0583e9d.
- Run #271 (48096267920) passed Kotlin compilation and APK assembly but still failed the residential layout-variation test after the first aisle correction. The residential side fixtures now retain deterministic variant offsets while preserving the center exit lane (commit e4d6353218dc5ab8988cd8491be7d687ca07eddd). Run #277 (48096975427) is queued to validate the complete current code.

## Player locomotion animation foundation — 2026-12-08

- Added gait-driven arm and leg swing, body bob and subtle idle breathing to the player model. Sprint uses a faster/larger gait; crouch uses a lower silhouette and reduced limb motion.
- Added optional local pitch rotation to box transforms so limbs can swing without changing existing world-object draw calls.
- This is still a procedural cuboid character rig, not a skeletal mesh, motion-capture animation or production character asset. CI and emulator verification are pending.
- Commit: 21fa7cba50658bdc5e18aed10c42a24b63e173a0.

## Planetary simulation and time systems — 2026-12-08

- Added `WorldClock`: 24 real minutes per in-game day, 60 simulated seconds per real second, bounded frame deltas, HH:MM clock and day indexing. Clock state is persisted in `GameSaveData`.
- Replaced the previous 240-second lighting loop with solar elevation based on time of day, latitude and axial tilt. Seasonal temperature, snow/rain probability and deterministic six-hour weather slots now feed the HUD and sky cloud tint.
- Added `SolarSystem` with approximate J2000 Keplerian elements for all eight planets, an iterative eccentric-anomaly solver, inclined 3D orbital transforms, a simplified inclined/eccentric lunar orbit and synodic illumination phase, plus seasonal model and transit estimate helper.
- Added `GlobeProjection` for latitude/longitude to spherical Earth coordinates, inverse conversion, altitude and daily rotation transform. It is not yet a rendered globe or full global terrain dataset.
- Added `SpaceflightSystem` launch checks and ascent/orbit/transit/approach/landing/abort phases with representative nominal mission durations. This is a tested simulation foundation, not yet connected to a physical launchpad, rocket vehicle, spacecraft cockpit, orbital rendering or interactive planet travel.
- Added unit tests for clock, orbital positions, lunar phase, globe coordinates, solar elevation and spaceflight transitions. Weather is deterministic and currently changes visual sky tint only; precipitation particles, wind, snow accumulation and ground wetness are not yet implemented.
- Main code commits: 9036d6ebc497172d1b06d6cd7b09b8c86c821a4b, ba8ea20025f9e3fb312bd6664298945966bfd622, 84f944e93a0f78aebdb0b6ce0f1ab1d599cf8a9b, 5ee9c0deacd9a905544b7724af49e4d3c32884ca, b77dec8a267b43023f89267ddc083d2aa227bcb6, bb9ca9a3ecdb0d9ca7ef12ad10b34d2b72434614, f05ac0977520b0866000a0736e85557d818953a2.

## Solar-system overview UI — 2026-12-08

- Added a KOINOT touch control to open a schematic solar-system panel. It plots the eight planets on logarithmically compressed orbit rings using the current simulated orbital day, lists planet names and displays lunar illumination and representative transit times.
- The panel is a 2D Android Canvas schematic; it is not a 3D globe, textured planetarium, interactive planetary landing map or connected spacecraft cockpit.
- Moon heliocentric position now combines Earth's orbit with the Moon's geocentric orbit; lunar illumination is phase-corrected so the model starts at full illumination and reaches new illumination at half the synodic approximation.
- CI run #304 (48102504402) queued for the current solar-panel and orbital changes; compilation/test status pending.
- UI and orbital commits: d9d8cb3313f28b9cba859d4ee2688dc6c1a3f4ef, 2cc0595c472a386394498b413c1e987cfd20459d, cec67ca3cd26efe1ddbe23e18409e04d7164fdbb, e5100172a6a7d3d187adcff520faf2f429cf42d5.

## Rotatable Earth overview — 2026-12-08

- Added a YER view within the KOINOT panel. It projects latitude/longitude graticules onto a shaded sphere, rotates from horizontal touch dragging, and marks the Karakalpakstan reference coordinate. The detailed world dataset remains regional; no other continent map tiles or buildings are fabricated.
- This is a 2D orthographic Canvas globe representation driven by spherical Earth coordinates, not yet a true 3D OpenGL sphere with texture, terrain, clouds, atmosphere or zoom-to-ground streaming.
- The KOINOT panel can switch between the solar-system orbit schematic and Earth globe. Panel rendering stops continuous HUD invalidation while open to avoid unnecessary repeated globe-grid allocations.
- Commits: 9c2f2ec555e30d4f73512fe3a2a37085f0587214, 944f13ed116b2e6a58bbfeb9078b9ac7d2b31b3c.
- Recent CI runs #293, #297 and #299 were cancelled before providing test evidence; run #304 was also cancelled. The latest globe/solar panel source therefore remains unverified by CI until a non-cancelled build completes.

## Rocket and orbital physics foundation — 2026-12-08

- Added `OrbitalMechanics` for Earth, Moon, Mars, Venus and the outer planets: Newtonian gravity by altitude, circular orbital speed, escape velocity, orbital period, exponential atmospheric density approximation, drag acceleration and ideal Tsiolkovsky delta-v.
- Added unit tests for Earth/ISS/Moon/Mars gravity and velocity ranges, atmospheric drag falloff, escape speed, orbital period and invalid input rejection.
- Launch gating now rejects invalid geographic coordinates, non-finite weather values, precipitation above threshold, poor visibility and high wind. The weather model can produce deterministic storm conditions.
- The rocket equation and gravity calculations are not yet coupled to a thrust/mass/fuel time-step simulation, an actual rocket vehicle, launch pad, flight controls, spacecraft camera or landing terrain. Those are the next integration tasks; current phase transitions remain a simplified flight-state model.
- Commits: e334f82ff9131d6396a38b3e2649f1a07b31981a, f52f89130c04b501c6e74d14de73e98cdd6dddcc, 470a7ee5343094a3cfbd53884e67e16cf5a4581e, 65458e515507b769695b506df3172f98bd2ed507, b0f2fd130143d607c838ba48b4b7e5ead9d8dae7, 54b0a3c7f2172ad9278022fe5414e958442dc1a3.
- CI run #311 (48103710428) was cancelled before any job was created; no current build/test pass is claimed. Earlier runs #293–#310 were also cancelled without a test result. The latest code is committed, but needs a non-cancelled native CI run before APK/test verification.

## Rocket ascent dynamics — 2026-12-08

- Added `RocketFlightDynamics` with SI-unit thrust, dry/payload/fuel mass, specific impulse, throttle, pitch-from-vertical, altitude, vertical/horizontal velocity, downrange, gravity, atmospheric drag and fuel depletion.
- The integrator bounds each time step, clamps throttle/pitch, prevents negative fuel, rejects non-finite/invalid states and detects ground contact. Abort is terminal except a landed vehicle remains landed.
- Unit tests cover liftoff, no-thrust ground contact, fuel bounds, invalid inputs and abort/landing terminal behavior.
- This is a standalone physics foundation. It is not yet wired to an in-world launchpad, rocket mesh, staging/separation, gimbal controls, guidance computer, orbital insertion, re-entry heating, parachutes or landing control. Those must be integrated before claiming playable rocket travel.
- Commits: 2ba0df9f622a5d37d4a073491f98d404008fb03b, 4b4385837137a96c1674171804e2809948d39d8d.
- CI run #313 (48104065285) was cancelled before jobs started; no compilation or unit-test pass is claimed for this iteration.

## Weather visual feedback — 2026-12-08

- Added deterministic screen-space snowflakes, rain streaks and wind/dust streaks driven by the weather state. The effects are not random; they appear only when the seasonal six-hour weather model selects snow, rain or storm.
- The current effect is a HUD overlay. It does not yet collide with terrain, accumulate snow, wet roads, affect vehicle traction, reduce pedestrian visibility through a 3D particle volume or influence tree/building physics.
- Commits: 323ce5be8323365684fa1ff73a8bcd2ed61eb94d, ffa94eafc7fe86c127b3097ee93a10fd78ad760a.
- CI run #316 (48104305571) was queued for this weather rendering update; it has not yet produced a non-cancelled job result.


## Keplerian planetary motion — 2026-12-08

- Replaced circular-orbit positions with approximate J2000 Keplerian elements for Mercury through Neptune: semi-major axis, eccentricity, inclination, longitude of ascending node, argument of periapsis and epoch mean anomaly.
- Added iterative Kepler-equation solving with bounded iterations and invalid-element guards. Positions are returned in 3D ecliptic coordinates.
- Moon motion now uses a separate inclined/eccentric geocentric orbit combined with Earth's heliocentric position. Illumination phase uses the 29.53059-day synodic month rather than the 27.321661-day sidereal orbital period.
- Tests cover solver residual, Earth perihelion and aphelion radii, Mercury inclination, invalid orbital elements and lunar motion/illumination.
- This remains an approximate two-body educational model. It does not include perturbations, precession, barycentric corrections, relativistic effects or high-precision ephemerides. The on-screen solar system remains schematic.
- Commits: 5c7c1899cee18799625dcb46d549c41a378e338a, 5b01ffb938b969cde0a9b47e71b3651c7e7241f5, f42c88d52c43978f29feb94a2f9b401204481238, ca50e7ea839fb8d45a12d4d2b316a678acd03a70, 0defde86c14125fd15e8dc68ac38367b63243a07.
- CI run #317 (48117067952) completed native unit tests and APK build successfully; Android emulator smoke test was still running at last check. Runs #318–#321 were cancelled by subsequent rapid pushes. A final run for the latest documented branch head is required before treating the Kepler update as verified.


## 2026-12-09 — emulator CI failure and APK preservation

Run #334 (`48132933219`, commit `102d72586c2ba66e8f5515a77dcde80000a7e56b`) passed real-world asset validation, all 17 district/campaign coverage checks, full offline world archive generation, JVM tests and APK assembly. Emulator setup then failed before instrumentation tests because the API 35 Google APIs x86_64 system image download could not be read (`Error reading Zip content from a SeekableByteChannel`). This was an SDK image provisioning failure, not a game assertion failure. Artifact upload was skipped.

Corrections committed to `android-native-game`:
- `a34c9cf5d688979cc940faa2e645b406d0a692d3`: emulator uses the base Android `default` image rather than the unnecessary `google_apis` image; API 35 remains.
- `3e71f0e6ec8078aeb55df3588e1b5948e57d26bd`: workflow uploads a separately named `SINNAQ-native-debug-apk-candidate` after APK assembly and before emulator boot. Candidate is not emulator-verified. The normal `SINNAQ-native-debug-apk` upload remains after passing emulator tests.
- `5953f87d34c655b879565a1d736c73729feccd8f`: resume documentation updated.

Run #335 (`48245676971`) tests the base-image correction; at the last check its regional validation and world archive steps had passed, while Gradle build/test was still in progress. Run #336 (`48245737052`) was queued and includes the candidate-artifact fallback. No new verified APK is available yet. PR #2 remains open and unmerged. Physical Samsung Galaxy S22 Ultra QA remains outstanding.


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


## 2026-12-09 — humanoid presentation and smooth solar lighting

- Added a shared procedural humanoid renderer for the player, pedestrians, hostile NPCs and the interior player avatar. The model now separates torso, pelvis, neck, head, hair, eyes, ears, upper/lower arms, legs and shoes; walking/sprinting gait and body bob are applied, and NPC clothing/skin palettes vary deterministically by NPC category/seed.
- Added distance-based avatar detail reduction: nearby pedestrians receive facial landmarks and full part detail; distant pedestrians use a lower-cost silhouette. Pedestrians beyond 105 m are not drawn.
- Added SolarLighting.evaluate: solar elevation is calculated from day-of-year, local hour and Nukus latitude; smoothstep transitions model sunrise/sunset, civil twilight, moonlight contribution and sky/ambient response. Renderer now uses the shared lighting state instead of a hard daylight cutoff.
- Added JVM coverage for sunrise/daylight progression, twilight response, bounded lighting and moonlit versus moonless night.
- Consolidated emulator launch and regional-world assertions into one ActivityScenario to avoid repeated expensive world bootstraps. World-load assertion deadline is now 240 seconds.
- Commits: 7a17706317494a3016a9e6ee3bb9f83658b3dbf9, 25b1b8904d677952b1d8eb9975b47fd08eccc95e, 352581d105303e9a058a6766c20b1a524869ab24, 67d10f208b682e0007abb6cfba14ec1aef76c351, 30fca2e09c72f1708d07bf3cda74e8af0d0bec7b, a2a0602f1067fd13b4f2f8979c1f76acb57a333e.
- CI run #345 (48309619947, commit a2a0602f1067fd13b4f2f8979c1f76acb57a333e) is pending. Earlier run #339 (48249823522) passed asset validation, 17-district coverage, offline archive generation, JVM tests and APK assembly; its emulator suite booted, completed 2/3 tests, then timed out after 25 minutes. No emulator PASS or final verified APK is claimed from #339.
- Accuracy boundary: current humanoids are articulated collections of low-poly boxes, not authored skinned character meshes or skeletal animation rigs. Facial landmarks are minimal. Solar response currently changes ambient intensity and sky color; physically based materials, directional shadow maps, volumetric atmosphere, realistic cloud lighting and dynamic street lamps remain future work. Do not describe these systems as photorealistic.
- Next: inspect run #345; fix any compile/unit/emulator failures. Then add true character mesh/rig assets and animation state blending, improve building facade/roof/window/door geometry and selected interior layouts, and profile full-region streaming on physical Android hardware.


## 2026-12-09 — building entrance and rooftop details

- Mapped building facade generation now adds a street-facing entrance panel on the longest polygon edge when the edge is wide enough, alongside the existing generated window panels. This is a visual facade cue; it does not claim the OSM source contains verified door locations.
- Larger multi-storey footprints now receive a small rooftop utility housing to reduce the uniform flat-roof silhouette. Small buildings are left unchanged to avoid unnecessary geometry.
- Commit: 22a7e14ce7d300c0fe82f2402e90214ab80c48d3.
- Latest Android workflow run #347 (48310127754) is pending against this commit. Run #345 was superseded/cancelled by later pushes; no CI or emulator PASS is claimed for the avatar, lighting or facade changes yet.
- Next: wait for a non-cancelled run #347; inspect compile/unit/emulator output. Continue with material variation, real door/entrance spatial metadata, more detailed interiors and performance profiling only after the current geometry changes are validated.


## 2026-12-09 — road-aligned night street lamps and CI regression fix

- Added a cached local street-lamp renderer that samples the loaded real road paths, offsets lamp posts to the roadside, selects up to 10 nearby lamps and refreshes the cache every 2 seconds. Lamp heads use an emissive color path at night; posts remain ambient-lit. This is a visible night-light prop system only: it does not yet cast dynamic shadows or illuminate nearby world materials with physically based point lights.
- Fixed the failing solar regression test after CI #347: the original test sampled 06:00 at the June solstice in Nukus, when the smooth daylight curve had already saturated to full daylight, so noon was not greater than sunrise. The test now compares 04:00 pre-dawn with 05:00 sunrise. This is a test sampling correction, not a change to the solar model.
- Commits: `3fc78c7a17963419906e6dd43f0769118d614ad8` (test correction), `78ef6f1c7c6815edf87369aa7396fce5b50bd4b4` (street lamps).
- CI #347 (48310127754) failed only in JVM unit tests: 108 tests ran, one failed at `CelestialSimulationTest.kt:96`; regional data checks, district coverage, offline archive creation and Gradle APK packaging completed. Emulator and artifact upload were skipped because the unit-test task failed. The failure was the saturated-time assertion described above.
- Latest commit now includes both the corrected regression test and street-lamp renderer. Next verify unit tests, APK assembly, emulator smoke tests and final artifact upload. Do not call the candidate/release verified until all workflow gates pass.


## 2026-12-09 — weather rendering and save-data hardening

- Added batched local precipitation rendering in the native GL renderer: rain, snow and dust/sandstorm particles are generated deterministically around the player and submitted through one dynamic line-buffer draw per frame. Particle counts are bounded (84 rain, 54 snow, 64 dust) and the reusable direct buffer is preallocated to avoid per-particle draw calls and unbounded allocations.
- Added a dedicated dynamic weather VBO created with the GL context. Effects are local-camera visuals driven by the current deterministic weather state; no network/weather API is required.
- Hardened local save sanitization: story flags now accept only bounded alphanumeric/underscore/hyphen/colon/dot identifiers; POI IDs reject control characters; both collections are trimmed, deduplicated, sorted and capped at 64 entries. This protects local save parsing from malformed or oversized identifiers. Android app manifest already disables backup and cleartext traffic and declares no INTERNET permission.
- Added regression tests for malformed control characters, invalid story-flag syntax and oversized save identifiers.
- Commits: `f68b983880d9030c42cbfe524fefb2c28fc6ae63` (weather renderer), `f4161d90567ad047b8354994edc051a47f57a393` (save sanitizer), `dc1fa4f6ca582543b457391ac93bf9ccb26a9843` (test construction fix).
- These commits are queued behind the existing native workflow runs. No test or APK verification is claimed yet for the weather/save changes.
- Next: confirm queued unit tests and emulator smoke test, then continue authored character mesh/rigging, material/lighting pipeline, expanded interiors, NPC schedules and vehicle traffic. Profile sustained performance on real Samsung hardware before any release claim.


## 2026-12-09 — CI #348 dependency mirror rate limit

- Run #348 (`48328543663`, test-fix commit `3fc78c7a17963419906e6dd43f0769118d614ad8`) completed FAILED before unit tests could execute. Exact root cause from Gradle logs: Maven Central returned HTTP 429 Too Many Requests for multiple transitive Android Gradle Plugin dependencies (14+ artifacts); no Kotlin compiler error or test assertion was reported in this run.
- This is an external dependency-resolution rate limit, not evidence that the solar test correction failed. Retry is queued in subsequent run(s); current queue includes #349 (street-lamp commit) and #353 (weather/save-security test commit). Verify the newest run after the queue advances.
- Do not interpret #348 as an app-code regression and do not claim build success from it.


## 2026-12-09 — organic humanoid mesh primitives

- Added a reusable shaded UV-sphere mesh (10 latitude × 14 longitude segments) and ellipsoid draw path in the OpenGL renderer. Humanoid head, neck, hair cap and lower-arm/forearm elements now use rounded mesh primitives instead of all-box geometry; torso/clothing and remaining articulated parts keep the existing low-cost segmented representation.
- Sphere VBO is created once with the GL context and reused for every avatar; no per-frame mesh allocation is introduced. This improves silhouette/readability but remains procedural low-poly geometry, not a photorealistic skinned character or full skeletal rig.
- Commit: `1f4fdc159381e25d2a9b6c2fac401a5ec8ba576a`.
- This commit is queued for native Android compile/unit/emulator verification after the current workflow queue. No visual or device-performance PASS is claimed yet.


## 2026-12-09 — ambient NPC daily routines

- Added `NpcSchedule`, an offline deterministic local-time schedule table: schools/kindergartens 07:00–18:00, shops/markets 07:00–22:00, cafes/restaurants 08:00–01:00, residential ambient activity 06:00–22:00, and general public activity 06:00–23:00. Invalid hours safely default to midday and hour values wrap across midnight.
- Pedestrians now return toward their source POI after closing time and rest there; inactive distant pedestrians are culled from rendering while nearby resting NPCs remain visible. Existing collision and 13 m wander radius remain in place.
- Added JVM tests for opening hours, midnight wrap and invalid-time fallback.
- Commits: `3efe1efeb7e2653e289bad7ddc4417b29d56a6cd`, `08a95ebcb567ac607837e024b62813090203793d`, `8f630c77fffea9751a7187a7b6f8a3f099431f34`.
- CI for these changes is queued after current native workflow runs. No emulator/device pass is claimed yet.


## 2026-12-09 — ambient road traffic

- Added a lightweight local traffic layer driven by loaded road paths: up to four ambient cars are selected from nearby road polylines, move along the actual path geometry at bounded speeds and are rendered using the existing native vehicle mesh. Traffic refresh is throttled to 12 seconds; empty nearby-road results do not trigger per-frame rescans.
- Player vehicle movement now brakes when a traffic car is within 2.8 m; on-foot movement is blocked within 1.25 m to avoid obvious vehicle overlap. Cars farther than 180 m are removed from the local simulation.
- This is a first ambient-traffic foundation. Traffic lights, lane-level routing, overtaking, junction priority, pedestrian crossings and vehicle-to-vehicle damage are not yet implemented.
- Commits: `bb54194283dbf338e49da2e5cadd27a185a76e54`, `b2bb43a9ed3a59878c7c0a71f988cb715de7dadd`.
- CI is queued behind previous runs; compile, unit, emulator and sustained-device performance remain unverified for this addition.


## 2026-12-09 — vehicle night lamps and pedestrian traffic avoidance

- Player and ambient traffic vehicles now render warm emissive front lamps after dusk and red rear lamps. Headlamp geometry follows each vehicle yaw; the visual lamps are not yet a projected beam or dynamic road illumination.
- Ambient pedestrians now avoid moving traffic within a 2 m local safety radius, both during daytime wandering and when returning to their POI after closing hours.
- Commit: `a74171f2b07646d1fe76193fa97994bcf521964b`.
- CI is queued; verify all recent renderer changes together before treating traffic/weather/lighting as stable.


## 2026-12-09 — user-selectable graphics presets

- Added persistent LOW / MEDIUM / HIGH graphics presets to native game settings. The selection is stored locally and exposed through the settings panel.
- Presets bound local render budgets: pedestrian draw distance 65/85/105 m with progressive humanoid detail; nearby traffic 2/3/4 cars; street lamps 4/7/10; weather particles at 50%/75%/100%. These are deterministic budget caps, not measured FPS guarantees.
- Commits: `b32e55f51a31d8f675d304cfcca01cfe2ba9e35c` (settings), `97e370d01d48dc9ba8cb3a4cec9f38d40e727f09` (HUD), `d7058874ceccf84480d5e2398e2b303323def1d0` (renderer budgets).
- Latest renderer/settings changes are queued for CI. Physical-device performance and thermal testing are still required before recommending a preset as optimal.


## CI #349 checkpoint — unit tests and candidate APK passed

- Run #349 (`48328742702`, commit `78ef6f1c7c6815edf87369aa7396fce5b50bd4b4`) completed map validation, ADM2/district checks, offline world archive generation, native unit tests and APK assembly; candidate APK upload succeeded.
- Android emulator smoke tests are still in progress. This is not yet a fully verified APK and does not include later weather, save-data hardening, humanoid sphere mesh, NPC schedules, ambient traffic, vehicle lights or graphics presets.
- Latest queued run #363 (`48331193417`, commit `d7058874ceccf84480d5e2398e2b303323def1d0`) includes the latest graphics preset changes and their ancestor commits; inspect it after the active emulator run advances.


## 2026-12-09 — weather particle blending refinement

- Weather particle density now scales with both precipitation intensity and selected graphics quality. The dynamic rain/snow/dust line pass enables standard alpha blending for translucent atmospheric streaks and disables blending immediately afterward to avoid leaking GL state into world rendering.
- Commit: `3509364c609bd756ca9ff4f00f75776516fbb510`.


## 2026-12-09 — graphics budget profiles centralized

- Extracted LOW/MEDIUM/HIGH render budgets into pure `GraphicsProfiles` data: pedestrian draw range, traffic cap, street-lamp cap, weather particle scale and near/mid character detail. Renderer subsystems now consume the same profile instead of duplicating quality-level conditionals.
- Added JVM tests verifying monotonic budgets and clamping invalid quality levels.
- Commits: `6f066171fd24a26b7ad2225667294045923f4e29`, `07257dc5f090b52e69cac4757e54f8fc4811281a`, `86a438e1addba1fb5932eaf3a4e6046f3b603063`.
- CI remains queued behind the emulator workflow. No build/test pass is claimed for this refactor yet.


## CI #349 candidate APK metadata

- Candidate artifact: `SINNAQ-native-debug-apk-candidate`.
- Size: 24,093,078 bytes.
- SHA-256 (artifact ZIP digest): `fa72c315b664ebfcff73555924c2419cc5e6207d5f827e33580843e9ca2e1117`.
- Artifact is retained on run #349 but remains unverified until emulator smoke tests and final artifact upload complete. It is an earlier commit and not the latest feature set.


## 2026-12-09 — road graph spatial indexing and CI recheck

- Rechecked native workflow run #349 (`48328742702`, source commit `78ef6f1c7c6815edf87369aa7396fce5b50bd4b4`): geographic validation, all district/POI checks, offline world archive, JVM unit tests, APK assembly and candidate artifact upload passed. The emulator smoke-test step later failed after running for about 25 minutes; the job did not upload the final verified APK. The precise assertion/timeout detail is not available from the exposed job response, so no more specific root cause is claimed.
- Run #367 (`48331842959`, commit `86a438e1addba1fb5932eaf3a4e6046f3b603063`) has passed regional data checks, world archive generation, unit tests, APK assembly and candidate APK upload; emulator smoke tests were still in progress at the last check. It does not include the road-graph optimization committed afterward.
- Optimized `RoadGraph` nearest-node snapping with a spatial bucket index. Route endpoint snapping now checks only nearby buckets instead of scanning every road vertex in the full regional graph. The graph rebuild clears bucket state; non-finite coordinates are rejected; ties are deterministic; maximum snap distance remains enforced.
- Expanded `RoadGraphTest` for bucket-boundary snapping, non-finite and distant coordinates, and rebuilding without stale spatial entries. Existing connected/disconnected route and large-grid tests remain.
- Code commits: `437bd3ae96a7b9fd07ba83c1ce58cd7afaf7b95a` (spatial index), `b7f7db3ebf2cc529cabe65abfbe4d55bf8953dbd` (regression tests), `d5fb36a42b0d6d9b930a875ceeb639e8f79e94be` (test expectation correction).
- The latest changes require a fresh CI run. Do not claim the spatial index, latest full code head, emulator, or APK is verified until that workflow completes. PR #2 remains open/unmerged; physical Samsung Galaxy S22 Ultra QA is still outstanding.
- Remaining systemic work: connect road routing to mission GPS and NPC path-following, implement junction/lane rules and crosswalks, add adaptive quality with hysteresis and persistence tests, improve material/lighting pipeline and character rigs, expand selected playable interiors, then profile long-distance travel across districts on a physical device.


## 2026-12-09 — district lookup and route calculation performance

- Further inspection of CI #349 logs confirmed the emulator booted and Android instrumentation started. One of two tests completed; the remaining test did not finish before the 25-minute emulator-step timeout. The workflow log did not expose a failing assertion or crash, so this is recorded as a test stall/timeout rather than a confirmed app assertion failure.
- `DistrictBoundaryIndex` now precomputes bounded coarse lookup rings (up to roughly 512 points per source ring) for high-volume POI-to-district assignment. Queries near the approximate boundary fall back to the original full-resolution ring; the original district geometry remains unchanged for map rendering and boundary QA. Added a detailed-polygon regression test for interior, edge-near and outside points.
- Road route A* requests now run on a dedicated daemon executor rather than inside the OpenGL render loop. The road graph serializes rebuild/query access; GL buffer updates remain on the render thread, and stale route results are discarded if the player moved or the target changed while routing ran.
- Commits: `f570dd18808ebbbefecc84b44ea98b5ccfbc9f99` (synchronized graph), `edb0cf7be572454d7d39db194ba9fa948c862b73` (background route), `b74a0401273b60c2aa4481a0c54b753362c4ba72` and `5d57a9a3e18c6a1b4ffbd0092e4c3824a1520285` (district lookup optimization), `83dc83499eae82b64305717df1ab793e8f1ffe02` (district lookup regression test).
- Run #367 (`48331842959`) remained in progress at the last status check, with the emulator step active. Latest code commits after its source SHA require a fresh workflow; the pending newest workflow must be checked after #367 finishes.
- The full regional world parser/mesh builder still performs substantial work from the GL update path after bootstrap. This remains a likely source of frame starvation and is the next architectural bottleneck to isolate: move per-chunk CPU parsing/mesh generation off the render thread and keep only GPU uploads on GL, with bounded incremental application and progress telemetry.
- No emulator PASS, final APK verification, physical-device QA or release readiness is claimed.


## CI #367 — regional emulator timeout confirmed

- Run #367 (`48331842959`, commit `86a438e1addba1fb5932eaf3a4e6046f3b603063`) failed only at the 25-minute Android emulator smoke-test step. Geographic checks, all 17 district/POI coverage checks, 13,566-chunk offline archive generation, JVM unit tests, APK assembly and candidate artifact upload completed successfully.
- Emulator logs: Android instrumentation started two tests; 0/2 initially, then 1/2 completed. The remaining test did not complete before the 25-minute timeout. No explicit assertion failure or application crash appeared in the captured tail. The native asset validator reported 3,068 roads, 10,697 buildings, 143 waterways, 3,759 places, 2,704 terrain samples and 13,566 manifest chunks; source bundle input was 124,288,603 bytes.
- The repeatable long-running section is the full regional world launch/load path. This supports moving CPU-heavy parsing and geometry preparation off the GL thread rather than relaxing coverage assertions.

## 2026-12-09 — background world mesh preparation

- Refactored regional world loading so JSON chunk parsing, terrain/road/water/building geometry generation, building spatial-index population, district boundary mesh preparation and road graph construction run on a dedicated CPU worker.
- The OpenGL render loop shows a loading frame while the worker prepares the world; only GPU buffer creation/upload and final telemetry publication occur on the GL thread. World-loaded is set only after the prepared geometry has been uploaded.
- Direct FloatBuffers are now created on the CPU worker before handoff, reducing CPU conversion work on the GL thread. GPU upload remains on GL as required by the OpenGL context.
- Commit `3316842f296e07eb4c62e7ab35cd4414618d8f18` moved parsing/mesh preparation to the worker; commit `b3e6fde94fbe9f3565a37eab4cc0e296441b7146` moved direct buffer preparation to that worker.
- Run #376 (`48340726521`, commit `3316842f296e07eb4c62e7ab35cd4414618d8f18`) was in progress during Android SDK setup at the last check. Run #377 (`48340849321`, commit `b3e6fde94fbe9f3565a37eab4cc0e296441b7146`) is queued behind it and contains the direct-buffer refinement. Verify unit tests, APK build, emulator launch and final artifact for #377 before claiming the latest implementation is stable.
- If worker preparation fails, the error is surfaced through the game notice and worldLoaded remains false; no fake success state is emitted. The new asynchronous architecture itself is not yet CI-verified.


## CI #376 — background world preparation compile/unit gate

- Run #376 (`48340726521`, commit `3316842f296e07eb4c62e7ab35cd4414618d8f18`) passed bundled map validation, 17-district/POI checks, offline world archive generation, native JVM unit tests, debug APK assembly and candidate artifact upload.
- Android emulator smoke tests are now running; final artifact upload is pending. Candidate APK is not yet emulator-verified.
- Run #377 (`48340849321`, commit `b3e6fde94fbe9f3565a37eab4cc0e296441b7146`) is queued and includes the follow-up that prebuilds direct FloatBuffers on the CPU worker before GL upload.
- Continue polling #376 emulator. If it passes, inspect #377 after it starts. If it times out again, capture logs and check whether worldLoaded telemetry advances after CPU worker preparation; do not weaken full-region assertions.


## 2026-12-09 — startup bottleneck isolated: eager district assignment across global POIs

- CI #377 (`48340849321`, commit `b3e6fde94fbe9f3565a37eab35cd4414618d8f18`) completed JVM tests and APK assembly but Android instrumentation failed: `launchesNativeGameAndLoadsOfflineRegionalWorld` timed out after 240 seconds with `chunks=0`, `failed=0`, `loadMs=0`. The second asset-presence test completed. Regional mesh preparation had not started; this is earlier than the CPU mesh worker.
- Startup source review found that bootstrap eagerly called district point-in-polygon lookup for every item in the global POI index before publishing the pending bootstrap. This was unnecessary work on the critical path.
- Changed bootstrap and world build to keep the global POI catalog in raw indexed form. District lookup now occurs only when a mission POI becomes the active target; player district remains updated through the existing periodic location lookup. No district geometry or coverage data was removed.
- Commit: `a14e5159788461289ba0e42346214c8691078125`.
- CI #376 (`48340726521`) separately failed while installing the instrumentation APK after repeated ADB startup exit-code-1 messages; no application assertion was reached on that run. #377 reached instrumentation and exposed the 240-second startup timeout.
- Next: verify the new run; confirm bootstrap publishes chunk metadata promptly, world build starts, and all regional assertions pass. If still slow, add per-stage startup timings around manifest/archive verification, district GeoJSON parse, global POI read, and chunk read. Keep full regional assertions intact.


## 2026-12-09 — open-road traffic continuity and per-frame cost

- Added `TrafficPathMotion` so ambient cars follow the selected OSM road polyline and reverse direction at open endpoints instead of teleporting from the last vertex to the first. Movement can cross multiple short segments in one update and keeps a continuous position/yaw state.
- Added four JVM regression tests covering endpoint reversal, reverse travel, multi-segment movement and invalid/short paths.
- Removed a full `path.any` finite-coordinate scan from every vehicle update. The helper now validates only the current segment endpoints, avoiding an O(path length) scan per car per frame.
- Commits: `e94564c3a00c6dc96b704df8ad7cc604be425777`, `961379e5d4a2039fe7520f5d3942d04ab3ff1280`, `346c69e79d67991eb3708f348c73366b2f296946`, `6897fa1ee8cb46335436fc20d9f393bad7bd323d`, `f3ebf29fe128569686e429952d446b955e5f112f`, `20212a7bf69cd51e4409919f6703e5ec2adfacb7`.
- CI #378 (`48349117994`, startup fix) passed map/district validation, offline archive, JVM tests, APK assembly and candidate upload; emulator smoke tests are active. The next queued workflow must include the latest traffic-path code. No emulator PASS or final APK verification is claimed yet.


## 2026-12-09 — native police/wanted gameplay integration

- Commit `99c8cc6085236e93aef748f77a74a8eede78dc65`: connected the deterministic `PoliceSystem` to native gameplay. Civilian melee assault raises crime heat; the affected pedestrian flees; police dispatch from nearby loaded OSM road points, with a bounded local fallback.
- Added police approach motion with building collision avoidance, periodic line-of-sight checks, visible officer models and wanted stars in the HUD. Arrest freezes player control briefly, then returns the player to a mapped police POI when available, or the Nukus start location, avoiding a permanent softlock.
- Added `PolicePursuitMotion.kt` and five JVM tests: approach distance, stop distance, obstacle detour, line of sight and dispatch placement.
- Commit `bc246c75458273a4ebf3964b8680483d226fa305` hardens the arrest freeze and dispatch fallback search. It also adds workflow failure diagnostics (logcat, app memory and activity process dumps) so the next emulator instrumentation crash can be investigated rather than guessed at.
- CI #385 (`48350525624`, commit `03fcf76afb9ae731e3f357f5b09875f8ef7dcafc`) failed at Android instrumentation: emulator booted, then the instrumentation process crashed after reporting 0/0 tests. JVM tests and APK assembly had passed. No application assertion was reported.
- CI #386 (`48355209768`, commit `99c8cc6085236e93aef748f77a74a8eede78dc65`) is in progress; #387 (`48355749704`, commit `bc246c75458273a4ebf3964b8680483d226fa305`) is pending and contains emulator diagnostic collection. Neither is marked PASS.
- Scope limitation: only civilian assault is currently wired to the wanted system. Vehicle theft, property damage and weapon threats remain rule types without gameplay triggers. Police pursuit is an initial native AI pass, not yet a complete patrol-car/interception system.
- Next: inspect #386 unit/build result and #387 emulator diagnostics. Fix the instrumentation process failure from evidence, keep full-world assertions intact, then extend pursuit with road-following police vehicles and junction-aware navigation.
