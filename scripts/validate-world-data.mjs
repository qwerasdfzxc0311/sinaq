#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';
import assert from 'node:assert/strict';
const dir=process.argv[2]||'data/world',manifest=JSON.parse(fs.readFileSync(path.join(dir,'manifest.json'),'utf8'));
assert.equal(manifest.status,'ready','manifest must be ready');
assert.ok(manifest.chunks.length>0,'manifest has no chunks');
const origin=manifest.origin,M=111320,C=Math.cos(origin.lat*Math.PI/180),project=([lon,lat])=>[(lon-origin.lon)*M*C,-(lat-origin.lat)*M];
const types=['roads','buildings','waterways','waterAreas','places'],counts=Object.fromEntries(types.map(k=>[k,0])),ids=Object.fromEntries(types.map(k=>[k,new Set()])),bounds=[Infinity,Infinity,-Infinity,-Infinity];
let bytes=0,namedPlaces=0,maxChunkBytes=0,terrainValid=0,terrainMissing=0;
for(const meta of manifest.chunks){const file=path.join(dir,meta.file||('chunk-'+meta.id+'.json')),stat=fs.statSync(file);bytes+=stat.size;maxChunkBytes=Math.max(maxChunkBytes,stat.size);const chunk=JSON.parse(fs.readFileSync(file,'utf8'));assert.equal(chunk.id,meta.id,'chunk ID mismatch');if(chunk.terrain){terrainChunks++;assert.equal(chunk.terrain.width,26,'terrain width mismatch');assert.equal(chunk.terrain.height,26,'terrain height mismatch');assert.equal(chunk.terrain.heights.length,676,'terrain sample count mismatch');for(const h of chunk.terrain.heights){if(h===chunk.terrain.nodata)terrainMissing++;else{assert.ok(Number.isInteger(h)&&h>=-1000&&h<=9000,'invalid terrain elevation');terrainValid++}}}if(chunk.terrain){assert.equal(chunk.terrain.width,26,'terrain width mismatch');assert.equal(chunk.terrain.height,26,'terrain height mismatch');assert.equal(chunk.terrain.heights.length,676,'terrain sample count mismatch');for(const h of chunk.terrain.heights){if(h===chunk.terrain.nodata)terrainMissing++;else{assert.ok(Number.isInteger(h)&&h>=-1000&&h<=9000,'invalid terrain elevation');terrainValid++}}}for(let i=0;i<4;i++)bounds[i]=i<2?Math.min(bounds[i],meta.bounds[i]):Math.max(bounds[i],meta.bounds[i]);for(const kind of types){const list=chunk[kind]||[];counts[kind]+=list.length;for(const f of list){ids[kind].add(String(f.id));if(kind==='places'&&String(f.name||'').trim())namedPlaces++;const coords=kind==='places'?[f.coordinates]:(f.coordinates||[]).map(x=>x);for(const coord of coords){if(!Array.isArray(coord)||coord.length<2)continue;const [x,z]=project(coord);assert.ok(x>=meta.bounds[0]-.3&&x<=meta.bounds[2]+.3&&z>=meta.bounds[1]-.3&&z<=meta.bounds[3]+.3,kind+' coordinate outside chunk '+meta.id)}}}}
for(const kind of types)assert.equal(counts[kind],(manifest.featureCounts[kind]??0),'manifest feature count mismatch for '+kind);
assert.ok(namedPlaces>1000,'expected a region-wide named POI dataset');
const index=JSON.parse(fs.readFileSync(path.join(dir,'places-index.json'),'utf8'));
assert.equal(index.count,manifest.namedPlaceCount,'named place index count mismatch');
assert.equal(index.count,namedPlaces,'named place index does not cover all named points');
if(manifest.terrain?.status==='ready')assert.ok(terrainValid>0,'terrain manifest is ready but no valid samples were found');const report={status:'PASS',chunks:manifest.chunks.length,chunkBytes:bytes,maxChunkBytes,chunkBoundsMeters:bounds,chunkFeatureRecords:counts,uniqueFeatureIds:Object.fromEntries(types.map(k=>[k,ids[k].size])),namedPlaces:index.count,terrain:{status:manifest.terrain?.status||'not-generated',validSamples:terrainValid,nodataSamples:terrainMissing}};
console.log(JSON.stringify(report,null,2));
