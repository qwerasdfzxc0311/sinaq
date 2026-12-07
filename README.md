# SINNAQ — Qaraqalpaqstan: Aqırǵı shegara

SINNAQ — Qaraqalpaqstan geografiyasınan ilham alǵan, úshinshi shaxstan kórinetuǵın ashıq dúnya oyını. Házirgi branch birinshi texnikalıq vertical-slice: Nókis rayonınıń OpenStreetMap jol hám imarat derekleri, 3D qala kórinisi, qaharman basqarıwı, jayaý NPC'ler, tapsırma skeleti, mezgil/hawa rejimleri.

## Iske túsiriw
Bul statikalıq ES-module web oyını. GitHub Pages yamasa basqa HTTPS statikalıq hostingte ashıladı. Jergilikli test ushın repository root papkasında:
`python -m http.server 8000`
soń `http://localhost:8000` ashıń. `file://` arqalı ashıwǵa bolmaydı, sebebi ES modules hám fetch HTTPS/server talap etedi.

## Basqarıw
- WASD / baǵdar kiltleri — júriw
- SHIFT — tez júriw
- SPACE — sekiriw
- E yamasa «Ámel» — tapsırma menen óz-ara baylanısıw
- Mouse súyrew — kamera
- Telefonda ekran joysticki, «Juwırıw», «Sekiriw», «Ámel» túymeleri

## Dúnya derekleri
- Nókis oraylıq koordinatası: 42.4619 N, 59.6166 E.
- Qala kósheleri hám imarat konturları Overpass API arqalı OpenStreetMap'ten júklenedi. Internet yamasa Overpass bolmasa, procedural demo-qala qollanıladı.
- OSM derekleri OpenStreetMap contributorlarına tiyisli, ODbL litsenziyası menen. Oyın interfeysinde attribution bar.
- Házirgi Nókis hawa rayı Open-Meteo API arqalı alınıwı múmkin. Bul rejim internet talap etedi; API non-commercial free access shártlerine boysınıń hám attribution talapların tekseriń.

## Házirgi sheklewler
Bul tolıq GTA-kólemindegi oyın emes, alfa vertical-slice. Nókistiń tek sheklengen bólegi júklenedi; OSM building bounding-box meshleri fotorealistik emes. Relyef DEM, tolıq Qaraqalpaqstan tile-streaming, animaciyalı glTF adam/mashina assetleri, fizika, transport, janjal, audio, save/load, keńeytilgen tapsırmalar hám browser-device QA ele islenbedi. Mezgil vizual túslerdi ózgertedi; haqıyqıy jıllıq klimat simulaciyası emes. Live hawa — házirgi meteorologiyalıq maǵlıwmat, oyın ishindegi simulyaciya menen aralastırılmaydı.

## Qollanılǵan texnologiya
Three.js 0.160.0, WebGL, OpenStreetMap/Overpass, Open-Meteo. Three.js official docs: https://threejs.org/docs/ . OSM copyright: https://www.openstreetmap.org/copyright . Open-Meteo docs: https://open-meteo.com/en/docs

## Status
Qarań: PROJECT_PROGRESS.md, TEST_REPORT.md hám KNOWN_ISSUES.md. «Implemented» dep jazılǵan modul brauzerde testten ótpegen bolsa, ol PASS dep esaplanbaydı.
