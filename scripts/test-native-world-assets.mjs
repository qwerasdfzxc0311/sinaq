import assert from 'node:assert/strict';
import {readFileSync, existsSync} from 'node:fs';
import {join} from 'node:path';

const root='android/app/src/main/assets/world';
const files=['chunk--1_0.json','chunk--1_-1.json','chunk-0_0.json','chunk-0_-1.json'];
let totals={roads:0,buildings:0,waterways:0,places:0,terrainSamples:0};
const ids=new Set();
for(const name of files){
  const path=join(root,name);
  assert.ok(existsSync(path),`missing bundled regional chunk: ${name}`);
  const chunk=JSON.parse(readFileSync(path,'utf8'));
  assert.ok(chunk.id && Array.isArray(chunk.bounds) && chunk.bounds.length===4,`invalid chunk metadata: ${name}`);
  for(const key of ['roads','buildings','waterways','waterAreas','places']) assert.ok(Array.isArray(chunk[key]),`missing ${key}: ${name}`);
  const terrain=chunk.terrain;
  assert.ok(terrain && terrain.width===26 && terrain.height===26,`invalid terrain grid: ${name}`);
  assert.equal(terrain.heights.length,676,`terrain sample count mismatch: ${name}`);
  for(const road of chunk.roads){
    assert.ok(Array.isArray(road.coordinates) && road.coordinates.length>=2,`invalid road geometry: ${name}`);
    for(const p of road.coordinates) assert.ok(Number.isFinite(p[0])&&Number.isFinite(p[1])&&p[0]>55&&p[0]<65&&p[1]>38&&p[1]<46,'road coordinate outside Karakalpakstan source extent');
  }
  for(const building of chunk.buildings) assert.ok(Array.isArray(building.coordinates)&&building.coordinates.length>=4,'invalid building footprint');
  for(const place of chunk.places) assert.ok(Array.isArray(place.coordinates)&&place.coordinates.length===2,'invalid place coordinate');
  ids.add(chunk.id);
  for(const key of ['roads','buildings','waterways','places']) totals[key]+=chunk[key].length;
  totals.terrainSamples+=terrain.heights.length;
}
assert.equal(ids.size,4,'four distinct Nukus chunks must be bundled');
assert.ok(totals.roads>3000 && totals.buildings>9000 && totals.waterways>100 && totals.places>3000,'bundled world coverage is unexpectedly small');
const attribution=readFileSync(join(root,'ATTRIBUTION.txt'),'utf8');
assert.match(attribution,/OpenStreetMap contributors/);
assert.match(attribution,/ODbL/i);
console.log('Native world asset checks passed',JSON.stringify(totals));
