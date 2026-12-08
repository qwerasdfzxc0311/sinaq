import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
import assert from 'node:assert/strict';
const root=fs.mkdtempSync(path.join(os.tmpdir(),'sinnaq-world-test-'));
const input=path.join(root,'sample.geojson'),out=path.join(root,'out');
const fc={type:'FeatureCollection',features:[
 {type:'Feature',id:'road-1',properties:{highway:'primary',name:'Test road'},geometry:{type:'LineString',coordinates:[[59.56,42.4619],[59.67,42.4619]]}},
 {type:'Feature',id:'building-1',properties:{building:'yes','building:levels':'2'},geometry:{type:'Polygon',coordinates:[[[59.598,42.455],[59.635,42.455],[59.635,42.469],[59.598,42.469],[59.598,42.455]]]}},
 {type:'Feature',id:'place-1',properties:{place:'town',name:'Nókis','name:ru':'Нукус'},geometry:{type:'Point',coordinates:[59.6166,42.4619]}},
 {type:'Feature',id:'shop-1',properties:{shop:'supermarket',name:'Bazar'},geometry:{type:'Polygon',coordinates:[[[59.617,42.461],[59.619,42.461],[59.619,42.463],[59.617,42.463],[59.617,42.461]]]}},\n {type:'Feature',id:'lake-1',properties:{natural:'water',name:'Kól'},geometry:{type:'Polygon',coordinates:[[[59.598,42.455],[59.635,42.455],[59.635,42.469],[59.598,42.469],[59.598,42.455]]]}}
]};
fs.writeFileSync(input,JSON.stringify(fc));
const run=spawnSync(process.execPath,['scripts/build-world-data.mjs',input,out],{encoding:'utf8'});
assert.equal(run.status,0,run.stderr||run.stdout);
const manifest=JSON.parse(fs.readFileSync(path.join(out,'manifest.json'),'utf8'));
assert.equal(manifest.status,'ready');
assert.ok(manifest.chunks.length>2,'line and polygon should be split into multiple chunks');
assert.ok(manifest.featureCounts.roads>1,'road should be clipped across chunks');
assert.ok(manifest.featureCounts.buildings>1,'building footprint should be clipped across chunks');
assert.equal(manifest.featureCounts.places,2,'point and polygon POI anchors should be retained');\nassert.ok(manifest.featureCounts.waterAreas>1,'water polygons should be clipped across chunks');
const placeBuild=spawnSync(process.execPath,['scripts/build-place-index.mjs',out],{encoding:'utf8'});assert.equal(placeBuild.status,0,placeBuild.stderr||placeBuild.stdout);const placeIndex=JSON.parse(fs.readFileSync(path.join(out,'places-index.json'),'utf8'));assert.equal(placeIndex.count,2);assert.ok(placeIndex.places.find(p=>p.name==='Nókis').names.includes('Нукус'));
const M=111320,C=Math.cos(42.4619*Math.PI/180),origin={lon:59.6166,lat:42.4619};
const project=([lon,lat])=>[(lon-origin.lon)*M*C,-(lat-origin.lat)*M];
for(const meta of manifest.chunks){const chunk=JSON.parse(fs.readFileSync(path.join(out,meta.file||('chunk-'+meta.id+'.json')),'utf8'));for(const feature of [...chunk.roads,...chunk.buildings,...chunk.waterAreas])for(const [lon,lat] of feature.coordinates){const [x,z]=project([lon,lat]);assert.ok(x>=meta.bounds[0]-.1&&x<=meta.bounds[2]+.1,meta.id+' x outside chunk');assert.ok(z>=meta.bounds[1]-.1&&z<=meta.bounds[3]+.1,meta.id+' z outside chunk')}}
console.log('World-data pipeline test passed:',manifest.chunks.length,'chunks');
fs.rmSync(root,{recursive:true,force:true});
