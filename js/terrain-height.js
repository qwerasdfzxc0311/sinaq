// Convert Copernicus DEM metres to PlaneGeometry local Z.
// PlaneGeometry is rotated by -PI/2 around X, so positive local Z becomes positive world Y.
export function demHeightToLocalZ(height, nodata = -32768) {
  return Number.isFinite(height) && height !== nodata ? height : 0;
}
