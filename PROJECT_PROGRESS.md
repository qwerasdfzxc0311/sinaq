# SINNAQ — Project progress

## 2026-12-07: Realistic Nukus foundation branch
Branch: `realistic-nukus-world-foundation` (main branch ózgertilmedi).

### Kodqa qosılǵan
- [x] Three.js renderer, responsive resize, shadows, color management, frame delta clamp.
- [x] Nókis oraylıq koordinatası hám lat/lon → lokal metr koordinata esaplaw.
- [x] Overpass/OpenStreetMap arqalı Nókis sheklengen bbox ishindegi jol hám imarat way'ların júklewge urınıs.
- [x] OSM júklenbese procedural fallback qala.
- [x] Qumlı dala, uzaq dune siluetleri, daraq dekoraciyası.
- [x] Qaharman modeliniń procedural bólekleri, WASD, SHIFT, SPACE, úshinshi shax kamera.
- [x] Telefonda pointer joystick hám háreket túymeleri.
- [x] Jayaý NPC'lerdiń procedural júriw animaciyası.
- [x] 4 basqıshlı tapsırma frameworki, E/Ámel interaction.
- [x] Jaz/báhár/gúz/qıs vizual palitrası, jawın/qar/tuman/dawıl particle/fog effektleri.
- [x] Kún/tún jarıqlıq almasiwı.
- [x] Nókis ushın Open-Meteo current weather API rejimi.
- [x] Qaraqalpaq tilindegi HUD hám mobil interfeys.
- [x] OSM attribution linki.

### Áli islenbеген / tekserilmegen
- [ ] Browser runtime test (desktop + Android) hám konsol xatelerin tekseriw.
- [ ] Nókistiń tolıq OSM geometry'sin polygon/real road width penen kórsetiw.
- [ ] DEM elevation terrain, Aral qurǵaq tabanı, Ústirt hám barlıq rayonlarǵa world streaming.
- [ ] Collision, gravity terrain-follow, animation rig/glTF character.
- [ ] Mashina fizika, traffic, garage.
- [ ] NPC navigation, dialogue schedules, crowd LOD.
- [ ] Combat, wanted/police system, weapon safety abstraction.
- [ ] Tolıq cinematic intro, voice acting, subtitles/audio mix.
- [ ] Tolıq mission branching, save/load, economy, inventory, map/GPS.
- [ ] Performance QA, memory profiling, accessibility.
- [ ] Assets license audit hám attribution page.

### Eskertiw
Bul branch birinshi oynalatın texnikalıq qatlamǵa jaqın alfa. OSM hám Open-Meteo internetke baylanıslı. Real-time weather UI'da current model maǵlıwmatı; mezgil dropdownı bolsa vizual test rejimi. Bul jerde real elevation, fotorealizm yamasa tolıq region map bar dep da'wa etilmeydi.


## 2026-12-07: Enterable homes and police-response foundation
- [x] Added 18 different procedural house shells around the current demo district.
- [x] Added five varied interior layout styles with different wall/floor/furniture palettes.
- [x] E / mobile Ámel can enter a nearby house; E / Ámel exits back outside.
- [x] Added a fictional police response state machine, officers that pursue the player, timed cooldown, and arrest/transport reset.
- [x] Added a Karakalpakstan world-content manifest listing Nukus, Mo‘ynaq, Qońırat, Shımbay, Taxiatosh, Xojeli, Kegeyli, Qanlıkól, Shomanay, Qaraózek, Taxtakópir, Beruniy, Tórtkúl, Ellikqala, Ámiwdárya, Ústirt and dried Aral Sea.
- [ ] This manifest is NOT the complete regional map. Accurate boundaries/coordinates, region PBF data and terrain DEM still need ingestion and chunk conversion.
- [ ] Home models/interiors are procedural variations, not surveyed real private properties or photo-scanned rooms.
- [ ] Police is a simple game pursuit/arrest prototype; no advanced pedestrian navigation, hand-to-hand animation, legal/ethical behavior model or full wanted-level AI yet.


## 2026-12-07: Regional map ingestion foundation
- [x] Added a documented OSM regional data pipeline and source/licence requirements.
- [x] Added a GeoJSON-to-2 km chunk builder that retains building footprints, roads, waterways and OSM tags.
- [x] Added a runtime chunk streamer with nearby loading and distant chunk disposal; integrated it into the game loop.
- [x] Added an explicit pending manifest. It does not claim that the complete Karakalpakstan geometry has been downloaded or built.
- [ ] Still required: verified Karakalpakstan boundary polygon, dated Uzbekistan PBF clipping/export, generated chunk assets, and visual coverage review.
- [ ] Still required: DEM terrain tiles, real-footprint-to-door interaction, indoor layout generator tied to each building footprint, vehicle traffic/physics, NPC navigation and expanded police AI.


## 2026-12-07: Connected gameplay systems — first pass
- [x] Added drivable vehicle entities with acceleration, braking, steering and player enter/exit state (V to exit; E interaction to enter nearby parked cars).
- [x] Added a basic looping ambient traffic route and expanded pedestrian NPCs with proximity dialogue.
- [x] Wired vehicle state, NPC dialogue, interior entry/exit and mission interaction through the main game interaction handler.
- [ ] Traffic is currently a small scripted loop, not lane-following city traffic; vehicle collision, damage, road navigation and garages remain incomplete.
- [ ] NPC schedules, shops/economy, mission branches, police escalation and save/load remain incomplete.
- [ ] The regional manifest is still pending; the real region map and OSM-footprint-linked enterable houses are not yet available.


## 2026-12-07: Geographic gameplay anchors and source-data build
- [x] Improved GeoJSON builder: clip road polylines and building outer footprints to 2 km chunk rectangles instead of copying whole bounding-box features into every tile.
- [x] Added a regression fixture covering a road crossing several tiles, a multi-tile building footprint and a named place point.
- [x] Added regional anchor extraction: building footprint centres, road polylines and named place/POI coordinates are exposed to gameplay systems.
- [x] NPCs can spawn near loaded OSM building anchors and offer proximity dialogue; fallback NPCs remain only while no real building anchors are available.
- [x] Parked cars and ambient traffic can be placed on loaded OSM road segments; traffic follows the imported road polyline rather than a circular demo route.
- [x] Generated enterable interiors can be attached to OSM building-footprint centres; interior layouts remain procedural and are not real surveyed floor plans.
- [x] Mission targets can bind to named OSM place/POI coordinates once four named anchors are available in loaded chunks.
- [x] Game startup now prefers regional source data and removes the procedural city when a ready regional manifest is loaded.
- [x] Added a manual GitHub Actions workflow to download the Geofabrik Uzbekistan PBF, extract the pinned geoBoundaries UZB ADM1 Karakalpakstan polygon, clip/filter OSM and build 2 km chunks.
- [ ] Actual PBF download, boundary extraction, generated chunk commit and coverage review have NOT yet been run. data/world/manifest.json remains pending.
- [ ] Latest regression CI result must be checked before calling this stage passed.
- [ ] Road graph routing, lane direction, vehicle collision/physics, accurate building doors, terrain DEM and runtime Android/browser testing remain open.

### Source and accuracy notes
- Boundary input is pinned to geoBoundaries UZB ADM1 snapshot 1c423398df24ddf6e730b116567d2181c9782778d0459c3f3b76ca2f9f12b6bc, reported as 2017 boundary geometry under ODbL 1.0.
- Roads/buildings/places come from OpenStreetMap via Geofabrik; OSM coverage is incomplete in some rural areas.
- A building centroid is only an approximate entry anchor; OSM does not provide private door locations or room plans.
- Road polyline following is not yet a connected road-network route planner.


## 2026-12-08: First real Karakalpakstan OSM dataset generated
- [x] Downloaded Geofabrik Uzbekistan OSM PBF in GitHub Actions; checksum and build timestamp stored in `data/world/SOURCE_PROVENANCE.md`.
- [x] Downloaded geoBoundaries gbOpen UZB ADM1 metadata and full GeoJSON; selected the Karakalpakstan feature and clipped the OSM PBF to that boundary.
- [x] Exported roads, buildings, waterways and place/POI features to GeoJSON and generated 2 km regional chunks.
- [x] Committed generated data to `realistic-nukus-world-foundation`; `data/world/manifest.json` now has `status: ready`.
- [x] Current manifest: 10,632 chunk files (~72.1 MB total); chunk-fragment counts: 61,784 roads, 169,339 buildings, 11,514 waterways, 7,309 places. These are per-chunk clipped feature records, not guaranteed unique source-object counts.
- [x] Spot-checked `chunk-0_0.json` for Nukus: 834 road records, 2,960 building records, 33 waterways and 694 place/POI records. The place index includes Nókis and named local facilities/shops, including pharmacies, post office, cafés and a police facility.
- [x] Verified generated files and provenance are present on the feature branch; source PBF and boundary checksums are recorded.
- [x] Regional rendering now merges road, water and building geometry per chunk to reduce mobile draw calls.
- [x] When the regional dataset loads, the old artificial terrain undulation/dunes are removed and replaced with a flat provisional ground plane so OSM roads/buildings do not intersect fake hills.
- [x] Vehicle mode now pauses on-foot movement and updates the camera after the vehicle position, avoiding character movement fighting the car controls.
- [ ] Browser runtime and Samsung S22 Ultra runtime/FPS/memory tests are not yet performed.
- [ ] Terrain elevation/DEM, lane-aware road graph routing, collision and traffic rules, accurate building door anchors and full region-wide mission routing remain open.

### Actual source provenance
- Build generated at 2026-12-08T07:03:56Z.
- Geofabrik PBF SHA-256: `50bae786533de1e78de33684161e243808ff3c0431aca8b26c4fa8b9cdfd7c5b`.
- geoBoundaries boundary ID: `UZB-ADM1-4885205`; represented year: 2017; licence: ODbL 1.0.
- Boundary GeoJSON SHA-256: `c71fc3cb16cde4cbaa32b1f2a3f7a9e4dcf7da624ebc818bf51de6e210fd948a`.


## 2026-12-08: Region-wide POI index, mission targets and full dataset QA
- [x] Built a region-wide named place index from all 10,632 chunks: 4,765 named locations/POIs.
- [x] Mission targets now select real mapped settlement, public-service and landmark POIs; the final target is selected from a distant settlement when available.
- [x] Mission HUD now reports straight-line distance and compass bearing to the active regional target.
- [x] Place index prefers `name:kaa` when present, then source name and Uzbek fallback.
- [x] Full-data validator scanned every chunk, checked file presence, manifest counts and every stored coordinate against its 2 km chunk bounds.
- [x] Validator result PASS: 10,632 chunks, 72,109,637 bytes; 41,025 unique road IDs, 166,192 unique building IDs, 4,574 unique waterway IDs, 7,309 place points and 4,765 named places.
- [x] Quality CI also passed after the mission compass update. These are code/data integrity checks, not browser or Android runtime performance tests.
- [ ] Need runtime testing in a browser and on Samsung S22 Ultra; test chunk transitions, interior entry, vehicle control, NPC dialogue, target progression, FPS and memory.
- [ ] Need DEM terrain and connected road routing; compass bearing is straight-line guidance, not a navigable route.


## 2026-12-08: Searchable regional destinations
- [x] Added a Qaraqalpaq-language destination search panel backed by the 4,765-name OSM place index.
- [x] Search supports diacritic-insensitive matching and displays feature type plus source coordinates.
- [x] Selecting a result creates a world-space waypoint marker and displays live straight-line distance and compass bearing; regional chunk streaming continues loading map data as the player moves.
- [ ] This is not yet road-network GPS navigation: no route line, turn-by-turn instructions or travel-time estimate is provided.


## 2026-12-08: Real regional map data and coordinate-linked gameplay
This section supersedes older 2026-12-07 notes that said the regional manifest was still pending.

### Verified source data
- [x] Downloaded the public Geofabrik Uzbekistan PBF and geoBoundaries ADM1 metadata/GeoJSON in GitHub Actions.
- [x] Extracted the Karakalpakstan boundary by metadata name match; recorded boundary ID `UZB-ADM1-4885205`, represented year 2017 and ODbL 1.0.
- [x] Generated and committed a source-backed regional dataset. Current manifest is `data/world/manifest.json`; the initial validated snapshot contains 10,632 chunks and 72,109,637 bytes of chunk JSON.
- [x] Initial clipped record counts: 61,784 road records, 169,339 building records, 11,514 waterways and 7,309 place/POI points. Unique feature IDs and named-place counts are recorded in `data/world/SOURCE_PROVENANCE.md`.
- [x] Data validation passed in GitHub Actions run 48008255398.
- [x] Searchable place index generated: 4,765 named places in the initial snapshot.
- [ ] A follow-up build is expanding polygonal POIs, multilingual name aliases and sharded chunk folders. Latest regional build run at the time of this note: 48009849821 (in progress).

### Gameplay now connected to imported coordinates
- [x] Regional chunk streaming loads nearby OSM geometry and disposes distant chunks.
- [x] Building footprint fragments are rendered as 3D shells; geographic anchors are deduplicated across adjacent chunks.
- [x] Character collision prevents walking through loaded building footprints.
- [x] Building entry points are estimated from the nearest footprint perimeter; generated interiors are entered/exited from that location.
- [x] NPCs spawn near imported buildings and tagged commercial/service POIs.
- [x] Parked vehicles and ambient traffic are placed on imported road segments; traffic reverses at segment ends rather than teleporting to the start.
- [x] Mission targets and destination search use the regional place index; search supports alternate OSM name tags.
- [x] Mission chain now has an explicit completed state.
- [x] Geographic anchor caching added to reduce repeated per-frame allocations on mobile.

### Verified and unverified
- [x] GitHub syntax/regression checks passed through run 48009633583 before the latest anchor-cache/interior-entry edits.
- [ ] Latest CI after the most recent commits must finish.
- [ ] The data rebuild's generated commit must be pushed successfully and the new manifest/provenance rechecked.
- [ ] Browser runtime and Samsung/Android runtime have not been verified in this session.
- [ ] Terrain DEM, connected road graph routing, lane-aware traffic, full vehicle physics/collisions, real door metadata, surveyed interiors, save/load and full mission/economy systems remain incomplete.

### Source integrity and limits
- OSM-derived database: ODbL 1.0; attribution/share-alike obligations retained.
- geoBoundaries source geometry represents 2017 and is not a legal cadastral determination.
- OSM is not complete everywhere; absence of a mapped feature does not prove that a real-world feature does not exist.
- Building interiors are generated; entry points are approximations from footprint edges.


## 2026-12-08: Full regional data build completed and validated
- [x] Regional build workflow run 48010375606 completed successfully and committed the refreshed dataset. Manifest status: `ready`.
- [x] 13,566 chunks; 80,179,450 bytes of chunk JSON; largest chunk 1,651,148 bytes.
- [x] 61,784 road records (41,025 unique OSM IDs).
- [x] 169,340 building records (166,193 unique OSM IDs).
- [x] 11,514 waterway records (4,574 unique OSM IDs).
- [x] 4,830 water-area polygon records (843 unique OSM IDs).
- [x] 12,964 place/POI points, including 7,662 named places in the searchable index.
- [x] Data files are sharded by x-coordinate under `data/world/chunks/<x>/`; the root folder no longer contains thousands of chunk files.
- [x] Full validation passed: chunk IDs/files, manifest counts, coordinate bounds and POI index coverage. Machine report: `data/world/VALIDATION_REPORT.json`.
- [x] Source provenance includes PBF SHA-256, boundary ID/year/licence, boundary SHA-256 and build timestamp.
- [x] Added polygonal OSM shops/services/landmarks and mapped water areas to the build pipeline; runtime renders flat streamed ground tiles and water-area surfaces.
- [x] Added multilingual alternate POI names; destination search can match alternate local-language names.
- [x] Added perimeter-based approximate building entry points, player-vs-building collision, deduplicated building anchors and cached geographic anchors.
- [x] NPC merchants/citizens, parked vehicles, ambient traffic and mission targets use imported OSM geographic anchors.
- [x] Game startup HUD reports regional chunk/feature counts and updates the nearest settlement label from the imported POI index.
- [x] GitHub quality checks passed after the regional startup syntax fix (run 48010715024; PR check 48010721107 also passed).
- [ ] Browser runtime, WebGL visual coverage and Android/Samsung device testing remain unverified.
- [ ] Terrain elevation is still flat: no Copernicus DEM terrain, Aral seabed elevation or Ustyurt relief has been integrated.
- [ ] Traffic follows individual OSM road segments, not a connected route graph; vehicle physics, junction logic and road-lane rules remain incomplete.
- [ ] OSM building entry points are estimated from footprint edges; interiors are generated and are not surveyed real floor plans.


## 2026-12-08: Playability improvements
- [x] Added touch drag camera control for mobile; mouse drag remains supported.
- [x] Added adjustable third-person camera distance using mouse wheel on desktop.
- [x] Added collision response between the player's driven vehicle and other vehicles.
- [x] Added an OSM-road graph route planner for currently loaded road chunks. It snaps start/end to nearby road nodes, finds connected paths, and refuses to invent a route when the road graph is disconnected or endpoints are too far from mapped roads.
- [x] GPS destination selection now draws a road route when the loaded road network supports it; otherwise the HUD explicitly reports that local road data is not loaded.
- [x] Added automatic local save/restore for player position, facing, camera direction, game time, season/weather and mission progress. Saves every 8 seconds and flushes when the tab is hidden or closed.
- [x] Road-navigation regression tests pass in GitHub Actions run 48012006523.
- [x] Save/restore syntax checks passed in run 48012109000; latest follow-up quality run after page-hide flush: 48012125882 (pending at time of note).
- [ ] No real browser session or Android handset playtest has been completed in this session.
- [ ] GPS routing is currently limited to loaded chunks; region-wide routing requires route-corridor chunk loading and a persistent full road graph.
- [ ] Vehicle collision is a simple low-speed response, not full physics or damage simulation.


## 2026-12-08: Terrain and mobile gameplay implementation
- [x] Added touch joystick input forwarding to vehicle throttle and steering; turbo button changes role while driving and jump button is hidden.
- [x] Added vehicle cleanup when source OSM road chunks unload.
- [x] Added a 100 m spatial hash for nearby OSM anchors; building collision no longer scans every loaded building on each frame.
- [x] Added continuous solar lighting and a 24-hour game clock; day/night updates are throttled to once per second.
- [x] Seasonal ground palette now updates streamed regional ground tiles.
- [x] Added a Copernicus GLO-90 sampling pipeline: each OSM 2 km chunk receives a 26 x 26 elevation grid, with explicit no-data values outside the boundary or where source coverage is absent.
- [x] Player movement/jumping, road meshes, building bases, NPCs, vehicles, mission markers, GPS route line and approximate building doors are wired to sampled terrain height.
- [x] Added a separate GitHub Actions terrain workflow so elevation can be generated without re-downloading the large Uzbekistan OSM PBF.
- [x] JavaScript quality checks passed after terrain integration changes (run 48020785963; run 48020862147; run 48021023309).
- [ ] Copernicus terrain generation is running in GitHub Actions; do not claim DEM data is committed until its workflow completes and manifest reports terrain status ready.
- [ ] Copernicus GLO-90 is a DSM, not bare-earth DTM; Aral seabed bathymetry is not included and remains no-data.
- [ ] Browser visual/runtime testing and handset testing have not been performed.


## 2026-12-08: Functional merchant economy
- [x] Added wallet in Uzbek so‘m, five purchasable merchant goods and item inventory counts.
- [x] Merchant NPC interaction opens a shop with affordability checks and purchase feedback.
- [x] Mission completion awards in-game currency; wallet, inventory and recent transactions are saved locally.
- [x] Added responsive shop UI and wallet HUD.
- [x] Added automated economy tests for purchases, insufficient funds, mission rewards and save restoration; GitHub quality checks passed (run 48021525589).
- [ ] Inventory items are tracked and purchasable; consuming items, player health/stamina, vehicle fuel consumption and repair service remain future gameplay systems.


## 2026-12-08: NPC and vehicle animation pass
- [x] Added visible arm/leg swing cycles to roaming citizens and merchants.
- [x] Added rolling wheel animation to player-driven and ambient traffic vehicles.
- [x] Added automated syntax coverage for the new economy engine and its purchase/save tests.
- [ ] Full skeletal animation, vehicle suspension, steering wheel animation, wheel collision and damage remain unimplemented.
