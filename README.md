# SINNAQ — Qaraqalpaqstan: Aqırǵı shegara

SINNAQ — Qaraqalpaqstan geografiyasına baylanǵan úshinshi shaxstan kórinetuǵın ashıq dúnya oyını. Házirgi alfa Nókisten baslap real OpenStreetMap jol, imarat, suw jolı hám POI dereklerin 2 km geografiyalıq chunklar menen júkleydi. Oyın ishindegi NPC, transport, imaratqa kiriw hám tapsırma belgileri usı koordinatalarǵa baylanıstırıladı.

## Iske túsiriw

Bul statikalıq ES-module web oyını. Repository root papkasında:

```bash
python -m http.server 8000
```

soń brauzerde `http://localhost:8000` ashıń. `file://` arqalı ashılmaydı: ES modules hám `fetch()` HTTP/HTTPS server talap etedi. Three.js 0.160.0 CDN importı sebepli birinshi júklewde internet kerek. Regional OSM chunkları repository ishinde saqlanadı.

## Basqarıw

- WASD / baǵdar kiltleri — júriw
- SHIFT — tez júriw
- SPACE — sekiriw
- E yamasa «Ámel» — imaratqa kiriw/shıǵıw, NPC menen sóylesiw, mashinaǵa miniw, sawdagar menen dúkan ashıw
- V — mashinadan túsip qalıw
- G — oyın ishindegi policiya waqıyasın baslaw
- F — policiya uslaw sinawı
- Mouse / telefonda canvas súyrew — kamera burıw
- Mouse ógizigi — kamera aralıǵın ózgertiw
- Oyın progressi, player ornı hám tapsırma avtomat saqlanadı (localStorage)
- Telefonda ekran joysticki: piyoda háreket, mashinaǵa gaz/ruль, «Juwırıw/Turbo», «Sekiriw», «Ámel/Tús» túymeleri

## Haqıyqıy geografiyalıq derekler

- OpenStreetMap: jol, imarat footprint, suw jolı hám atı bar POI.
- Geofabrik Uzbekistan PBF extract; build waqtında júklenedi, SHA-256 hám waqıt `data/world/SOURCE_PROVENANCE.md` ishinde jazıladı.
- geoBoundaries UZB ADM1 Karakalpakstan poligoni; derek metamaǵlıwmatındaǵı shegara jılı 2017. Bul kadastrlıq yamasa házirgi huqıqıy shegara kepilligi emes.
- `data/world/manifest.json` — chunk sanı, feature count, koordinata origin hám source metadata.
- `data/world/places-index.json` — atı, til variantları hám koordinataları menen izlew indeksі.
- `data/world/chunks/<x>/` — 2 km chunk JSON faylları.

OSM derekleri © OpenStreetMap contributors, ODbL 1.0. Attribution hám share-alike talapları saqlanıwı kerek. GeoBoundaries litsenziyası hám derek jılı provenance faylında kórsetiledi.

## Geografiyalıq gameplay

- Jańa chunklar player koordinatasına jaqın bolǵanda júklenedi, uzaq chunklar bosatıladı.
- OSM building footprintleri 3D shell retinde kórsetiledi.
- Player imarat footprinti ishine kirip ketpewi ushın collision tekseriwi bar.
- Imaratqa kiriw noqatı footprint shetinen esaplanadı. OSM esik koordinatasın bermese, bul tek jaqınlastırılǵan entry point.
- Imarat ishindegi bólimler procedurally generaciya etiledi; olar real úy ishiniń skanı emes.
- Jayaý NPC hám sawda xızmetkerleri OSM building/POI koordinataları átirapında payda boladı.
- Park mashinalar hám ambient traffic OSM jol poliliniyaları boyınsha jaylastırıladı. Traffic házir bir jol segmenti boyınsha alǵa-artqa júredi; bul tolıq jol grafı emes.
- Sawdagarlar menen dúkan ashıladı: suw, nan, dárilik qutı, janılǵı kanistrı hám karta satıp alıw; wallet UZS menen esaplanadı. Tapsırma sıylıqları qarjı qosadı, inventory hám tranzakciyalar local save ishinde saqlanadı.
- Densa sawlıq hám stamina júyesi: sprint kúsh jumsaydı, suw/nan/dárilik zatları sawlıq yamasa kúsh qaytaradı; joqarı tezliktegi mashina soǵılıwı zıyan keltiredi.
- Live minimap jaqın OSM jolların, oyınshı baǵdarın hám tapsırma noqatın kórsetedi.
- Tapsırmalar hám GPS baǵdarı atı bar OSM noqatlarına baylanadı. GPS baǵdarı júklengen jol torında A* algoritmi negizindegi jol izlewdi qollanadı; jol grafı jetispegen yamasa noqat jol torınan alıs bolsa, oyın jalǵan jol sızbaydı. Oyın progressi, player ornı hám tapsırma avtomat saqlanadı.

## Házirgi sheklewler

Bul áli tolıq GTA-kólemindegi production oyın emes. OSM qamrawı awıl hám shól aymaqlarında tolıq bolmawı múmkin. Copernicus GLO-90 terrain data pipeline qosılıp atır; terrain qatlamı GitHub Actions arqalı qurılıp, hár 2 km chunkqa 26×26 biyiklik úlgisi jazıladı. DEM — DSM, yaǵnıy ósimlik/imarat betlerin de qamtıwı múmkin; Aral teńizi astı bathymetry bul derekte joq. Tolıq road graph routing, lane/junction traffic, transport fizika/damage, animaciyalı glTF adamlar, tolıq shop/economy, keńeytilgen branching missions, audio/cinematic hám browser/Android runtime QA ele islenbekte. Interyerler generaciya etiledi; real imarat ishki planı emes.

## Tekseriw

- `npm run check` — JS sintaksis hám GeoJSON/POI regression testleri.
- Regional data workflow — PBF júklew, boundary clip, chunk build, POI index hám manifest validation.
- Browser hám Samsung/Android real qurılmadaǵı test PASS dep tek olardı haqıyqıy iske túsirip teksergennen keyin jazıladı.

Házirgi jumıs branch: `realistic-nukus-world-foundation`. `main` branch ózgertilmegen; PR #1 draft halda.


## Android app (APK)

The Android app is a native Android launcher and WebView host for the existing Three.js game. The game entry point, Three.js module, styles, scripts, and regional world data are copied into the APK assets during the CI build. The Three.js import map is rewritten to a packaged local module; Google Fonts are removed from the Android asset copy so the game does not need a CDN to start.

- Application ID (debug): `uz.sinnaq.game.debug`
- Minimum Android: API 26
- Compile/target SDK: 35
- Java: 17
- Gradle: 8.9
- Build command in CI: `gradle :app:assembleDebug`
- Asset preparation: `npm install && npm run prepare:android-assets`
- Offline package test: `node scripts/test-android-assets.mjs`

GitHub Actions workflow: `.github/workflows/android-apk.yml`. A successful run uploads an installable debug APK artifact named `SINNAQ-Android-debug-<commit>`. Debug APK is for testing and is not a Play Store signed release. Weather's optional "live" mode still needs an internet connection; local game code and bundled regional data are packaged in the APK.
