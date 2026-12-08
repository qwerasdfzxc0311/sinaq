# SINNAQ regional map data pipeline

## Verified source endpoints

- Roads, buildings, waterways and mapped place features: OpenStreetMap via the daily Geofabrik Uzbekistan PBF extract. Geofabrik lists the current PBF at about 120 MB; the exact checksum is recorded for each build. Source: https://download.geofabrik.de/asia/uzbekistan.html
- Administrative boundary: geoBoundaries `gbOpen/UZB/ADM1` current API. The metadata currently reports boundary ID `UZB-ADM1-4885205`, 14 first-level units, boundary year 2017, and ODbL 1.0; it provides the full-resolution GeoJSON URL. The workflow downloads that URL and selects the Karakalpakstan feature by its name attributes, failing if the match is not unique. API: https://www.geoboundaries.org/api/current/gbOpen/UZB/ADM1/
- The boundary is a community-derived reference dataset, not a legal cadastral border survey. Its source metadata says the represented year is 2017.

## Automated build

A GitHub Actions workflow is configured to run on a push to `realistic-nukus-world-foundation` when the workflow or regional builder changes. It can also be manually dispatched once GitHub exposes the workflow. The build downloads the PBF and boundary metadata, fetches the full GeoJSON, extracts the unique Karakalpakstan polygon, clips OSM, filters roads/buildings/waterways/places, and builds 2 km chunks. It validates a non-empty ready manifest, writes provenance (boundary ID/year/licence, source checksums and build time), and commits generated `data/world` chunks to the feature branch.

## Runtime integration

`js/regional-world-stream.js` loads nearby chunks only when `manifest.json` has `status: ready`, and unloads distant chunks. The manifest remains `pending` until the real build succeeds and the resulting coverage is reviewed. The chunk builder retains WGS84 longitude/latitude in feature geometry and uses a local equirectangular projection centred on Nukus for chunk indexing.

## Accuracy and coverage limits

OSM is community-maintained and may omit roads/buildings, especially in rural areas. Building heights are approximate when source tags are absent. Building entry points currently use footprint-centre approximations; interiors are generated game layouts, not surveyed floor plans. The renderer uses simplified road tubes and extruded building shells. It is not yet a connected road graph, full traffic simulator, cadastral model, or terrain DEM. Polygon holes/courtyards and elevation alignment remain to be implemented.

## Licensing

Preserve © OpenStreetMap contributors attribution and ODbL 1.0 share-alike obligations for the OSM-derived database. Record geoBoundaries boundary licence and attribution from the actual metadata for each build. Do not describe the resulting data as official cadastral or legally authoritative.
