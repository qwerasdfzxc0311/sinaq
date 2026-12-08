import assert from 'node:assert/strict';
import {readFile, access} from 'node:fs/promises';

const settings = await readFile('settings.gradle', 'utf8');
const appGradle = await readFile('android/app/build.gradle', 'utf8');
const manifest = await readFile('android/app/src/main/AndroidManifest.xml', 'utf8');
const workflow = await readFile('.github/workflows/android-apk.yml', 'utf8');
const startupTest = await readFile('android/app/src/androidTest/java/uz/sinnaq/game/GameLaunchTest.java', 'utf8');

assert.match(settings, /include\(":app"\)/, 'Gradle root must include the app module');
assert.match(settings, /project\(":app"\)\.projectDir\s*=\s*file\("android\/app"\)/,
  'The :app Gradle module must point to android/app');
assert.match(appGradle, /id\s+"com\.android\.application"/, 'Android application plugin is required');
assert.match(appGradle, /applicationId\s+"uz\.sinnaq\.game"/, 'Stable Android application ID is required');
assert.match(appGradle, /minSdk\s+26/, 'Minimum supported Android API must remain 26');
assert.match(appGradle, /targetSdk\s+35/, 'Target SDK must remain explicit');
assert.match(manifest, /android:name="\.MainActivity"/, 'Launcher Activity must be declared');
assert.match(manifest, /android:hardwareAccelerated="true"/, '3D WebView rendering must use hardware acceleration');
assert.match(workflow, /:app:assembleDebug/, 'CI must build an installable debug APK');
assert.match(workflow, /:app:connectedDebugAndroidTest/, 'CI must run Android emulator smoke tests');
assert.match(workflow, /cancel-in-progress:\s*false/, 'APK builds must not be cancelled by the next push');
assert.match(startupTest, /regionalEnabled/, 'Emulator test must verify regional world startup');
assert.match(startupTest, /webgl/, 'Emulator test must verify WebGL');
await access('android/app/src/main/java/uz/sinnaq/game/MainActivity.java');
console.log('Android Gradle layout and APK pipeline checks passed');
