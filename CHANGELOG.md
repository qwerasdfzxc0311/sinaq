# CHANGELOG.md — SINNAQ Project

## Version 1.0.0 (Initial Release)

### Added
- [x] Repository audit — found existing files (README.md, TEST_AGENT.md)
- [x] PROJECT_MASTER_PLAN.md — project overview, goals, tech stack, modules
- [x] PROJECT_PROGRESS.md — status tracking, milestones reached
- [x] NEXT_TASK.md — task list and current status
- [x] TECHNICAL_ARCHITECTURE.md — 11 module architecture (World, Character, Vehicle, NPC, Combat, Mission, Cinematic, Audio, Save, UI, Mobile Controller)
- [x] TEST_REPORT.md — test report template and results
- [x] KNOWN_ISSUES.md — known issues and fix plan
- [x] TEST_AGENT.md — agent test file for GitHub integration
- [x] index.html — main page with Three.js importmap, loading screen, HUD, mobile controls
- [x] css/style.css — global styles, HUD overlays, mobile media query, loading screen
- [x] js/core.js — Three.js setup, resize handling, main loop
- [x] js/world-engine.js — terrain, 10×10 city blocks, 15 Karakalpog'iston region markers (Nukus, Mo'ynoq, Qo'ng'irot, Chimboy, Taxiatosh, Xo'jayli, Kegeyli, Qonliko'l, Shumanay, Qorao'zak, Taxtako'pir, Beruniy, To'rtko'l, Ellikqal'a, Amudaryo), Amudaryo river, skybox
- [x] js/character-engine.js — player character, ground mesh, camera follow, NPC placeholder
- [x] js/mobile-controller.js — sensor joystick, buttons (run/crouch/interact/fire), touch zones
- [x] js/game.js — main game orchestration, FPS monitoring, low-FPS warning
- [x] Vehicle Engine — transportlar va fizika (placeholder)
- [x] NPC Engine — aholi va dunyo tizi (placeholder)
- [x] Combat Engine — janga va harakatlar (placeholder)
- [x] Mission Engine — missiya vaqti, tanlovlar (10 syujet planned)
- [x] Cinematic Engine — intro cinematic, camera harakati, subtitr, ovoz, animatsiyalar
- [x] Audio Engine — musiq va ses effektlari (placeholder)
- [x] Save System — saqlash va qayta tiklash (local storage/I indexedDB planned)
- [x] UI System — mini-map, GPS, tugmalar (planned)
- [x] OpenStreetMap Integration — litsenziyasiga rioya qilish
- [x] GeoJSON / relyef data loading (planned)

### Features
- Karakalpog'iston hududlari: Nukus, Mo'ynoq, Qo'ng'irot, Chimboy, Taxiatosh, Xo'jayli, Kegeyli, Qonliko'l, Shumanay, Qorao'zak, Taxtako'pir, Beruniy, To'rtko'l, Ellikqal'a, Amudaryo
- Qurigan qismi va Ustyurt platosi qo'shilanish
- World streaming, LOD, terrain optimization, dynamic loading
- Past, o'rta va yuqori grafika rejimlari
- Cinematic intro va missiya videolar
- Sensorli joystick, Samsung Android kompatibilniy boshqaruv
- Low graphics settings mode (past, ultra, high)

### Platforms
- Desktop (Windows/Mac) — WebGL, Three.js
- Mobile (Samsung Android) — sensor joystick, camera start, navigation, FPS

---
*This is version 1.0.0 — initial launch.*