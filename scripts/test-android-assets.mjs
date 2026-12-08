import assert from 'node:assert/strict';
import {access, readFile, stat} from 'node:fs/promises';
import path from 'node:path';

const base = 'android/app/src/main/assets/game';
const worldRoot = path.resolve(base, 'data/world');
const html = await readFile(path.join(base, 'index.html'), 'utf8');
const css = await readFile(path.join(base, 'css/style.css'), 'utf8');
const js = await readFile(path.join(base, 'js/game.js'), 'utf8');
const manifest = JSON.parse(await readFile(path.join(worldRoot, 'manifest.json'), 'utf8'));
const threePath = path.join(base, 'vendor/three.module.js');

await access(threePath);
assert.match(html, /"three":"\.\/vendor\/three\.module\.js"/, 'Three.js must load from packaged local assets');
assert.doesNotMatch(html, /unpkg\.com|cdn\.jsdelivr\.net/, 'HTML must not depend on a CDN');
assert.doesNotMatch(css, /fonts\.googleapis\.com/, 'CSS must not require Google Fonts');
assert.match(js, /from 'three'/, 'Game entry must use the import-map package name');
assert.match(js, /RegionalWorldStream/, 'Regional world module must remain included');
assert.match(js, /appassets\\.androidplatform\\.net/, 'Installed APK must be detected by its local asset origin');
assert.match(js, /Offline regional world data unavailable/, 'Installed APK must fail visibly instead of falling back to a fabricated demo city');
assert.ok(Array.isArray(manifest.chunks) && manifest.chunks.length > 0, 'World manifest must contain chunks');

const seen = new Set();
let worldBytes = (await stat(path.join(worldRoot, 'manifest.json'))).size;
const chunkFiles = manifest.chunks.map(chunk => {
  assert.ok(chunk && typeof chunk.id === 'string' && typeof chunk.file === 'string',
    'Each chunk must have a stable id and file path');
  assert.ok(!seen.has(chunk.id), 'Duplicate chunk id: ' + chunk.id);
  seen.add(chunk.id);
  const absolute = path.resolve(worldRoot, chunk.file);
  assert.ok(absolute.startsWith(worldRoot + path.sep), 'Chunk path must stay inside data/world: ' + chunk.file);
  return absolute;
});

// Bound concurrent filesystem operations so large regional datasets do not exhaust
// file descriptors on GitHub runners or developer machines.
for (let offset = 0; offset < chunkFiles.length; offset += 128) {
  const batch = chunkFiles.slice(offset, offset + 128);
  const sizes = await Promise.all(batch.map(async file => {
    const info = await stat(file);
    assert.ok(info.isFile() && info.size > 0, 'Missing or empty regional chunk: ' + file);
    return info.size;
  }));
  worldBytes += sizes.reduce((sum, size) => sum + size, 0);
}

const threeBytes = (await stat(threePath)).size;
const jsBytes = (await stat(path.join(base, 'js/game.js'))).size;
const estimatedPackagedWorldMiB = worldBytes / (1024 * 1024);
const estimatedCoreAssetsMiB = (worldBytes + threeBytes + jsBytes) / (1024 * 1024);

console.log('Android offline asset package tests passed');
console.log('Verified regional chunks: ' + chunkFiles.length);
console.log('World data size (MiB): ' + estimatedPackagedWorldMiB.toFixed(2));
console.log('World + Three.js + entry script size (MiB): ' + estimatedCoreAssetsMiB.toFixed(2));
