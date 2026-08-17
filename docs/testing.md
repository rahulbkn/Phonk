# Testing

## Purpose
This document defines the test strategy for the Android phonk video maker. The goal is to verify audio analysis, rendering, export, and UI behavior with a mix of unit, instrumented, and performance tests [web:95][web:96].

## Testing Goals
- Catch regressions early.
- Verify preview and export consistency.
- Keep the app stable across device types.
- Protect saved project compatibility.
- Measure performance on real hardware.

## Test Types
### Unit Tests
Use unit tests for pure logic and deterministic code.
- Beat detection.
- FFT band mapping.
- Preset parsing and validation.
- Project serialization.
- Timeline math.
- Export configuration validation.

### Instrumented Tests
Use instrumented tests for Android-dependent behavior [web:95].
- File import and permissions.
- Compose screen interaction.
- Navigation flows.
- Export job startup.
- Renderer integration where needed.
- Audio playback and seek behavior.

### Performance Tests
Use performance tests to measure hot paths.
- Preview frame timing.
- Recomposition frequency.
- Audio analysis latency.
- Export render throughput.
- Shader performance on target devices [web:81][web:96].

## Test Data
Use a curated fixture library.
- Clean drum loops.
- Phonk tracks with strong bass.
- Quiet tracks.
- Tracks with rapid hi-hats.
- Tracks with tempo changes.
- Short clips for fast test execution.

## Audio Analysis Tests
- Verify BPM estimates against labeled fixtures.
- Verify beat timing within acceptable tolerance.
- Verify silent tracks produce no false positives.
- Verify bass and snare events are separated correctly.
- Verify analysis results are stable across runs.

## Rendering Tests
- Verify each preset renders without shader errors.
- Verify trigger-driven effects fire at the correct timestamps.
- Verify preview frame snapshots match expected references.
- Verify quality downgrade paths still render valid output.
- Verify expensive shaders are identified and tuned [web:81].

## Export Tests
- Verify MP4 output is created successfully [web:31][web:32].
- Verify duration matches the project timeline.
- Verify audio and video tracks are present and synced.
- Verify resolution, FPS, and bitrate settings are applied.
- Verify failure cases return clear messages.
- Verify export output matches preview for sampled frames.

## UI Tests
- Verify home, editor, preset library, export, and settings screens open correctly.
- Verify selection, timeline scrubbing, and preset application.
- Verify Compose state updates do not trigger unnecessary recompositions [web:91][web:93][web:96].
- Verify accessibility labels and touch targets.
- Verify rotation and large-screen behavior.

## Performance Budgets
Define performance targets and track them over time.
- Preview startup time.
- Frame time budget.
- Audio analysis latency.
- Export time for fixed clips.
- Memory ceiling during long renders.
- Recomposition count for heavy screens.

## Regression Rules
- Add a test for every bug fix when possible.
- Preserve old project format compatibility.
- Add snapshot tests for core editor states.
- Add reference export tests for canonical presets.
- Re-run key fixture sets after any audio, render, or export change.

## Automation
- Run unit tests on every pull request.
- Run instrumented tests on emulator or device farms.
- Run a small performance suite on release candidates.
- Block release if export or core rendering tests fail.

## Maintenance Notes
Update this file when the test matrix, fixture set, or acceptance criteria change. Keep tests close to the behavior they verify, and prefer small deterministic tests over large fragile ones [web:95][web:96].
