export class MobileController {
  constructor(character) {
    this.character = character;
    this.base = document.getElementById('stick-base');
    this.stick = document.getElementById('stick');
    this.run = document.getElementById('run');
    this.jump = document.getElementById('jump');
    this.active = false;
    this.running = false;
    this.pointerId = null;
    this.axis = {x: 0, y: 0};
    this.bind();
  }

  applyMovement() {
    this.character.setMove(this.axis.x, this.axis.y, this.running);
  }

  reset() {
    this.active = false;
    this.pointerId = null;
    this.running = false;
    this.axis.x = 0;
    this.axis.y = 0;
    if (this.stick) this.stick.style.transform = 'translate(0,0)';
    this.character.move.run = false;
    this.character.move.jump = false;
    this.applyMovement();
  }

  bind() {
    if (!this.base) return;

    const move = event => {
      if (!this.active) return;
      if (event.pointerId != null && this.pointerId != null && event.pointerId !== this.pointerId) return;
      const rect = this.base.getBoundingClientRect();
      const point = event.touches ? event.touches[0] : event;
      if (!point) return;
      const max = Math.max(1, Math.min(rect.width, rect.height) * .34);
      let x = point.clientX - (rect.left + rect.width / 2);
      let y = point.clientY - (rect.top + rect.height / 2);
      const length = Math.hypot(x, y);
      if (length > max) {
        x = x / length * max;
        y = y / length * max;
      }
      const normalizedX = x / max;
      const normalizedY = -y / max;
      this.axis.x = Math.abs(normalizedX) < 1e-9 ? 0 : normalizedX;
      this.axis.y = Math.abs(normalizedY) < 1e-9 ? 0 : normalizedY;
      if (this.stick) this.stick.style.transform = 'translate(' + x + 'px,' + y + 'px)';
      this.applyMovement();
    };

    const end = event => {
      if (event?.pointerId != null && this.pointerId != null && event.pointerId !== this.pointerId) return;
      this.active = false;
      this.pointerId = null;
      this.axis.x = 0;
      this.axis.y = 0;
      if (this.stick) this.stick.style.transform = 'translate(0,0)';
      this.applyMovement();
    };

    this.base.addEventListener('pointerdown', event => {
      if (this.active) return;
      this.active = true;
      this.pointerId = event.pointerId ?? null;
      try { this.base.setPointerCapture?.(event.pointerId); } catch {}
      move(event);
    });
    this.base.addEventListener('pointermove', move);
    this.base.addEventListener('pointerup', end);
    this.base.addEventListener('pointercancel', end);
    this.base.addEventListener('lostpointercapture', end);

    const hold = (button, start, stop) => {
      if (!button) return;
      button.addEventListener('pointerdown', event => {
        try { button.setPointerCapture?.(event.pointerId); } catch {}
        start();
      });
      for (const type of ['pointerup', 'pointercancel', 'lostpointercapture', 'pointerleave']) {
        button.addEventListener(type, stop);
      }
    };

    hold(this.run, () => {
      this.running = true;
      this.applyMovement();
    }, () => {
      this.running = false;
      this.applyMovement();
    });

    hold(this.jump, () => {
      this.character.move.jump = true;
    }, () => {
      this.character.move.jump = false;
    });

    document.getElementById('use')?.addEventListener('click', () => {
      window.dispatchEvent(new Event('sinnaq-interact'));
    });

    window.addEventListener('blur', () => this.reset());
    document.addEventListener('visibilitychange', () => {
      if (document.hidden) this.reset();
    });
  }
}
