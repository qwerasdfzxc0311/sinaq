# SINNAQ — Qaraqalpaqstan: Aqırǵı shegara

> **Yakuniy platforma — telefonga ornatılatuǵın native Android APK.** Oyin Kotlin + OpenGL ES menen isleydi; HTML/WebView emes. Browser/Three.js nusqası tek reference prototip bolıp qaladı.

Native build, qurılıs talapları hám APK shıǵarıw: [android/README.md](android/README.md).

## Native Android build

Repository root papkasında:

1. python scripts/build-native-admin-boundaries.py
2. python scripts/build_native_world_bundle.py
3. cd android
4. gradle :app:testDebugUnitTest :app:assembleDebug

APK: android/app/build/outputs/apk/debug/app-debug.apk. GitHub Actions native APK artifactin hám emulator smoke test natıyjesin saqlaydı. Fizikalıq Samsung qurılmada sinaw bólek talap etiledi.

## Native oyınnıń házirgi negizi

- 13 566 geografiyalıq 2 km chunk, 61 784 jol, 169 340 imarat footprinti, 11 514 suw jolı, 4 830 suw maydanı hám 12 964 place feature.
- Offline ZIP world archive, SHA-256 tekseriwi, player jaqınında chunk júklew hám uzaq aymaqqa júrgen sayın streaming.
- Copernicus DEM GLO-90 DSM relyefi, OSM jolları, imarat qabıqları, suw hám POI.
- 17 administrativ birlik: 16 tuman hám Nukus qalası. Bo‘zatov hám Taxiatosh ta kiritilgen; tuman shegaraları native HUD hám jergilikli 3D xəritada kórsetiledi.
- Native third-person háreket, touch joystick, kamera, sekiriw, sprint, transport, NPC, melee combat, mission katalogı, GPS/A*, minimap hám local save.
- 10 bob hám 30 mission qádeminen turatuǵın original story foundation.

Bul alfa build. Tolıq production deńgeyi, fotorealistik imarat/adam assetleri, tolıq transport fizika, kúshli NPC schedule, ranged combat, cinematic/audio hám fizikalıq qurılma QA ele islenbekte. Hár test PASS dep tek haqıyqıy orınlanǵannan keyin jazıladı.

## Browser reference prototip (ornatılatuǵın ónim emes)

Bul statikalıq ES-module web prototip. Repository root papkasında:

```bash
python -m http.server 8000
```

soń brauzerde `http://localhost:8000` ashıń. `file://` arqalı ashılmaydı: ES modules hám `fetch()` HTTP/HTTPS server talap etedi. Three.js 0.160.0 CDN importı sebepli birinshi júklewde internet kerek.

### Basqarıw

- WASD / baǵdar kiltleri — júriw
- SHIFT — tez júriw
- SPACE — sekiriw
- E yamasa «Ámel» — imaratqa kiriw/shıǵıw, NPC menen sóylesiw, mashinaǵa miniw
- V — mashinadan túsip qalıw
- Mouse / telefonda canvas súyrew — kamera burıw
- Telefonda ekran joysticki — piyoda háreket hám kamera

## Geografiyalıq derekler hám litsenziya

- OpenStreetMap contributors: jol, imarat footprinti, suw jolı hám atı bar POI. ODbL 1.0; attribution hám share-alike talapları saqlanadı.
- Karakalpakstan administrativ shegaraları: Tolegen Akynzhanov, uzbekistan_borders, pinned commit `1df25e4df1ef582905bfb3f6e5c56a608953deb3`, CC BY 4.0; underlying OSM geometriyası ODbL 1.0. 17 birlik, 16 tuman + Nukus qalası.
- Elevation: Copernicus DEM GLO-90 DSM. Bul bare-earth survey emes; Aral teńizi astı bathymetry deregi joq.
- `data/world/manifest.json` — chunk sanı, feature count, koordinata origin hám source metadata.
- `data/world/places-index.json` — atı, til variantları hám koordinataları menen izlew indeksi.

Administrativ shegaralar reference geometriya; 2026 jılǵı kadastrlıq yamasa huqıqıy survey dep kórsetilmeydi. OSM awıl hám shól jollarınıń qamrawı tolıq bolmawı múmkin; joq derekler toqıp shıǵarılmaydı.

## Tekseriw hám jumıs branchı

- `npm run check` — browser reference prototipiniń JavaScript sintaksis/regression testleri.
- Native Android CI — district asset validator, 13 566 chunk archive validation, JVM tests, APK build hám emulator smoke test.
- Browser, emulator hám Samsung real qurılma PASS dep tek haqıyqıy iske túsirip teksergennen keyin jazıladı.

Házirgi native jumıs branchı: `android-native-game`. Native PR #2 ashıq hám merge etilmegen. Release QA tamamlanǵansha merge etilmeydi. `main` branch ózgertilmegen. Browser reference branchı: `realistic-nukus-world-foundation`.

## Native gameplay scope and acceptance criteria

The native Android build is the product target. The game is intended to become a continuous, playable open world across the Republic of Karakalpakstan. The list below is a development contract, not a claim that every feature is already complete.

### Player movement and physical interaction

| System | Current state | Completion criteria |
|---|---|---|
| Third-person walk/run/sprint, jump and basic player limb animation | Implemented foundation | Stable acceleration, deceleration, slopes, step-up limits and authored animation transitions |
| Mobile multi-touch movement and camera | Implemented foundation | No pointer conflicts; camera sensitivity, inversion and joystick size persist |
| Hold-to-crouch, slower movement and reduced hostile awareness | Implemented foundation | Context-aware controls, collision-safe transitions, stamina/noise and NPC awareness |
| Climb, vault, ladders, ledges | Planned | Surface/height validation, fall damage and reliable exit states |
| Swimming, wading, drowning prevention | Planned | Water depth detection, buoyancy, swim controls, shore entry/exit and breath limits |
| Doors, gates, switches and usable objects | Partial | Real interaction volumes, locked/open states, animations and save persistence |
| Interior navigation | Procedural foundation | Door approach, collision-safe paths, room-specific furniture and functional objects |

### Vehicles and transport

| System | Current state | Completion criteria |
|---|---|---|
| Enter/exit and basic driving | Implemented foundation | Collision-aware safe exit placement is implemented; speed/steering/brake tuning and full vehicle damage remain incomplete |
| Passenger seats and vehicle classes | Planned | Cars, buses, trucks, motorcycles and service vehicles with distinct handling |
| Traffic and road rules | Planned | Lane following, intersections, lights, yielding, overtaking and traffic density controls |
| Damage, repair, fuel and garages | Planned | Persistent vehicle condition, service stations, repair interaction and ownership |
| Boats and regional water transport | Planned | Navigable water routes, shoreline access and safe boarding/disembarking |
| Vehicle audio, lights and camera modes | Planned | Engine/load audio, headlights, indicators, mirrors and first/third-person views |

### World simulation and people

| System | Current state | Completion criteria |
|---|---|---|
| Regional terrain, roads, water and building footprints | Data-backed foundation | Correct chunk seams, collision, LOD and offline coverage validation |
| Pedestrians | Basic local walkers | Schedules, destinations, groups, reactions, dialogue and safe pathfinding |
| Civilian traffic | Planned | Spawn/despawn budgets, deterministic routes, avoidance and emergency yielding |
| NPC interaction | Partial mission dialogue | Context dialogue, reputation, memory of player actions and branching outcomes |
| Police/wanted rules | Standalone rules only | Integrated dispatch, patrols, pursuit, line-of-sight, search, arrest and cooldown |
| Wildlife, livestock and rural activity | Planned | Region-appropriate species and behavior, without inventing mapped locations |
| Day/night and weather | Basic daylight color cycle only | Clock, lighting, shadows, rain, wind, dust, visibility and gameplay effects |

### Story, missions and player safety

| System | Current state | Completion criteria |
|---|---|---|
| Ten chapters / thirty mission steps | Implemented catalog foundation | Every step playable, validated targets, save/resume and meaningful consequences |
| Dialogue and choices | Implemented foundation | Branch tests, readable subtitles and accessible timing |
| Combat and health | Basic melee foundation | Hit validation, cooldowns, reactions, non-combat alternatives and difficulty settings |
| Ranged combat and equipment | Planned | Safe input, ammo/reload, recoil, inventory and explicit age-appropriate content controls |
| Wanted level and arrest | Standalone logic only | No false arrest, evidence-based crime reporting, escape/search behavior and reset rules |
| Save/load | Local save foundation | Versioned schema, atomic writes, corruption recovery and migration tests |
| Accessibility and safety | Partial settings | Remappable controls, text scaling, vibration toggle, camera comfort, pause and safe exit |
| Offline integrity | ZIP/SHA-256 foundation | Missing/corrupt chunk recovery, no runtime CDN dependency and repeatable cold-start tests |

### Region authenticity and geographic integrity

- The world must include all 17 administrative units represented by the current boundary dataset, not only Nukus.
- OSM building footprints are geographic outlines. A footprint is not proof of a real entrance, interior layout, business operation or current road condition. Procedural doors and interiors must be labelled as generated gameplay.
- OSM coverage gaps must remain visible as gaps; do not invent roads, settlements, landmarks or underwater Aral bathymetry.
- District boundaries are reference geometry, not a cadastral or legal survey.
- Local place names, scripts and pronunciation should support Uzbek, Qaraqalpaq Latin and Cyrillic where source data permits.

### Visual quality and performance

Current renderer uses procedural geometry with per-face shading on box meshes and a basic daylight ambient response. Terrain and regional meshes remain mostly flat-color geometry; there are no authored high-detail character/vehicle assets, PBR materials, real-time shadows or cinematic animation. This is not photorealistic and is not equivalent to GTA V/VI graphics. The upgrade path is: indexed mesh batching; normals and directional lighting; material/texture atlas; terrain and building LOD; authored character/vehicle models and animation; shadows and post-processing; then sustained device profiling. CPU parsing and mesh preparation must run on background workers; OpenGL resource creation/upload remains on the GL thread. Never hide frame drops by reducing geographic coverage.

### Current touch controls

- Left lower screen: virtual joystick for movement.
- Drag on the right side: rotate camera.
- On foot: JÚGIR = hold to sprint; EGIL = hold to crouch (slower movement and reduced hostile detection radius); sprint drains stamina and the HUD shows recovery; SEKIR = jump; UR = melee; ÁMEL = contextual interaction.
- In a vehicle: GAZ = accelerate; TORMOZ = brake; EL TORMOZ = handbrake; SHIǴIW = exit vehicle.
- SAQLAW = save. SET = settings for camera sensitivity, camera inversion, vibration, autosave, joystick size and camera distance.
- The control labels and action zones must stay synchronized with the input hitboxes. Additional movement states are added only with tested input and HUD behavior.

### QA gates

A feature is complete only after:
1. Kotlin/JVM unit tests cover normal, boundary and invalid input.
2. Android emulator smoke tests verify launch, input, state transitions and save/load.
3. World-data checks validate all 17 districts and offline archive integrity.
4. Performance tests measure frame time, heap, chunk-load time and thermal behavior on target hardware.
5. A release candidate is installed and tested on a physical Android device.

A green compile alone is not a gameplay pass. A generated interior is not a verified real building interior. A police rules class is not an integrated police simulation. Planned systems remain marked Planned until implemented and tested.

## Planetary time, weather and spaceflight foundation

- The simulated local day lasts **24 real minutes**. The world clock advances at 60 simulated seconds per real second, so 24 minutes of play equals one 24-hour in-game day. The clock is saved with player progress.
- Daylight is calculated from time of day, latitude and Earth's axial tilt, rather than an arbitrary short lighting loop. The current player region uses a Karakalpakstan latitude reference.
- Seasonal climate and weather are deterministic from the in-game day and six-hour weather slot. The HUD reports local time, season and weather; cloud cover changes the sky tint and deterministic screen-space snow/rain/wind particles appear only when the weather model selects those conditions. Ground accumulation, world-space precipitation collision, wind force on objects and wet-surface physics remain future work.
- The orbital model contains Mercury, Venus, Earth, Mars, Jupiter, Saturn, Uranus and Neptune using approximate J2000 Keplerian elements: eccentricity, inclination, ascending node, periapsis argument and mean anomaly. Eccentric anomaly is solved iteratively; the Moon is modeled as an inclined eccentric geocentric orbit added to Earth's heliocentric position, and illumination uses a synodic-month phase. These are educational two-body approximations, not high-precision ephemerides, perturbation models or an n-body simulation.
- Spherical Earth coordinate conversion and Earth rotation math are implemented. This is a mathematical foundation only: a rendered 3D globe, visible continent meshes, the Karakalpakstan-only globe map layer, and globe-to-ground seamless zoom are not yet implemented. Detailed playable geography remains the Qoraqalpog‘iston regional dataset.
- A touch-accessible KOINOT panel switches between a schematic eight-planet orbit diagram and a rotatable spherical Earth projection. The Earth view highlights the Karakalpakstan reference point and explicitly indicates that other continents do not yet have detailed map data. Both views are Android Canvas overlays; neither is yet a fully rendered 3D OpenGL planetarium or an interactive spacecraft scene.
- A spaceflight planning model includes launch-weather/visibility/wind checks, ascent, low orbit, transit, approach, landing and abort states.
- Planetary physics foundations calculate surface/altitude gravity, circular orbital velocity, escape velocity, orbital period, atmospheric density, aerodynamic drag and ideal rocket delta-v.
- A deterministic vertical/tilted rocket ascent step models engine thrust, vehicle/payload/fuel mass, specific impulse, throttle, pitch, gravity, atmospheric drag, fuel exhaustion, ground contact and abort. Representative nominal transit assumptions: ISS rendezvous about 12 hours, Moon about 3 days, Venus about 150 days, Mars about 210 days, Jupiter about 5 years, Saturn about 7 years, Uranus about 15 years and Neptune about 20 years. These are gameplay planning estimates based on broad mission-duration history, not guaranteed launch schedules or current flight plans.
- Flight duration is expressed in simulated world time. With the 24-minute day, a 3-day lunar transfer takes 72 minutes of continuous game time; a 210-day Mars transfer takes 84 hours unless a later, explicitly controlled cruise/skip mechanic is added. No instant teleport is implied.
- Unit tests cover clock scaling, date formatting, orbital periods, moon phases, solar elevation, globe coordinate conversion, weather determinism and launch/flight state transitions.


### Keplerian orbit update — 2026-12-08

- Replaced circular planet paths with approximate J2000 Keplerian elements for all eight planets: semi-major axis, orbital period, eccentricity, inclination, ascending node, argument of periapsis and epoch mean anomaly.
- Added a bounded iterative Kepler-equation solver and 3D ecliptic coordinate transform. Invalid orbital elements return a safe zero position rather than propagating non-finite values.
- Updated the Moon to an inclined, eccentric geocentric orbit combined with Earth's heliocentric position. Lunar illumination now uses the synodic month (29.53059 days), distinct from the sidereal orbital period.
- Added regression tests for Kepler solver convergence, Earth perihelion/aphelion distances, Mercury orbital inclination, invalid inputs and lunar motion/phase.
- Limitations remain: approximate epoch elements, no planetary perturbations, precession, relativistic corrections or precision ephemerides. The in-game diagram remains schematic.
