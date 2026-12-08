import assert from 'node:assert/strict';
import * as THREE from 'three';
import {MissionEngine, CAMPAIGN, CAMPAIGN_MISSION_COUNT} from '../js/mission-engine.js';

assert.equal(CAMPAIGN.length, 10, 'The campaign must contain ten chapters');
assert.equal(CAMPAIGN_MISSION_COUNT, 30, 'The campaign must contain thirty authored missions');
for (const chapter of CAMPAIGN) {
  assert.ok(chapter.title && chapter.description);
  assert.equal(chapter.missions.length, 3, chapter.title + ' must contain three missions');
  for (const mission of chapter.missions) {
    assert.ok(mission.id && mission.title && mission.desc && mission.objective && mission.dialog);
    assert.ok(['settlement','service','market','transport','landmark'].includes(mission.targetClass));
  }
}

const kinds = ['village','town','shop','marketplace','bus_station','railway_station','police','hospital','museum','viewpoint','fuel','school'];
const placeIndex = Array.from({length: 80}, (_, index) => ({
  id: 'place-' + index,
  name: 'Test place ' + index,
  kind: kinds[index % kinds.length],
  coordinates: [59.6166 + index * .001, 42.4619 + index * .0007]
}));
const player = {position: new THREE.Vector3(0,0,0)};
const regional = {enabled:true,player,placeIndex,getElevationAt:()=>0};
const engine = new MissionEngine(new THREE.Scene(), regional);
engine.syncRegional(1);
assert.equal(engine.positioned, true, 'Every mission must receive a real indexed place');
assert.equal(new Set(engine.steps.map(step => step.targetId)).size, 30, 'Mission targets must not repeat when enough places exist');

player.position.set(engine.steps[0].x,0,engine.steps[0].z);
const first = engine.interact(player);
assert.equal(first.ok,true);
assert.equal(first.awaitingChoice,undefined);
assert.equal(engine.index,1,'A normal mission should advance');

engine.index = 11;
engine.updateMarker();
const choiceMission = engine.current;
player.position.set(choiceMission.x,0,choiceMission.z);
const prompt = engine.interact(player);
assert.equal(prompt.awaitingChoice,true,'The fourth chapter decision must pause progression');
assert.equal(engine.index,11,'A choice must not auto-advance');
const selected = engine.choose('protect_witness');
assert.equal(selected.ok,true);
assert.equal(engine.decisions['04-03'],'protect_witness');
assert.equal(engine.branchStats.trust,2);
assert.equal(engine.branchStats.evidence,1);
assert.equal(engine.index,12);

engine.index = 29;
engine.completed = false;
engine.updateMarker();
const finalMission = engine.current;
player.position.set(finalMission.x,0,finalMission.z);
const finalPrompt = engine.interact(player);
assert.equal(finalPrompt.awaitingChoice,true);
const ending = engine.choose('evidence_public');
assert.equal(ending.complete,true);
assert.equal(engine.completed,true);
assert.equal(engine.ending,'open_review');

const saved = engine.serialize();
const restored = new MissionEngine(new THREE.Scene(), regional);
restored.restore(saved);
assert.equal(restored.completed,true);
assert.equal(restored.ending,'open_review');
assert.equal(restored.decisions['04-03'],'protect_witness');
assert.equal(restored.branchStats.evidence,4);

console.log('Ten-chapter campaign, regional targets, branching choices and save/restore tests passed');
