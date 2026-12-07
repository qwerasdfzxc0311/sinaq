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
