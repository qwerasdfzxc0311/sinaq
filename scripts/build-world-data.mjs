#!/usr/bin/env node
import fs from 'node:fs';import path from 'node:path';
const input=process.argv[2],out=process.argv[3]||'data/world';
if(!input){console.error('Usage: node scripts/build-world-data.mjs clipped-karakalpakstan.geojson [output-dir]');process.exit(2)}
const O={lat:42.4619,lon:59.6166},M=111320,C=Math.cos(O.lat*Math.PI/180),SIZE=2000;
const project=([lon,lat])=>[(lon-O.lon)*M*C,-(lat-O.lat)*M],fc=JSON.parse(fs.readFileSync(input,'utf8'));
if(fc.type!=='FeatureCollection'||!Array.isArray(fc.features))throw Error('Expected GeoJSON FeatureCollection');
const chunks=new Map();
function add(kind,line,tags){if(!Array.isArray(line)||line.length<2)return;const ps=line.map(project),xs=ps.map(p=>p[0]),zs=ps.map(p=>p[1]),a=Math.floor(Math.min(...xs)/SIZE),b=Math.floor(Math.max(...xs)/SIZE),c=Math.floor(Math.min(...zs)/SIZE),d=Math.floor(Math.max(...zs)/SIZE);for(let x=a;x<=b;x++)for(let z=c;z<=d;z++){const id=x+'_'+z;if(!chunks.has(id))chunks.set(id,{id,bounds:[x*SIZE,z*SIZE,(x+1)*SIZE,(z+1)*SIZE],roads:[],buildings:[],waterways:[]});chunks.get(id)[kind].push({coordinates:line,tags:tags||{}})}}
for(const f of fc.features){const p=f.properties||{},t=p.tags||p,g=f.geometry;if(!g)continue;if(t.building){const ring=g.type==='Polygon'?g.coordinates[0]:g.type==='MultiPolygon'?g.coordinates[0][0]:null;if(ring)add('buildings',ring,t)}else if(t.highway||t.waterway){const kind=t.highway?'roads':'waterways',lines=g.type==='LineString'?[g.coordinates]:g.type==='MultiLineString'?g.coordinates:[];for(const line of lines)add(kind,line,t)}}
fs.mkdirSync(out,{recursive:true});const manifest={schemaVersion:1,status:chunks.size?'ready':'pending',sourceFile:path.basename(input),sourceDate:new Date().toISOString(),source:'OpenStreetMap regional extract',license:'ODbL-1.0',attribution:'© OpenStreetMap contributors',origin:O,chunkSizeMeters:SIZE,chunks:[]};
for(const [id,c] of chunks){const file='chunk-'+id+'.json';fs.writeFileSync(path.join(out,file),JSON.stringify(c));manifest.chunks.push({id,url:'./data/world/'+file,bounds:c.bounds,roads:c.roads.length,buildings:c.buildings.length,waterways:c.waterways.length})}
fs.writeFileSync(path.join(out,'manifest.json'),JSON.stringify(manifest,null,2)+'\n');console.log('Built',chunks.size,'chunks from',fc.features.length,'features');