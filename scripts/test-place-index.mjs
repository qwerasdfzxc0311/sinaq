import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
import assert from 'node:assert/strict';
const dir=fs.mkdtempSync(path.join(os.tmpdir(),'sinnaq-place-index-'));
const manifest={schemaVersion:2,status:'ready',chunks:[{id:'0_0'}]};
fs.writeFileSync(path.join(dir,'manifest.json'),JSON.stringify(manifest));
fs.writeFileSync(path.join(dir,'chunk-0_0.json'),JSON.stringify({places:[
 {id:'node/1',name:'Nókis',kind:'city',coordinates:[59.6176,42.46]},
 {id:'node/2',name:'',kind:'shop',coordinates:[59.62,42.46]},
 {id:'node/3',name:'Dárixana',kind:'pharmacy',coordinates:[59.63,42.45]},
 {id:'node/1',name:'Nókis',kind:'city',coordinates:[59.6176,42.46]}
]}));
const run=spawnSync(process.execPath,['scripts/build-place-index.mjs',dir],{encoding:'utf8'});
assert.equal(run.status,0,run.stderr||run.stdout);
const updated=JSON.parse(fs.readFileSync(path.join(dir,'manifest.json'),'utf8'));
const index=JSON.parse(fs.readFileSync(path.join(dir,'places-index.json'),'utf8'));
assert.equal(index.count,2);
assert.ok(index.places.every(p=>Array.isArray(p.names)&&p.names.includes(p.name)));
assert.equal(updated.namedPlaceCount,2);
assert.equal(updated.placeIndexUrl,'./data/world/places-index.json');
assert.equal(updated.placeIndexSha256.length,64);
assert.deepEqual(index.places.map(p=>p.name),['Dárixana','Nókis']);
fs.rmSync(dir,{recursive:true,force:true});
console.log('Place-index regression test passed');
