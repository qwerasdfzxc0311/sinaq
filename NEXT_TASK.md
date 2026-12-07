# SINNAQ — next implementation tasks

## Current verified state
- Current working branch: realistic-nukus-world-foundation. Keep main unchanged until explicit approval.
- Existing Nukus demo has limited Overpass geometry and procedural fallback; it is not the full regional map.
- Regional chunk streamer and GeoJSON chunk builder have been added. data/world/manifest.json is deliberately pending until real source data is processed.

## Priority sequence
1. Acquire and verify the Karakalpakstan administrative boundary polygon and dated Geofabrik Uzbekistan PBF; document licence and provenance.
2. Clip/export OSM roads, buildings and waterways; run scripts/build-world-data.mjs; inspect missing coverage and feature counts.
3. Add Copernicus DEM terrain chunks and align them to the same local coordinate system.
4. Replace synthetic demo houses with OSM footprint-linked enterable buildings; generate different room layouts based on building type/footprint and label interiors as generated.
5. Add vehicle physics, road-lane traffic, parking/garage and mobile driving controls.
6. Expand NPC population, navigation, schedules, pedestrian reactions and LOD.
7. Expand fictional wanted-level/police pursuit, warning, surrender/arrest and non-graphic game combat animations.
8. Add save/load, GPS/map, mission branching and full performance QA.
9. Test in desktop browser and Android Chrome/Samsung S22 Ultra; do not mark complete without runtime evidence.

## Current limitations
No verified region PBF or boundary polygon is committed. Regional manifest status is pending. No vehicle engine or complete traffic simulation exists yet. Interiors are generated game spaces, not real private floor plans. Browser runtime and Android performance have not been verified.
