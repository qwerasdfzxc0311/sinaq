import assert from 'node:assert/strict';
import {MobileController} from '../js/mobile-controller.js';

class FakeElement {
  constructor(rect={left:0,top:0,width:116,height:116}) { this.rect=rect; this.listeners=new Map(); this.style={transform:''}; }
  addEventListener(type,fn) { if(!this.listeners.has(type))this.listeners.set(type,[]);this.listeners.get(type).push(fn); }
  dispatch(type,event={}) { for(const fn of this.listeners.get(type)||[])fn(event); }
  getBoundingClientRect() { return this.rect; }
  setPointerCapture() {}
}
const elements=new Map(['stick-base','stick','run','jump','use'].map(id=>[id,new FakeElement()]));
globalThis.document={hidden:false,getElementById:id=>elements.get(id)||null,addEventListener(type,fn){this.listeners??=new Map();if(!this.listeners.has(type))this.listeners.set(type,[]);this.listeners.get(type).push(fn);},dispatch(type){for(const fn of this.listeners?.get(type)||[])fn();}};
globalThis.window={listeners:new Map(),addEventListener(type,fn){if(!this.listeners.has(type))this.listeners.set(type,[]);this.listeners.get(type).push(fn);},dispatchEvent(event){this.lastEvent=event;return true;}};
const character={move:{run:false,jump:false},setMove(x,y,run){this.move.x=x;this.move.y=y;this.move.run=run;}};
new MobileController(character);
const base=elements.get('stick-base');
base.dispatch('pointerdown',{pointerId:1,clientX:116,clientY:58});
assert.ok(character.move.x>.99,'joystick should produce full forward/right axis at its edge');
assert.equal(character.move.y,0);
base.dispatch('pointermove',{pointerId:2,clientX:0,clientY:0});
assert.ok(character.move.x>.99,'a second pointer must not hijack the active joystick');
elements.get('run').dispatch('pointerdown',{pointerId:3});
assert.equal(character.move.run,true,'run button should hold sprint');
base.dispatch('pointerup',{pointerId:1});
assert.equal(character.move.x,0,'joystick release should stop movement');
assert.equal(character.move.run,true,'releasing joystick must not cancel a separately held run button');
elements.get('run').dispatch('pointerup',{pointerId:3});
assert.equal(character.move.run,false,'run release should stop sprint');
elements.get('jump').dispatch('pointerdown',{pointerId:4});
assert.equal(character.move.jump,true);
elements.get('jump').dispatch('pointercancel',{pointerId:4});
assert.equal(character.move.jump,false,'cancelled jump input must be released');
elements.get('use').dispatch('click');
assert.equal(window.lastEvent.type,'sinnaq-interact','action button should dispatch game interaction');
base.dispatch('pointerdown',{pointerId:5,clientX:90,clientY:58});
window.listeners.get('blur')[0]();
assert.equal(character.move.x,0,'app focus loss must clear movement');
assert.equal(character.move.run,false);
assert.equal(character.move.jump,false);
base.dispatch('pointerdown',{pointerId:6,clientX:90,clientY:58});
document.hidden=true;document.dispatch('visibilitychange');
assert.equal(character.move.x,0,'backgrounding the app must clear held input');
console.log('Mobile controller pointer, sprint, jump, interaction and lifecycle tests passed');
