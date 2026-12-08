#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
const dir=process.argv[2]||'data/world',manifestPath=path.join(dir,'manifest.json');
const manifest=JSON.parse(fs.readFileSync(manifestPath,'utf8'));
if(manifest.status!=='ready')throw Error('Regional map manifest is not ready');
const byId=new Map();
const nameKeys=['name:kaa','name','name:uz','name:ru','name:en','official_name','int_name','alt_name','loc_name','short_name'];
for(const chunkMeta of manifest.chunks){const file=path.join(dir,chunkMeta.file||('chunk-'+chunkMeta.id+'.json'));const chunk=JSON.parse(fs.readFileSync(file,'utf8'));for(const p of chunk.places||[]){const name=String(p.tags?.['name:kaa']||p.name||p.tags?.name||p.tags?.['name:uz']||'').trim();const xy=p.coordinates;if(!name||!Array.isArray(xy)||xy.length<2||!Number.isFinite(xy[0])||!Number.isFinite(xy[1]))continue;const id=String(p.id),names=[...new Set(nameKeys.flatMap(k=>String(p.tags?.[k]||'').split(';').map(v=>v.trim()).filter(Boolean)))];if(!names.includes(name))names.unshift(name);if(!byId.has(id))byId.set(id,{id,name,names,kind:p.kind||'poi',coordinates:[xy[0],xy[1]],chunkId:chunkMeta.id})}}
const places=[...byId.values()].sort((a,b)=>a.name.localeCompare(b.name)||a.id.localeCompare(b.id));
const payload=JSON.stringify({schemaVersion:1,source:'OpenStreetMap clipped place and POI features',license:'ODbL-1.0',attribution:'© OpenStreetMap contributors',count:places.length,places});
fs.writeFileSync(path.join(dir,'places-index.json'),payload+'\n');
manifest.placeIndexUrl='./data/world/places-index.json';
manifest.namedPlaceCount=places.length;
manifest.placeIndexSha256=crypto.createHash('sha256').update(payload+'\n').digest('hex');
fs.writeFileSync(manifestPath,JSON.stringify(manifest,null,2)+'\n');
console.log(JSON.stringify({namedPlaces:places.length,sha256:manifest.placeIndexSha256,byKind:places.reduce((o,p)=>(o[p.kind]=(o[p.kind]||0)+1,o),{})},null,2));
