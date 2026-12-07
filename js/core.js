/* core.js — Three.js setup, resize handling, simple main loop */

import * as THREE from 'three';

export class Core {
  constructor() {
    this.canvas = document.getElementById('game-canvas');
    this.scene = new THREE.Scene();
    this.scene.background = new THREE.Color(0x111122);
    this.camera = new THREE.PerspectiveCamera(
      75, this.canvas.clientWidth / this.canvas.clientHeight, 0.1, 1000
    );
    this.camera.position.set(0, 1.8, 5);
    this.renderer = new THREE.WebGLRenderer({ canvas: this.canvas, antialias: true });
    this.renderer.setSize(this.canvas.clientWidth, this.canvas.clientHeight);
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    this.clock = new THREE.Clock();

    // lights
    const ambient = new THREE.AmbientLight(0xffffff, 0.6);
    this.scene.add(ambient);
    const dirLight = new THREE.DirectionalLight(0xffffff, 0.8);
    dirLight.position.set(10, 20, 10);
    this.scene.add(dirLight);

    // events
    window.addEventListener('resize', () => this.onResize());
  }

  onResize() {
    const w = this.canvas.clientWidth;
    const h = this.canvas.clientHeight;
    this.camera.aspect = w / h;
    this.camera.updateProjectionMatrix();
    this.renderer.setSize(w, h);
  }

  start() {
    this.render();
  }

  render() {
    const delta = this.clock.getDelta();
    this.renderer.render(this.scene, this.camera);
    requestAnimationFrame(() => this.render());
  }
}