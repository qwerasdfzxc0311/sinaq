# SINNAQ regional map data pipeline

1. Download a dated Uzbekistan OSM PBF from https://download.geofabrik.de/asia/uzbekistan/.
2. Obtain a verified Karakalpakstan administrative boundary polygon. Check publisher, version and licence; do not approximate it with a hand-made bounding box.
3. Clip the PBF to that polygon with Osmium, then export roads, building footprints and waterways to GeoJSON while retaining OSM tags.
4. Run: node scripts/build-world-data.mjs clipped-karakalpakstan.geojson data/world
5. Inspect coverage and feature counts against the boundary and source. Missing rural OSM features must remain marked as gaps, not invented.
6. Record source URL/date, boundary source/version, licence and transformation steps with each data release.

OSM data is ODbL 1.0. Display © OpenStreetMap contributors and preserve ODbL/share-alike obligations for derived databases. Optional elevation can use Copernicus DEM only after its attribution/licence is recorded.

The runtime streamer loads nearby 2 km chunks from a ready manifest and unloads distant chunks. Building shells use real footprint polygons but approximate height from OSM tags. Private room layouts are not supplied by OSM and remain generated game interiors, not surveyed real interiors.

Current manifest intentionally remains pending until the actual regional source files have been processed and checked.
