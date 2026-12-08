#!/usr/bin/env python3
"""Attach sampled Copernicus GLO-90 elevation grids to existing 2 km OSM chunks."""
import gzip, json, math, os, sys
import numpy as np
from osgeo import gdal, ogr

WORLD=sys.argv[1] if len(sys.argv)>1 else "data/world"
BOUNDARY=sys.argv[2] if len(sys.argv)>2 else ".world-build/karakalpakstan-boundary.geojson"
ORIGIN_LAT,ORIGIN_LON=42.4619,59.6166
METERS=111320.0
COS_LAT=math.cos(math.radians(ORIGIN_LAT))
GRID=26
NODATA=-32768

with open(os.path.join(WORLD,"manifest.json"),encoding="utf-8") as f:
    manifest=json.load(f)
with open(BOUNDARY,encoding="utf-8") as f:
    boundary_json=json.load(f)
boundary=ogr.CreateGeometryFromJson(json.dumps(boundary_json))
if boundary is None:
    raise RuntimeError("Could not parse Karakalpakstan boundary geometry")
boundary.AssignSpatialReference(ogr.osr.SpatialReference(wkt='GEOGCS["WGS 84",DATUM["WGS_1984",SPHEROID["WGS 84",6378137,298.257223563]],PRIMEM["Greenwich",0],UNIT["degree",0.0174532925199433]]'))
tile_cache={}
missing=set()

def tile_key(lat,lon):
    ns="N" if lat>=0 else "S"; ew="E" if lon>=0 else "W"
    name=f"Copernicus_DSM_COG_30_{ns}{abs(lat):02d}_00_{ew}{abs(lon):03d}_00_DEM"
    return name

def read_tile(lat,lon):
    key=(lat,lon)
    if key in tile_cache: return tile_cache[key]
    name=tile_key(lat,lon)
    url=f"/vsicurl/https://copernicus-dem-90m.s3.eu-central-1.amazonaws.com/{name}/{name}.tif"
    ds=gdal.Open(url)
    if ds is None:
        missing.add(f"{lat},{lon}")
        tile_cache[key]=None
        return None
    arr=ds.GetRasterBand(1).ReadAsArray()
    gt=ds.GetGeoTransform()
    nd=ds.GetRasterBand(1).GetNoDataValue()
    tile_cache[key]=(arr,gt,nd)
    return tile_cache[key]

def sample(lon,lat):
    lat0,lon0=math.floor(lat),math.floor(lon)
    tile=read_tile(lat0,lon0)
    if tile is None: return NODATA
    arr,gt,nd=tile
    px=(lon-gt[0])/gt[1]
    py=(lat-gt[3])/gt[5]
    col=int(round(px)); row=int(round(py))
    if row<0 or col<0 or row>=arr.shape[0] or col>=arr.shape[1]: return NODATA
    value=float(arr[row,col])
    if (nd is not None and value==nd) or not math.isfinite(value): return NODATA
    value=max(-1000,min(9000,value))
    return int(round(value))

chunks=manifest["chunks"]
written=0
valid=0
for number,meta in enumerate(chunks,1):
    file=os.path.join(WORLD,meta.get("file",f"chunk-{meta['id']}.json"))
    with open(file,encoding="utf-8") as f: chunk=json.load(f)
    x0,z0,x1,z1=meta["bounds"]
    heights=[]
    for iz in range(GRID):
        z=z0+(z1-z0)*iz/(GRID-1)
        lat=ORIGIN_LAT-z/METERS
        for ix in range(GRID):
            x=x0+(x1-x0)*ix/(GRID-1)
            lon=ORIGIN_LON+x/(METERS*COS_LAT)
            pt=ogr.Geometry(ogr.wkbPoint);pt.AddPoint(lon,lat)
            if not boundary.Contains(pt):
                h=NODATA
            else:
                h=sample(lon,lat)
            heights.append(h)
            if h!=NODATA: valid+=1
    chunk["terrain"]={"width":GRID,"height":GRID,"spacingMeters":(x1-x0)/(GRID-1),"encoding":"int16-meters","nodata":NODATA,"heights":heights}
    with open(file,"w",encoding="utf-8") as f: json.dump(chunk,f,separators=(",",":"))
    written+=1
    if number%500==0: print(f"terrain chunks {number}/{len(chunks)}; tiles cached {len(tile_cache)}; valid samples {valid}",flush=True)

manifest["terrain"]={"status":"ready" if valid else "unavailable","source":"Copernicus DEM GLO-90 (2021) public AWS COG","resolutionArcSeconds":3,"gridPerChunk":GRID,"encoding":"int16 metres; -32768 means no data","nodata":NODATA,"sampleCount":written*GRID*GRID,"validSamples":valid,"missingSourceTiles":sorted(missing),"license":"Copernicus DEM GLO-90 free and open licence"}
with open(os.path.join(WORLD,"manifest.json"),"w",encoding="utf-8") as f: json.dump(manifest,f,indent=2);f.write("\n")
print(json.dumps({"chunks":written,"tilesRead":len([v for v in tile_cache.values() if v is not None]),"missingTiles":sorted(missing),"validSamples":valid,"totalSamples":written*GRID*GRID},indent=2))
if not valid: raise RuntimeError("No valid elevation samples were read; refusing to publish an empty terrain layer")
