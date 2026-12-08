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
