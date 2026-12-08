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
- Build timestamp (UTC): 2026-12-08T08:45:27Z
- Build output: 2 km chunks, local equirectangular metres centred on Nukus for chunk indexing, WGS84 longitude/latitude retained for game geometry.

## Elevation terrain
- Source: Copernicus DEM GLO-90, 2021 release, public AWS COG bucket copernicus-dem-90m (EU Central).
- Product is a Digital Surface Model (DSM), not a bare-earth cadastral survey; it can include buildings and vegetation.
- Source resolution: 3 arc-seconds (approximately 90 m).
- Samples are attached to the existing 2 km OSM chunks as 26 x 26 integer-metre grids. -32768 marks no-data, including locations outside the reference boundary or unavailable ocean tiles.
- The source does not provide Aral seabed bathymetry. No seabed elevations are fabricated; no-data remains explicit.
- Public source registry: https://registry.opendata.aws/copernicus-dem/
- DEM boundary geometry SHA-256: 16b32905748e74048582ec7a6b244f6bd8c5414acc9756d825489f65d9f5e299
- DEM processing timestamp (UTC): 2026-12-08T08:48:03Z
