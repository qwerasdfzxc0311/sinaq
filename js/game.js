/* game.js — Main game orchestration, initializes all modules and runs the loop */

import { Core } from './core.js';
import { WorldEngine } from './world-engine.js';
import { CharacterEngine } from './character-engine.js';
import { MobileController } from './mobile-controller.js';

const MIN_FPS = 30;
const TARGET_FPS = 60;

export class Game {
  constructor() {
    this.core = new Core();
    this.world = new WorldEngine(this.core);
    this.character = new CharacterEngine(this.core);
    this.mobile = new MobileController(this.core);

    // HUD references
    this.fps = 0;
    this.lastFpsTime = performance.now();
    this.frameCount = 0;

    // Start the loop
    this.core.start();
    this.loop();
  }

  loop() {
    const delta = this.core.clock.getDelta();

    // Update modules
    this.world.update(delta);
    this.character.update(delta);
    this.mobile.update(delta);

    // FPS counter
    this.frameCount++;
    const now = performance.now();
    if (now - this.lastFpsTime >= 1000) {
      this.fps = Math.round((this.frameCount * 1000) / (now - this.lastFpsTime));
      const fpsEl = document.getElementById('fps');
      if (fpsEl) fpsEl.textContent = `FPS: ${this.fps}`;
      this.frameCount = 0;
      this.lastFpsTime = now;
    }

    // Check for minimum FPS
    if (this.fps < MIN_FPS) {
      console.warn(`Low FPS detected: ${this.fps}. Consider lowering graphics settings.`);
    }

    requestAnimationFrame(() => this.loop());
  }
}

// Initialize when DOM is ready
if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', () => new Game());
} else {
  new Game();
}