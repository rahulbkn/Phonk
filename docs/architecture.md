# Architecture

## Overview
This app is an Android-based AI phonk video maker that converts audio into beat-synced visuals, layered effects, and exportable videos. The architecture should prioritize separation of concerns, modular boundaries, and a clean data flow so the app stays testable and scalable [web:30][web:59][web:64].

## Architecture Goals
- Keep audio analysis, visual rendering, project state, and export logic isolated.
- Make the preview pipeline match the export pipeline as closely as possible.
- Support fast iteration on presets, effects, and templates.
- Maintain high performance on mid-range Android devices.
- Keep the codebase easy for humans and coding agents to navigate [web:30][web:36][web:64].

## Recommended Layering
Use a layered architecture with UI, Domain, and Data boundaries, plus dedicated core modules for rendering and export [web:30][web:60][web:61].

- **UI layer**: Compose screens, editor controls, preview UI, navigation, and state holders.
- **Domain layer**: Use cases for beat analysis, project manipulation, effect scheduling, and export orchestration.
- **Data layer**: Repositories, file I/O, audio decoding, project persistence, and preset storage.
- **Core render module**: OpenGL ES scene graph, shaders, animation timing, particles, and post-processing.
- **Core export module**: MediaCodec encoding, MediaMuxer packaging, resolution/FPS/bitrate configuration [web:32][web:63].

## Suggested Modules
A modular setup improves maintainability and keeps feature ownership clear [web:64][web:65].

```text
app/
core-audio/
core-render/
core-project/
core-export/
core-ui/
feature-editor/
feature-export/
feature-library/
feature-settings/
