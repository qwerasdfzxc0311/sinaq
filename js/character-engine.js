/* character-engine.js — NPC and player characters */

import * as THREE from 'three';
import { Core } from './core.js';

export class CharacterEngine {
  constructor(core) {
    this.core = core;
    this.scene = core.scene;
    this.camera = core.camera;
    this.renderer = core.renderer;

    // Player
    const playerGeo = new THREE.BoxGeometry(1, 2, 1);
    const playerMat = new THREE.MeshStandardMaterial({ color: 0x00ff88 });
    const playerMesh = new THREE.Mesh(playerGeo, playerMat);
    playerMesh.position.set(0, 1, 0);
    this.scene.add(playerMesh);
    this.playerMesh = playerMesh;

    // Ground mesh for player
    const groundGeo = new THREE.PlaneGeometry(50, 50);
    const groundMat = new THREE.MeshStandardMaterial({ color: 0x222233 });
    const groundMesh = new THREE.Mesh(groundGeo, groundMat);
    groundMesh.rotation.x = -Math.PI / 2;
    groundMesh.position.y = -0.5;
    this.scene.add(groundMesh);

    // NPC placeholder
    const npcGeo = new THREE.SphereGeometry(1, 8, 8);
    const npcMat = new THREE.MeshStandardMaterial({ color: 0xff4444 });
    const npcMesh = new THREE.Mesh(npcGeo, npcMat);
    npcMesh.position.set(3, 1, 3);
    this.scene.add(npcMesh);

    this.npcMesh = npcMesh;
  }

  update(delta) {
    if (!this.playerMesh) return;
    // simple camera follow behind player
    const targetPos = this.playerMesh.position.clone();
    targetPos.z += 5;
    targetPos.y += 1.5;
    this.camera.position.lerp(targetPos, delta * 5);
    this.camera.lookAt(this.playerMesh.position);
  }
}
