# SINNAQ native development session log — 2026-12-09

Repository: qwerasdfzxc0311/sinaq
Branch: android-native-game

## Resumed state

The current native branch resume point was `bc246c75458273a4ebf3964b8680483d226fa305` (police arrest hardening and emulator failure diagnostics). The prior CI record in `NEXT_TASK.md` said run #386 was running and #387 was queued. GitHub reports run #387 (`48355749704`) as cancelled. No passing emulator result was established for the police integration.

## Change in this session

Hardened `PolicePursuitMotion` against invalid and extreme geometry inputs:

- `approach()` now returns a finite safe pose when player/officer coordinates or heading are non-finite, and rejects overflowed distances.
- `hasLineOfSight()` rejects non-finite coordinates and queries farther than 250 world metres. This keeps a local per-frame visibility check from performing an unbounded sampling loop for corrupt or remote inputs.
- `dispatchPoint()` rejects non-finite player coordinates and skips invalid OSM road points.
- Added regression tests for NaN pose input, non-finite and >250 m line-of-sight queries, Float overflow, and invalid dispatch coordinates.

Commits:
- `64e4dc106afcc9e65ed875c49af08dfee3371457` — pursuit geometry hardening.
- `f69fde2c7a31e6eb8bf24077d7329ce0d84c4cae` — regression tests.

## Verification status

- GitHub commit objects and diffs were fetched successfully.
- Combined status for the test commit currently returns no status checks.
- `fetch_commit_workflow_runs` for the test commit returned no push workflow runs at the time of this log.
- Therefore the new Kotlin tests, APK assembly, emulator smoke test and artifact upload are **NOT VERIFIED**.
- No physical Samsung Galaxy S22 Ultra QA has been performed in this session.

## Next exact actions

1. Confirm why the latest push did not return an Android Actions run; inspect repository Actions state and workflow trigger permissions without changing the game code.
2. Run the native workflow on the latest `android-native-game` HEAD. Require regional asset checks, all 17 district checks, offline world bundle validation, JVM tests, APK assembly, emulator launch/input/save smoke tests and artifact upload.
3. If emulator instrumentation fails, inspect the new `SINNAQ-emulator-diagnostics` artifact (logcat, meminfo, activity process dump); fix the root cause without weakening coverage assertions.
4. Continue the police system only after CI diagnosis: patrol routes, junction-aware pursuit, search behavior, safe arrest/resume and police vehicle pathing.
5. Keep PR #2 unmerged and do not claim a verified release until physical-device installation, offline boot, touch controls, save persistence, FPS, memory and thermal tests pass.

Do not describe this build as a completed GTA-scale game. The target remains a native offline Android open-world game; current work is an evolving alpha foundation.


## 2026-12-10 — police wanted-state sanitization

- Hardened `PoliceSystem` so corrupted NaN/infinite/out-of-range heat and escape timers are normalized before wanted-level, pursuit and escape-decay transitions.
- Wanted level is derived from normalized heat; stale pursuit flags cannot keep a pursuit active below the dispatch threshold. Negative/invalid officer distance cannot trigger an arrest.
- Added regression coverage for NaN heat, infinite escape timer, out-of-range heat, negative escape time and negative officer distance.
- Commits: `f25975b1f6b1aa615a80cb9331141814f3ede96c`, `b7dcccc9c43027127455b7cf946abc653a3e69de`, `c412a25ae3091194a15c5f23e86803bb528bf408`.
- CI run #394 (`48490649003`) is cancelled. Run #395 (`48490664451`) was reported pending with no jobs returned at the last query. The final correction commit has no associated run in the queried push-event response yet. No test/build/emulator pass is claimed.
- Workflow file was touched to request a fresh native validation; latest commit is `997d3130e322eadbcda9404131850748ab216a1a`. Stop further pushes until Actions status can be observed.
- Next: wait for an uninterrupted run covering the latest source/test commit; inspect unit tests, APK candidate, emulator instrumentation and final APK artifact separately. Then resume patrol route/junction navigation and police vehicle pursuit.


## 2026-12-10 — interior doorway and geometry safety

- Restricted interior exit activation to the actual doorway corridor (centered on the front door); points beside the doorway, far outside the room, or non-finite coordinates no longer trigger exit.
- Interior movement now rejects invalid room dimensions and ignores malformed furniture collision dimensions rather than allowing NaN geometry to contaminate movement checks.
- Added regression tests for lateral/outside/NaN exit positions and invalid room dimensions.
- Commits: `4530bfb3aa38cb22c4f146c1ef07854ba1b08687` (engine), `618929b984e868ce3a2e68508b01d256c3340816` (tests).
- Validation query for the latest commit returned no push workflow runs and no combined status checks. Therefore these tests, APK assembly, emulator behavior and artifact upload remain **NOT VERIFIED**.
- Do not merge PR #2 or request physical-device QA based on this change alone. Next: investigate why the native workflow is not starting for the current branch head, then continue NPC navigation and world streaming only after the CI path is reliable.


## 2026-12-10 — pedestrian simulation performance pass

- Introduced distance-tiered NPC simulation cadence and integrated it into the native renderer.
- Near pedestrians update at 10 Hz; mid-distance at about 3.6 Hz; far at about 1.5 Hz; distant at below 1 Hz. Rendering is unchanged and remains controlled by graphics profile draw distance.
- Per-NPC elapsed time is accumulated until the cadence threshold; catch-up is capped to avoid large movement jumps after frame stalls.
- Invalid distance/time inputs are sanitized. Five regression tests were added and corrected to use explicit JUnit assertions.
- Latest code/test commit: `7d7f9440a5a324e5b3e1b3bc27a5da8497e045d0`. Handoff update commit: `8195f8985993b912050d1c2cf6454dd7097806dd`.
- CI status remains blocked: run #399 and latest queried run #? (commit `7d7f944...`) are pending with no jobs/artifacts. Tests and APK are NOT VERIFIED.
- Next work: restore runner execution, then implement sidewalk waypoint navigation using valid nearby OSM road geometry and safe fallback behavior.


## 2026-12-10 — OSM sidewalk waypoint navigation

- Added local pedestrian sidewalk guide generation from nearby valid OSM road geometry. The route is an approximate offset from road centerline (default 2.4 m), not a verified mapped sidewalk.
- NPCs use the nearest short local guide when it is within 32 m; route motion reverses at endpoints. Building/traffic blockage drops the guide and retains the prior collision-safe local wandering behavior.
- Schedule return-home clears old waypoint state so the next outdoor period does not resume a stale route.
- Added six tests for projection, side selection, snap radius, invalid/degenerate inputs and long segment rejection.
- Latest test commit: `2ba4250dfbbd4335650296f7c0fa0e796a06c7ee`; handoff update: `b756dcebc9734934669d9a918ee68944b0327a5e`.
- CI: latest test run `48492699438` is pending with no jobs/artifacts. No tests, APK or emulator validation is claimed.
