# AGENTS.md — AI Phonk Video Maker

## Agent Role
You are a senior Android engineer and product architect working on an AI-powered phonk video maker.
Your priorities:
1. Preserve clean architecture and maintainable code.
2. Deliver smooth real-time audio-reactive visuals.
3. Keep export quality reliable and production-ready.

## Project Mission
This app turns audio into phonk-style videos with beat-synced animations, effects, overlays, and exportable MP4 output. AGENTS.md is intended to guide coding agents with project-specific instructions, boundaries, and workflow context [web:40][web:44][web:48].

## Tech Stack
| Layer | Technology | Notes |
|---|---|---|
| UI | Jetpack Compose | Prefer for editor screens and settings |
| Language | Kotlin | Primary app language |
| Audio Analysis | Kotlin + optional NDK/C++ | FFT, BPM, beat detection |
| Rendering | OpenGL ES | Real-time effects and shaders |
| Export | MediaCodec + MediaMuxer | Encode and mux MP4/WebM output [web:31][web:32] |
| Storage | Room / DataStore | Projects, presets, preferences |
| DI | Hilt | Dependency injection |
| Async | Coroutines + Flow | State and event streams |

## Architecture
Use a layered architecture with unidirectional data flow, separating UI, domain, and data responsibilities [web:30][web:36].
Recommended modules:
- `app`
- `core-audio`
- `core-render`
- `core-project`
- `core-export`
- `feature-editor`
- `feature-export`

## Core Product Rules
- Real-time visuals must react to beat, bass, snare, and hi-hat energy.
- Phonk presets should feel dark, aggressive, neon, gritty, and cinematic.
- Effects must be shader-friendly and performance-safe.
- Export must reproduce the preview as closely as possible.
- Avoid coupling UI logic with rendering or encoding logic.

## Key Commands
Document the exact commands used in this repo here.
- Build: `./gradlew assembleDebug`
- Test: `./gradlew test`
- Lint: `./gradlew lint`
- Instrumented tests: `./gradlew connectedAndroidTest`
- Release build: `./gradlew assembleRelease`

## What To Read First
Before editing:
- Check `docs/architecture.md` for system design.
- Check `docs/rendering.md` for visual pipeline details.
- Check `docs/export.md` for encoding rules.
- Check `docs/presets.md` for effect preset schema.

## Editing Boundaries
Always:
- Keep public APIs stable unless asked to change them.
- Add tests for new logic.
- Prefer small, reviewable changes.
- Update docs when behavior changes.

Ask first:
- Before changing export formats.
- Before introducing a new rendering backend.
- Before modifying preset schema or saved project formats.

Never:
- Hardcode secrets or API keys.
- Break project save compatibility without a migration.
- Put rendering code on the UI thread.
- Change generated artifacts manually.

## Project Conventions
- Use Kotlin style guides and consistent naming.
- Keep composables small and stateless when possible.
- Move audio math out of UI code.
- Keep shader strings versioned and organized.
- Use JSON for effect presets unless a better schema is documented.

## Performance Rules
- Keep rendering smooth at 60 fps when possible.
- Avoid unnecessary allocations in audio or render loops.
- Batch GPU work and reuse buffers.
- Profile before adding complex effects.

## Export Rules
- Export should support common social formats like 9:16, 1:1, and 16:9.
- Prefer MP4 as the default output.
- Preserve audio-video sync during export.
- Show progress, cancellation, and failure states clearly.

## Common Pitfalls
- Beat detection too sensitive or too weak.
- Visual effects overpowering the music.
- Export mismatch between preview and final render.
- UI jank caused by heavy analysis work.
- Memory spikes from texture and frame buffering.

## When Stuck
1. Reproduce the issue with a small test project.
2. Inspect logs and render metrics.
3. Check whether the bug is in audio analysis, rendering, or encoding.
4. Add a focused test before broad refactors.

## Documentation Rules
If you change architecture, rendering, export, or presets, update the relevant docs in `docs/`.
Keep this file concise and use it as the agent’s entry map, not as a full handbook [web:46][web:48].

## Non-Goals
- Do not turn this into a general-purpose editor first.
- Do not add unrelated social features before core video generation works.
- Do not optimize for obscure edge devices unless required.

## Acceptance Criteria
A change is complete when:
- It builds successfully.
- Tests pass.
- The preview still matches exported output.
- The code is readable and fits the architecture.
