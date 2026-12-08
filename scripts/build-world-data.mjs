#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';

const input=process.argv[2],out=process.argv[3]||'data/world';
if(!input){console.error('Usage: node scripts/build-world-data.mjs clipped-karakalpakstan.geojson [output-dir]');process.exit(2)}
const ORIGIN={lat:42.4619,lon:59.6166},M=111320,C=Math.cos(ORIGIN.lat*Math.PI/180),SIZE=2000;
const project=([lon,lat])=>[(lon-ORIGIN.lon)*M*C,-(lat-ORIGIN.lat)*M];
const unproject=([x,z])=>[x/(M*C)+ORIGIN.lon,-z/M+ORIGIN.lat];
const fc=JSON.parse(fs.readFileSync(input,'utf8'));
if(fc.type!=='FeatureCollection'||!Array.isArray(fc.features))throw Error('Expected GeoJSON FeatureCollection');
const chunks=new Map(),stats={roads:0,buildings:0,waterways:0,waterAreas:0,places:0};
const idOf=(f,i)=>String(f.id??f.properties?.['@id']??f.properties?.osm_id??i);
function chunkFor(x,z){const ix=Math.floor(x/SIZE),iz=Math.floor(z/SIZE),id=ix+'_'+iz;if(!chunks.has(id))chunks.set(id,{id,bounds:[ix*SIZE,iz*SIZE,(ix+1)*SIZE,(iz+1)*SIZE],roads:[],buildings:[],waterways:[],waterAreas:[],places:[]});return chunks.get(id)}
function clipSegment(a,b,r){let t0=0,t1=1,dx=b[0]-a[0],dz=b[1]-a[1];const p=[-dx,dx,-dz,dz],q=[a[0]-r[0],r[2]-a[0],a[1]-r[1],r[3]-a[1]];for(let i=0;i<4;i++){if(p[i]===0){if(q[i]<0)return null;continue}const t=q[i]/p[i];if(p[i]<0){if(t>t1)return null;t0=Math.max(t0,t)}else{if(t<t0)return null;t1=Math.min(t1,t)}}return[[a[0]+t0*dx,a[1]+t0*dz],[a[0]+t1*dx,a[1]+t1*dz]]}
function clipLine(points,bounds){const out=[];let part=[];for(let i=1;i<points.length;i++){const seg=clipSegment(points[i-1],points[i],bounds);if(!seg){if(part.length>1)out.push(part);part=[];continue}const [a,b]=seg;if(!part.length||Math.hypot(part.at(-1)[0]-a[0],part.at(-1)[1]-a[1])>.05){if(part.length>1)out.push(part);part=[a]}part.push(b)}if(part.length>1)out.push(part);return out}
function clipRing(ring,b){let p=ring.slice(0,-1);const edges=[{inside:v=>v[0]>=b[0],cross:(a,c)=>intersectX(a,c,b[0])},{inside:v=>v[0]<=b[2],cross:(a,c)=>intersectX(a,c,b[2])},{inside:v=>v[1]>=b[1],cross:(a,c)=>intersectY(a,c,b[1])},{inside:v=>v[1]<=b[3],cross:(a,c)=>intersectY(a,c,b[3])}];for(const e of edges){const input=p;p=[];if(!input.length)break;let s=input.at(-1);for(const v of input){if(e.inside(v)){if(!e.inside(s))p.push(e.cross(s,v));p.push(v)}else if(e.inside(s))p.push(e.cross(s,v));s=v}}return p.length>=3?[...p,p[0]]:null}
function intersectX(a,b,x){const t=(x-a[0])/(b[0]-a[0]||1e-12);return[x,a[1]+t*(b[1]-a[1])]}
function intersectY(a,b,y){const t=(y-a[1])/(b[1]-a[1]||1e-12);return[a[0]+t*(b[0]-a[0]),y]}
function polygonChunks(ring,fn){const pts=ring.map(project),xs=pts.map(p=>p[0]),zs=pts.map(p=>p[1]);for(let x=Math.floor(Math.min(...xs)/SIZE);x<=Math.floor(Math.max(...xs)/SIZE);x++)for(let z=Math.floor(Math.min(...zs)/SIZE);z<=Math.floor(Math.max(...zs)/SIZE);z++){const c=chunkFor((x+.5)*SIZE,(z+.5)*SIZE),clipped=clipRing(pts,c.bounds);if(clipped)fn(c,clipped.map(unproject))}}
function lineChunks(line,fn){const pts=line.map(project);if(pts.length<2)return;const xs=pts.map(p=>p[0]),zs=pts.map(p=>p[1]);for(let x=Math.floor(Math.min(...xs)/SIZE);x<=Math.floor(Math.max(...xs)/SIZE);x++)for(let z=Math.floor(Math.min(...zs)/SIZE);z<=Math.floor(Math.max(...zs)/SIZE);z++){const c=chunkFor((x+.5)*SIZE,(z+.5)*SIZE);for(const part of clipLine(pts,c.bounds))fn(c,part.map(unproject))}}
function pointFeature(f,i,t,coordinates=f.geometry.coordinates){const pp=project(coordinates),c=chunkFor(pp[0],pp[1]);c.places.push({id:idOf(f,i),coordinates,name:t['name:kaa']||t.name||t['name:uz']||t['name:ru']||'',kind:t.place||t.amenity||t.shop||t.tourism||t.leisure||t.office||t.public_transport||t.railway||'poi',tags:t});stats.places++}
function polygonPoint(ring){let area=0,cx=0,cy=0;for(let i=1;i<ring.length;i++){const [x,y]=ring[i-1],[u,v]=ring[i],cross=x*v-u*y;area+=cross;cx+=(x+u)*cross;cy+=(y+v)*cross}if(Math.abs(area)<1e-12){const pts=ring.slice(0,-1);return[pts.reduce((s,p)=>s+p[0],0)/pts.length,pts.reduce((s,p)=>s+p[1],0)/pts.length]}return[cx/(3*area),cy/(3*area)]}
for(let i=0;i<fc.features.length;i++){const f=fc.features[i],p=f.properties||{},t=p.tags||p,g=f.geometry;if(!g)continue;
 if(g.type==='Point'){if(t.place||t.amenity||t.shop||t.tourism||t.leisure||t.office||t.public_transport||t.railway)pointFeature(f,i,t);continue}
 const isBuilding=!!t.building,isRoad=!!t.highway,isWater=!!t.waterway,isWaterArea=t.natural==='water'||!!t.water||t.landuse==='reservoir',isPoi=!!(t.amenity||t.shop||t.tourism||t.leisure||t.office);if(!isBuilding&&!isRoad&&!isWater&&!isWaterArea&&!isPoi)continue;
 const kind=isBuilding?'buildings':isRoad?'roads':'waterways',push=(c,coordinates)=>{c[kind].push({id:idOf(f,i),coordinates,tags:t});stats[kind]++};
 if(isBuilding){const polygons=g.type==='Polygon'?[g.coordinates]:g.type==='MultiPolygon'?g.coordinates:[];for(const poly of polygons){if(poly[0])polygonChunks(poly[0],push)}}if(isWaterArea){const polygons=g.type==='Polygon'?[g.coordinates]:g.type==='MultiPolygon'?g.coordinates:[];for(const poly of polygons){if(poly[0])polygonChunks(poly[0],(chunk,coordinates)=>{chunk.waterAreas.push({id:idOf(f,i),coordinates,tags:t});stats.waterAreas++})}}if(isRoad||isWater){const lines=g.type==='LineString'?[g.coordinates]:g.type==='MultiLineString'?g.coordinates:[];for(const line of lines)lineChunks(line,push)}if(isPoi){const polygons=g.type==='Polygon'?[g.coordinates]:g.type==='MultiPolygon'?g.coordinates:[];const ring=polygons.reduce((best,poly)=>poly[0]&&(!best||poly[0].length>best.length)?poly[0]:best,null);if(ring)pointFeature(f,i,t,polygonPoint(ring))}
}
for(const [id,chunk] of chunks)if(!chunk.roads.length&&!chunk.buildings.length&&!chunk.waterways.length&&!chunk.waterAreas.length&&!chunk.places.length)chunks.delete(id);
fs.mkdirSync(out,{recursive:true});
for(const name of fs.readdirSync(out))if(/^chunk-.*\.json$/.test(name))fs.unlinkSync(path.join(out,name));
fs.rmSync(path.join(out,'chunks'),{recursive:true,force:true});
const manifest={schemaVersion:2,status:chunks.size?'ready':'pending',sourceFile:path.basename(input),generatedAt:new Date().toISOString(),source:'OpenStreetMap clipped GeoJSON',license:'ODbL-1.0',attribution:'© OpenStreetMap contributors',origin:ORIGIN,projection:'local equirectangular metres centred on Nukus; chunk geometry retained as WGS84 lon/lat',chunkSizeMeters:SIZE,featureCounts:{...stats},chunks:[]};
for(const [id,c] of chunks){const ix=id.split('_')[0],file='chunks/'+ix+'/chunk-'+id+'.json',target=path.join(out,file);fs.mkdirSync(path.dirname(target),{recursive:true});fs.writeFileSync(target,JSON.stringify(c));manifest.chunks.push({id,file,url:'./data/world/'+file,bounds:c.bounds,roads:c.roads.length,buildings:c.buildings.length,waterways:c.waterways.length,waterAreas:c.waterAreas.length,places:c.places.length})}
manifest.chunks.sort((a,b)=>a.id.localeCompare(b.id,undefined,{numeric:true}));
fs.writeFileSync(path.join(out,'manifest.json'),JSON.stringify(manifest,null,2)+'\n');
console.log(JSON.stringify({chunks:chunks.size,inputFeatures:fc.features.length,featureCounts:stats},null,2));
