import assert from 'node:assert/strict';
import {demHeightToLocalZ} from '../js/terrain-height.js';

const rotationX = -Math.PI / 2;
const toWorldY = localZ => -localZ * Math.sin(rotationX);

const metres = demHeightToLocalZ(123, -32768);
assert.equal(metres, 123);
assert.equal(toWorldY(metres), 123, 'positive DEM elevation must raise terrain above world origin');
assert.equal(demHeightToLocalZ(-14, -32768), -14, 'negative elevation must remain below sea level');
assert.equal(demHeightToLocalZ(-32768, -32768), 0, 'no-data samples must not create a false depression');
assert.equal(demHeightToLocalZ(Number.NaN, -32768), 0, 'invalid samples must be neutral');
console.log('Terrain height orientation tests passed');
