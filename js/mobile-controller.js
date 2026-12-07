/* mobile-controller.js — Sensor joystick + touch controls */

import * as THREE from 'three';
import { Core } from './core.js';

export class MobileController {
  constructor(core) {
    this.core = core;
    this.scene = core.scene;
    this.camera = core.camera;
    this.renderer = core.renderer;

    // Joystick (virtual)
    const joystickGeo = new THREE.CylinderGeometry(12, 12, 0.5, 8);
    const joystickMat = new THREE.MeshStandardMaterial({ color: 0x4444aa });
    const joystickMesh = new THREE.Mesh(joystickGeo, joystickMat);
    joystickMesh.position.set(0, 1, -2);
    this.scene.add(joystickMesh);

    // Buttons
    const btnGroup = document.getElementById('btn-row');
    const buttons = [
      { id: 'btn-run', label: 'Yugurish' },
      { id: 'btn-crouch', label: 'Sakrash' },
      { id: 'btn-interact', label: 'O\'tkazish' },
      { id: 'btn-fire', label: 'Atish' }
    ];
    buttons.forEach(b => {
      const btn = document.createElement('button');
      btn.className = 'btn';
      btn.textContent = b.label;
      btn.onclick = () => this.handleClick(b.id);
      btnGroup.appendChild(btn);
    });

    // Touch zones for acceleration / brake / jump / shoot
    const touchZones = [
      { x: 0.3, y: 0.7 },   // accelerate
      { x: 0.7, y: 0.7 },   // brake
      { x: 0.9, y: 0.3 },   // jump
      { x: 0.6, y: 0.3 },   // fire
    ];

    // Simple raycast to detect joystick presses
    let lastPress = { x: 0, y: 0 };
    window.addEventListener('pointerdown', e => this.onPointerDown(e));
    window.addEventListener('pointerup', e => this.onPointerUp(e));

    // Store state
    this.state = { accel: false, brake: false, jump: false, fire: false };

    return { joystickMesh, buttons, state, onPointerDown: onPointerDown.bind(this), onPointerUp: onPointerUp.bind(this) };
  }

  onResize() {
    // reposition joystick based on canvas size
    const w = this.core.canvas.clientWidth || 800;
    const h = this.core.canvas.clientHeight || 600;
    this.joystickMesh.position.set(w/2, 1, -h/2);
  }

  handleClick(id) {
    switch (id) {
      case 'btn-run': this.activate('run'); break;
      case 'btn-crouch': this.activate('crouch'); break;
      case 'btn-interact': this.activate('interact'); break;
      case 'btn-fire': this.activate('fire'); break;
    }
  }

  activate(action) {
    if (!this.state[action]) {
      this.state[action] = true;
    }
  }

  update(delta) {
    // Raycast on joystick mesh
    const mouse = new THREE.Vector2();
    function getTouchPos(event) {
      const rect = this.joystickMesh.getBounds().flatMap((b) => [b.x, b.y]);
      const t = event.touches ? event.touches[0].clientX / rect.width : 0;
      const b = event.touches ? event.touches[0].clientY / rect.height : 0;
      return { x: t, y: b };
    }

    function checkPress(x, y) {
      const dx = Math.abs(x - this.joystickMesh.position.x);
      const dy = Math.abs(y - this.joystickMesh.position.z);
      if (dx < 10 && dy < 10) {
        this.state.accel = action === 'accel' ? true : this.state.accel; // placeholder logic
        // In real impl: toggle or set based on current action
      }
    }

    // Simplified: just store latest button states and ignore joystick for now
    // Full implementation would use Three.js Raycaster against joystick mesh
  }

  render() {
    this.renderer.render(this.scene, this.camera);
  }
}