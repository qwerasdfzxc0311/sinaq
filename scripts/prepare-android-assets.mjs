import {cp, mkdir, readFile, rm, writeFile} from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const out = path.join(root, 'android/app/src/main/assets/game');
const three = path.join(root, 'node_modules/three/build/three.module.js');
await rm(out, {recursive: true, force: true});
await mkdir(out, {recursive: true});
for (const name of ['js', 'css', 'data/world']) {
  await cp(path.join(root, name), path.join(out, name), {recursive: true});
}
await cp(path.join(root, 'index.html'), path.join(out, 'index.html'));
await mkdir(path.join(out, 'vendor'), {recursive: true});
await cp(three, path.join(out, 'vendor/three.module.js'));
const htmlPath = path.join(out, 'index.html');
let html = await readFile(htmlPath, 'utf8');
const expected = '"three":"https://unpkg.com/three@0.160.0/build/three.module.js"';
if (!html.includes(expected)) throw new Error('Expected Three.js CDN import map entry was not found');
html = html.replace(expected, '"three":"./vendor/three.module.js"');
await writeFile(htmlPath, html);
const cssPath = path.join(out, 'css/style.css');
let css = await readFile(cssPath, 'utf8');
css = css.replace(/^@import\s+url\(['"]https:\/\/fonts\.googleapis\.com[^;]+;\s*/m, '');
await writeFile(cssPath, css);
console.log('Prepared offline Android game assets at android/app/src/main/assets/game');
