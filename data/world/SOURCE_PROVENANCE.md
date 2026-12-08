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
- Build timestamp (UTC): 2026-12-08T07:25:35Z
- Build output: 2 km chunks, local equirectangular metres centred on Nukus for chunk indexing, WGS84 longitude/latitude retained for game geometry.

## Generated dataset validation
- Result: PASS — GitHub Actions regional build run 48010375606 (2026-12-08).
- Chunks: 13,566; total chunk JSON: 80,179,450 bytes; largest chunk: 1,651,148 bytes.
- Clipped records: roads 61,784; buildings 169,340; waterways 11,514; water areas 4,830; place/POI points 12,964.
- Unique OSM feature IDs: roads 41,025; buildings 166,193; waterways 4,574; water areas 843; place/POI points 12,964.
- Named places in searchable index: 7,662. Index SHA-256: 6bf4ece820ebadcf30fc201bf921dd29749b687e6cbb96009acdff3dc32373d2.
- Validation checked manifest counts, chunk file identity, coordinate-to-chunk bounds and named POI index coverage. Detailed machine-readable report: VALIDATION_REPORT.json.
