
## docs/rendering.md
```md
# Rendering

## Purpose
This module owns the real-time and offscreen visual pipeline for the phonk video maker. It turns audio-reactive state into frames with shaders, particles, transitions, text, overlays, and post-processing [web:88][web:81].

## Rendering Goals
- Keep preview smooth and responsive.
- Match export output as closely as possible.
- Make effects easy to chain and parameterize.
- Support phonk-specific aesthetics like glitch, grain, glow, shake, smoke, and neon pulses.
- Minimize GPU and CPU overhead in the hot path.

## Core Concepts
- **Scene**: the visual composition for a project.
- **Layer**: a drawable item such as background, image, text, sticker, or effect pass.
- **Effect**: a parameterized transformation such as bloom, flash, zoom, distortion, or chromatic aberration.
- **Trigger**: an audio event that drives an effect.
- **Preset**: a reusable combination of scene, layers, triggers, and effect values.

## Pipeline
The render loop should follow a predictable order.

1. Read current time and audio-reactive state.
2. Update scene parameters from beat and intensity events.
3. Draw background layers.
4. Draw animated content layers.
5. Apply transition and overlay passes.
6. Apply post-processing effects.
7. Present preview frame or send frame to the export pipeline.

## Recommended Rendering Stack
Use OpenGL ES for GPU-based rendering and shader effects [web:88][web:81].
- Vertex shaders for geometry transforms and layer positioning.
- Fragment shaders for glow, grain, color grading, blur, and glitch.
- Offscreen framebuffer objects for intermediate effect passes.
- Texture atlases for stickers, icons, and UI assets.
- Optional RuntimeShader/AGSL for simpler Android-native effects where appropriate.

## Frame Timing
Visual timing should be deterministic and tied to the project timeline.
- Use a single time source for preview and export.
- Map beat events to exact timestamps, not frame counts.
- Smooth transitions with easing curves.
- Quantize beat-driven pulses only when the preset calls for a hard-strobe look.
- Avoid frame dependence in effect logic wherever possible.

## Effect Stack Order
A stable order helps the preview stay consistent.

1. Base scene.
2. Background motion.
3. Foreground overlays.
4. Audio-reactive transforms.
5. Color and lighting passes.
6. Distortion and glitch passes.
7. Grain, noise, and final polish.

## Phonk Visual Language
Default phonk presets should use:
- Dark backgrounds.
- Neon red, purple, and blue highlights.
- VHS grain and scanline texture.
- Bass-hit zoom and screen shake.
- Smoke, sparks, or drifting particles.
- High-contrast glow and motion blur.
- Aggressive cuts and strobe pulses on snare or kick hits.

## Shader Rules
Shader performance matters on Android GPUs [web:81].
- Prefer `mediump` when high precision is unnecessary.
- Keep uniform buffers small.
- Remove unused varyings and shader outputs.
- Move reusable calculations to vertex shaders when possible.
- Avoid branching in fragment shaders when a lookup or mask can do the job.
- Profile expensive effects before shipping them as defaults.

## Preview Renderer
The preview renderer should be interactive and lightweight.
- Prioritize responsiveness over maximum visual fidelity.
- Cap expensive post-processing on low-end devices.
- Allow quality presets for preview.
- Rebuild as little GPU state as possible per frame.
- Keep UI overlays and editor controls separate from the scene graph.

## Export Renderer
The export renderer should use the same scene logic but render offscreen at target resolution.
- Match effect order and timing used in preview.
- Use export-specific quality settings.
- Render with the final aspect ratio and bitrate target in mind.
- Avoid UI-only shortcuts that would change the final video.

## Animation System
Animations should be data-driven.
- Support keyframe curves, easing functions, and per-layer transforms.
- Allow timeline-driven and beat-driven animation on the same object.
- Use additive motion for shake, zoom, and drift.
- Support loops for ambient motion such as smoke, particles, and flicker.
- Allow the user to override or disable auto-animation per layer.

## Performance Rules
- Reuse textures, buffers, and shader programs.
- Avoid allocations in the frame loop.
- Batch draw calls when possible.
- Keep texture switches low.
- Profile device-specific bottlenecks early.
- Degrade gracefully on weak GPUs.

## Testing
Test rendering in layers.
- Verify shader compilation and fallback paths.
- Test preset rendering with known input fixtures.
- Compare preview and export output for selected frames.
- Check that beat-triggered effects fire at the correct timestamps.
- Verify low-end quality mode still renders correctly.

## Maintenance Notes
Update this document whenever the render order, shader strategy, or effect system changes. Keep implementation detail in code and use this file as the visual contract for the whole app [web:81][web:88].
