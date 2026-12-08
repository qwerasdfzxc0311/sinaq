# SINNAQ — Native Android game

This directory contains the installable Android game target. It is a native Kotlin Android application using an OpenGL ES 2-compatible renderer on an OpenGL ES 3 context. It does not load the browser game in a WebView and does not require a web server or CDN at runtime.

## Build

Requirements: JDK 17, Android SDK platform 35, Android build-tools 35.0.0, Gradle 8.9.

From the repository root, first generate the complete offline world archive, then build:

```bash
python scripts/build_native_world_bundle.py
cd android
gradle :app:testDebugUnitTest :app:assembleDebug
```

The archive builder packages every chunk listed in `data/world/manifest.json` into `android/app/src/main/assets/world/world-data.zip`, writes the manifest and SHA-256 sidecar, and verifies every source chunk exists. GitHub Actions performs this step automatically.

APK output:

`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions builds the APK and publishes it as the `SINNAQ-native-debug-apk` workflow artifact.

## Current native vertical slice

- Full-screen landscape Android Activity, no WebView.
- OpenGL ES 3 rendering context with a third-person camera.
- Four real OSM 2 km chunks around Nukus, including road geometry, building footprints, waterways, place records and Copernicus DEM samples.
- Local offline world data bundled as Android assets.
- Touch joystick, camera drag, jump, sprint and interaction controls.
- Native A* road graph, visible 3D GPS route and HUD minimap.
- Polygon-aware building collision, simple wandering pedestrian state and contextual dialogue.
- Versioned SharedPreferences save data, 15-second autosave and manual save control; player, mission, camera and vehicle state persist.
- Basic player movement, collision against building bounds, a drivable vehicle state, pedestrian placeholders anchored around mapped POIs, and a three-stage starter objective.
- JVM tests for geographic projection, movement math and connected/disconnected A* road routing.
- Static world meshes are uploaded to GPU vertex buffers to reduce repeated CPU-to-GPU transfers.

## Known limitations — not release-ready

- The renderer currently extrudes simplified building footprints; it is not photorealistic building art.
- NPCs are simple placeholders, not yet full schedules/dialogue/behavior.
- Vehicle handling is an early movement model, not tyre/suspension simulation.
- Only the four central Nukus chunks are bundled in this first Android slice; the full regional streaming pipeline is still to be ported.
- District boundary polygons, all settlement coverage, the full 10-chapter story, combat, cinematic scenes, audio, save system and graphics settings remain to be implemented.
- Terrain sample row/column orientation needs visual comparison against a trusted map; do not assume the DSM is bare-earth or invent Aral seabed bathymetry.
- No physical Android device test has been completed yet.

Keep the web prototype as a reference implementation only. The shipping target is the native Android app.
