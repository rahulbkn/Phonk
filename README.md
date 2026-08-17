# Phonk - AI Phonk Video Maker

An Android app that turns audio into phonk-style videos with beat-synced animations, effects, overlays, and exportable MP4 output.

## Tech Stack

- **UI**: Jetpack Compose
- **Language**: Kotlin
- **Audio Analysis**: Kotlin + FFT, BPM, beat detection
- **Rendering**: OpenGL ES
- **Export**: MediaCodec + MediaMuxer
- **Storage**: Room / DataStore
- **DI**: Hilt
- **Async**: Coroutines + Flow

## Architecture

Modular architecture with:
- `app` - Main application and navigation
- `core-audio` - Audio decoding, FFT, beat detection
- `core-render` - OpenGL ES rendering and shaders
- `core-project` - Project model and persistence
- `core-export` - MP4 encoding and muxing
- `core-ui` - Shared Compose components and theme
- `feature-editor` - Main editing workspace
- `feature-export` - Export settings and progress
- `feature-library` - Preset library and templates
- `feature-settings` - App preferences

## Building

```bash
./gradlew assembleDebug
./gradlew test
./gradlew lint
./gradlew connectedAndroidTest
./gradlew assembleRelease
```

## Documentation

See `docs/` for architecture, rendering, export, presets, UI, testing, and release documentation.
