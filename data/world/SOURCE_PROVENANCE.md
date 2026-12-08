# Regional world data provenance
- Roads, buildings, waterways and place features: OpenStreetMap via Geofabrik Uzbekistan extract.
- Boundary: geoBoundaries UZB ADM1, gbOpen current API snapshot; exact boundary ID, year, licence and file checksum are recorded below.
- Boundary API: https://www.geoboundaries.org/api/current/gbOpen/UZB/ADM1/
- Geofabrik source: https://download.geofabrik.de/asia/uzbekistan.html
- OSM attribution: © OpenStreetMap contributors.
- ODbL 1.0 applies to the OSM-derived database; preserve attribution and share-alike obligations.
- The Geofabrik PBF is downloaded at build time; its exact checksum and build timestamp are recorded below.
- Geofabrik PBF SHA-256: 50bae786533de1e78de33684161e243808ff3c0431aca8b26c4fa8b9cdfd7c5b
- Boundary ID: UZB-ADM1-4885205
- Boundary year: 2017
- Boundary licence: Open Data Commons Open Database License 1.0
- Boundary GeoJSON SHA-256: c71fc3cb16cde4cbaa32b1f2a3f7a9e4dcf7da624ebc818bf51de6e210fd948a
- Build timestamp (UTC): 2026-12-08T07:03:58Z
- Build output: 2 km chunks, local equirectangular metres centred on Nukus for chunk indexing, WGS84 longitude/latitude retained for game geometry.


## Generated dataset validation
- Chunk count: 10,632
- Chunk JSON total size: 72,109,637 bytes; largest chunk: 1,528,383 bytes
- Unique road feature IDs: 41,025 (61,784 clipped chunk records)
- Unique building feature IDs: 166,192 (169,339 clipped chunk records)
- Unique waterway feature IDs: 4,574 (11,514 clipped chunk records)
- Place/POI points: 7,309; named places in searchable index: 4,765
- Coordinate/chunk-boundary and manifest integrity validation: PASS, GitHub Actions run 48008255398 (2026-12-08)
