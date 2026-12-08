import * as THREE from 'three';
import {CAMPAIGN, CAMPAIGN_MISSION_COUNT} from './story-campaign.js';

const ORIGIN = {lat: 42.4619, lon: 59.6166};
const METRES_PER_DEGREE = 111320;
const LAT_SCALE = Math.cos(ORIGIN.lat * Math.PI / 180);
const toWorld = ([lon, lat]) => new THREE.Vector3(
  (lon - ORIGIN.lon) * METRES_PER_DEGREE * LAT_SCALE,
  0,
  -(lat - ORIGIN.lat) * METRES_PER_DEGREE
);

const SETTLEMENTS = new Set(['city','town','village','hamlet','suburb','neighbourhood','locality','isolated_dwelling']);
const SERVICES = new Set(['police','hospital','clinic','doctors','school','college','university','bus_station','railway_station','post_office','fire_station','bank','atm','fuel']);
const MARKETS = new Set(['shop','supermarket','convenience','marketplace','restaurant','cafe','fast_food','bakery','pharmacy','clothes','hairdresser','fuel','bank','atm','car_repair','hotel','guest_house']);
const TRANSPORT = new Set(['bus_station','railway_station','ferry_terminal','fuel','parking','airport','helipad','taxi']);
const LANDMARKS = new Set(['museum','monument','attraction','viewpoint','archaeological_site','memorial','castle','historic','tourism','arts_centre','place_of_worship']);

const matchesTargetClass = (place, targetClass) => {
  const kind = String(place.kind || '').toLowerCase();
  if (targetClass === 'settlement') return SETTLEMENTS.has(kind);
  if (targetClass === 'service') return SERVICES.has(kind);
  if (targetClass === 'market') return MARKETS.has(kind);
  if (targetClass === 'transport') return TRANSPORT.has(kind);
  if (targetClass === 'landmark') return LANDMARKS.has(kind);
  return true;
};

const flattenCampaign = () => CAMPAIGN.flatMap((chapter, chapterIndex) =>
  chapter.missions.map((mission, missionIndex) => ({
    ...mission,
    chapterId: chapter.id,
    chapter: chapter.title,
    chapterDescription: chapter.description,
    chapterIndex,
    missionIndex,
    x: 0,
    z: 0,
    targetId: null,
    targetName: '',
    positioned: false
  }))
);

export class MissionEngine {
  constructor(scene, regional = null) {
    this.scene = scene;
    this.regional = regional;
    this.steps = flattenCampaign();
    this.index = 0;
    this.completed = false;
    this.lastSync = 0;
    this.regionalTargets = false;
    this.positioned = false;
    this.decisions = {};
    this.branchStats = {trust: 0, evidence: 0, heat: 0};
    this.ending = null;

    this.marker = new THREE.Group();
    const ring = new THREE.Mesh(
      new THREE.TorusGeometry(2, .16, 8, 24),
      new THREE.MeshBasicMaterial({color: 0xe6c78e})
    );
    ring.rotation.x = Math.PI / 2;
    this.marker.add(ring);
    const beam = new THREE.Mesh(
      new THREE.CylinderGeometry(.08, .65, 5, 12, 1, true),
      new THREE.MeshBasicMaterial({color: 0xe6c78e, transparent: true, opacity: .28, side: THREE.DoubleSide})
    );
    beam.position.y = 2.5;
    this.marker.add(beam);
    this.marker.visible = false;
    scene.add(this.marker);
  }

  get current() {
    return this.completed ? null : this.steps[this.index] || null;
  }

  get chapterProgress() {
    const step = this.current;
    return step ? {chapter: step.chapter, chapterNumber: step.chapterIndex + 1,
      chapterCount: CAMPAIGN.length, missionNumber: step.missionIndex + 1,
      missionsInChapter: CAMPAIGN[step.chapterIndex].missions.length} : null;
  }

  syncRegional(time = 0) {
    if (!this.regional?.enabled || this.regionalTargets || time - this.lastSync < 1) return;
    this.lastSync = time;
    const source = this.regional.placeIndex || [];
    const places = source
      .filter(p => p.name && Array.isArray(p.coordinates) && p.coordinates.length >= 2
        && Number.isFinite(p.coordinates[0]) && Number.isFinite(p.coordinates[1]))
      .map((p, index) => ({...p, _key: String(p.id ?? index), position: toWorld(p.coordinates)}));
    if (places.length < 4) return;

    const unused = new Set(places.map(p => p._key));
    let cursor = this.regional.player?.position?.clone?.() || new THREE.Vector3();
    for (const step of this.steps) {
      let candidates = places.filter(p => unused.has(p._key) && matchesTargetClass(p, step.targetClass));
      if (step.nameHints?.length) {
        const hinted = candidates.filter(p => {
          const name = p.name.toLocaleLowerCase();
          return step.nameHints.some(hint => name.includes(hint));
        });
        if (hinted.length) candidates = hinted;
      }
      if (!candidates.length) candidates = places.filter(p => unused.has(p._key));
      if (!candidates.length) candidates = places;
      candidates.sort((a, b) => {
        const da = a.position.distanceToSquared(cursor);
        const db = b.position.distanceToSquared(cursor);
        return step.preferFar ? db - da : da - db;
      });
      const target = candidates[0];
      if (!target) continue;
      step.x = target.position.x;
      step.z = target.position.z;
      step.targetId = target._key;
      step.targetName = target.name;
      step.positioned = true;
      unused.delete(target._key);
      cursor = target.position;
    }
    this.positioned = this.steps.every(step => step.positioned);
    this.regionalTargets = this.positioned;
    this.updateMarker();
  }

  updateMarker() {
    const step = this.current;
    if (!this.positioned || !step?.positioned) {
      this.marker.visible = false;
      return;
    }
    this.marker.visible = true;
    const elevation = this.regional?.getElevationAt?.(step.x, step.z) || 0;
    this.marker.position.set(step.x, elevation + .1, step.z);
  }

  advance(step, response = step.dialog) {
    const isLast = this.index >= this.steps.length - 1;
    if (isLast) {
      this.completed = true;
      this.ending ||= 'campaign_complete';
    } else {
      this.index++;
    }
    this.updateMarker();
    return {
      ok: true,
      dialog: response,
      complete: this.completed,
      next: this.current,
      mission: step,
      chapterProgress: this.chapterProgress,
      ending: this.ending,
      reward: step.reward || 15000
    };
  }

  interact(player) {
    if (this.completed) return {ok: false, message: 'Barlıq 10 baplı oqiǵa tamamlandı'};
    if (!this.positioned) return {ok: false, message: 'Haqıyqıy geografiyalıq tapsırma noqatları júklenbekte'};
    const step = this.current;
    if (Math.hypot(player.position.x - step.x, player.position.z - step.z) > 18) {
      return {ok: false, message: 'Tapsırma belgisine jaqınlań'};
    }
    if (step.choices?.length && !this.decisions[step.id]) {
      return {ok: true, dialog: step.dialog, choices: step.choices, awaitingChoice: true,
        mission: step, chapterProgress: this.chapterProgress};
    }
    return this.advance(step);
  }

  choose(choiceId) {
    if (this.completed || !this.positioned) return {ok: false, message: 'Tapsırma házir aktiv emes'};
    const step = this.current;
    const choice = step.choices?.find(item => item.id === choiceId);
    if (!choice || this.decisions[step.id]) return {ok: false, message: 'Bul sheshim qollanılmaydı'};
    this.decisions[step.id] = choice.id;
    for (const key of ['trust', 'evidence', 'heat']) {
      this.branchStats[key] += Number(choice.effects?.[key] || 0);
    }
    if (choice.ending) this.ending = choice.ending;
    return this.advance(step, choice.response || step.dialog);
  }

  serialize() {
    return {
      version: 2,
      index: this.index,
      completed: this.completed,
      decisions: {...this.decisions},
      branchStats: {...this.branchStats},
      ending: this.ending
    };
  }

  restore(data) {
    if (!data || typeof data !== 'object') return;
    const max = this.steps.length - 1;
    if (Number.isInteger(data.index)) this.index = Math.max(0, Math.min(max, data.index));
    this.completed = !!data.completed;
    if (data.decisions && typeof data.decisions === 'object') this.decisions = {...data.decisions};
    if (data.branchStats && typeof data.branchStats === 'object') {
      for (const key of ['trust', 'evidence', 'heat']) {
        const value = Number(data.branchStats[key]);
        if (Number.isFinite(value)) this.branchStats[key] = Math.max(-1000, Math.min(1000, value));
      }
    }
    if (typeof data.ending === 'string') this.ending = data.ending;
    this.updateMarker();
  }

  update(dt, time) {
    this.syncRegional(time);
    if (this.marker.visible) {
      this.marker.rotation.y += dt * .45;
      this.marker.children[0].scale.setScalar(1 + Math.sin(time * 2) * .08);
    }
  }
}

export {CAMPAIGN, CAMPAIGN_MISSION_COUNT};
