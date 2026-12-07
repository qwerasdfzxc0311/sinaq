# KNOWN_ISSUES.md

## Known Issues — SINNAQ Project

### 1. Repository State
- **Status**: Initial audit only — no gameplay code yet
- **Issue**: Missing core engine modules (World Engine, Character Engine, etc.)
- **Progress**: Found only README.md and TEST_AGENT.md

### 2. 3D World / Map
- **Issue**: No terrain data loaded yet
- **Progress**: Need to integrate OpenStreetMap or custom tile maps
- **Expected**: Karakalpog'iston geographic map with all regions

### 3. Geographic Data
- **Issue**: OpenStreetMap licensing verification needed
- **Progress**: Regions identified: Nukus, Mo'ynoq, Qo'ng'irot, Chimboy, Taxiatosh, Xo'jayli, Kegeyli, Qonliko'l, Shumanay, Qorao'zak, Taxtako'pir, Beruniy, To'rtko'l, Ellikqal'a, Amudaryo
- **Fix**: Map tiles or geoJSON data loading

### 4. Character Controller
- **Issue**: No player or NPC controllers implemented
- **Progress**: Basic structure planned in TECHNICAL_ARCHITECTURE.md
- **Fix**: Three.js OrbitControls or custom joystick for desktop/mobile

### 5. Mobile Optimization
- **Issue**: No sensor joystick or touch controls yet
- **Progress**: Mobile Controller module designed in architecture
- **Fix**: Add touch buttons for accelerate, brake, jump, shoot

### 6. Performance
- **Issue**: World streaming and LOD not implemented
- **Progress**: Planned in architecture phase
- **Fix**: Three.js LOD, chunk-based loading

### 7. Save/Load System
- **Issue**: No save functionality implemented
- **Progress**: Save System module designed
- **Fix**: LocalStorage or IndexedDB for game state

### 8. Audio
- **Issue**: No music or SFX implemented
- **Progress**: Audio Engine module designed
- **Fix**: Load background music and sound effects

### 9. Mission System
- **Issue**: No missions or objectives defined yet
- **Progress**: 10 major missions planned in project plan
- **Fix**: Create mission scripts with objectives

### 10. Cinematic Intro
- **Issue**: No intro cinematic created
- **Progress**: Planned in GTA-style opening
- **Fix**: Intro sequence with atmosphere, Nukus landscape, character introduction

---

*All issues will be resolved in upcoming phases.*