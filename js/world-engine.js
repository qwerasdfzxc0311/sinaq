/* world-engine.js — 3D terrain with Karakalpakstan regions */

import * as THREE from 'three';
import { Core } from './core.js';

export class WorldEngine {
  constructor(core) {
    this.core = core;
    this.scene = core.scene;
    this.camera = core.camera;
    this.renderer = core.renderer;

    // --- Ground / Plane ---
    const planeGeo = new THREE.PlaneGeometry(500, 500);
    const planeMat = new THREE.MeshStandardMaterial({ color: 0x224455, side: THREE.DoubleSide });
    const plane = new THREE.Mesh(planeGeo, planeMat);
    plane.rotation.x = -Math.PI / 2;
    this.scene.add(plane);

    // --- Coarse grid of city blocks ---
    const blockCount = 10;
    const blockSize = 50; // meters
    for (let i = 0; i < blockCount; i++) {
      for (let j = 0; j < blockCount; j++) {
        const geo = new THREE.BoxGeometry(blockSize, 5, blockSize);
        const mat = new THREE.MeshStandardMaterial({ color: 0x888888 });
        const mesh = new THREE.Mesh(geo, mat);
        mesh.position.set(
          (i - blockCount / 2) * blockSize + blockSize / 2,
          2.5,
          (j - blockCount / 2) * blockSize + blockSize / 2
        );
        mesh.userData.isBlock = true;
        this.scene.add(mesh);
      }
    }

    // --- Karakalpakstan region markers (small spheres at city coords) ---
    const regions = [
      { name: 'Nukus', pos: [-120, 2, -80] },
      { name: 'Mo\'ynoq', pos: [-90, 2, -130] },
      { name: 'Qo\'ng\'irot', pos: [-150, 2, -60] },
      { name: 'Chimboy', pos: [-70, 2, -40] },
      { name: 'Taxiatosh', pos: [-30, 2, -90] },
      { name: 'Xo\'jayli', pos: [-180, 2, -30] },
      { name: 'Kegeyli', pos: [-50, 2, -110] },
      { name: 'Qonliko\'l', pos: [-130, 2, -100] },
      { name: 'Shumanay', pos: [-60, 2, -70] },
      { name: 'Qorao\'zak', pos: [-40, 2, -50] },
      { name: 'Taxtako\'pir', pos: [-10, 2, -60] },
      { name: 'Beruniy', pos: [10, 2, -70] },
      { name: 'To\'rtko\'l', pos: [20, 2, -50] },
      { name: 'Ellikqal\'a', pos: [30, 2, -30] },
      { name: 'Amudaryo', pos: [60, 2, -20] }
    ];

    this.regions = [];
    regions.forEach(r => {
      const geo = new THREE.SphereGeometry(1.5, 16, 16);
      const mat = new THREE.MeshStandardMaterial({ color: 0xff4444 });
      const sphere = new THREE.Mesh(geo, mat);
      sphere.position.set(...r.pos);
      sphere.userData.name = r.name;
      this.scene.add(sphere);
      this.regions.push(sphere);
    });

    // --- Small river (Amudaryo) ---
    const riverGeo = new THREE.BoxGeometry(200, 0.5, 20);
    const riverMat = new THREE.MeshStandardMaterial({ color: 0x1e90ff });
    const river = new THREE.Mesh(riverGeo, riverMat);
    river.position.set(60, 0.25, -20);
    this.scene.add(river);

    // Skybox-like backdrop
    const skyGeo = new THREE.SphereGeometry(200, 32, 32);
    const skyMat = new THREE.MeshBasicMaterial({ color: 0x0a0a20, side: THREE.DoubleSide });
    const sky = new THREE.Mesh(skyGeo, skyMat);
    sky.scale.set(-1, 1, 1); // inside-out
    this.scene.add(sky);
  }

  update(delta) {
    // subtle rotation for visual polish
    this.scene.traverse(obj => {
      if (obj.isMesh && obj.userData.isBlock) {
        obj.rotation.y += delta * 0.02;
      }
    });
  }
}