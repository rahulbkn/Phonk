# Export

## Purpose
This module turns a project into a finished video file. It must preserve timing, visual fidelity, and audio synchronization while staying reliable on a wide range of Android devices [web:31][web:32][web:82].

## Export Goals
- Produce clean MP4 output by default.
- Preserve preview-to-export parity.
- Support common social formats like 9:16, 1:1, and 16:9.
- Provide progress, cancel, retry, and failure states.
- Keep encoding stable on supported devices.

## Supported Outputs
Default export targets:
- MP4 for maximum compatibility.
- Optional WebM if supported by the platform and product plan.
- Configurable resolution, frame rate, bitrate, and aspect ratio.
- Optional transparent or alpha-style workflows only if the full pipeline supports them end to end.

## Export Pipeline
The export pipeline should be separate from preview but reuse the same scene logic [web:39][web:82][web:89].

1. Load the project and export settings.
2. Recreate the same visual scene used in preview.
3. Render each frame offscreen at target resolution.
4. Feed frames into the video encoder.
5. Feed audio into the audio encoder or mux from the original source.
6. Mux streams into the output file.
7. Finalize the file and report success or failure.

## Encoder Rules
Use MediaCodec for encoding and MediaMuxer for container writing [web:82][web:89][web:32].
- Configure codecs before frame submission.
- Handle codec-specific data correctly.
- Respect start codes and format requirements for video codecs.
- Keep audio and video timestamps monotonic.
- Never block the UI thread during encoding.

## MediaMuxer Rules
MediaMuxer is the container writer for the final file [web:31][web:32].
- Add tracks only after encoder formats are ready.
- Write samples in timestamp order.
- Stop and release cleanly even after failures.
- Ensure output file paths are writable.
- Prefer a single audio track and a single video track for the MVP.

## Export Settings
The export settings model should include:
- Width and height.
- Aspect ratio preset.
- Frame rate.
- Video bitrate.
- Audio bitrate.
- Audio sample rate.
- Color space or quality profile if needed.
- Output format and destination path.

## Timing Rules
Export timing must be deterministic.
- Use project timestamps, not device playback timing.
- Generate frames from the same beat grid used in preview.
- Keep audio sync stable across long renders.
- Avoid frame drops caused by slow effect recomputation.
- If the device cannot keep up, slow export speed is acceptable, but output timing must remain correct.

## Error Handling
The export module should classify failures clearly.
- Invalid input file.
- Unsupported codec or format.
- Storage permission denied.
- Out of disk space.
- Encoder startup failure.
- Muxing failure.
- Render pipeline failure.

Each failure should return a user-friendly message and a technical cause for logs.

## Quality Profiles
Define a few export quality presets.
- **Draft**: smaller size, faster render, lower bitrate.
- **Standard**: balanced quality for most uploads.
- **High**: best general purpose quality.
- **Archive**: maximum quality for local storage.

## File Handling
- Always export to an app-owned or user-approved path.
- Use safe temporary files for partial output.
- Clean up failed render artifacts.
- Avoid overwriting existing projects without confirmation.

## Performance Rules
- Reuse encoder buffers.
- Avoid unnecessary texture copies.
- Keep frame generation and encoding pipelined where possible.
- Release codec and muxer resources promptly.
- Profile the longest export path on real hardware.

## Testing
Test export with known fixtures and known outputs.
- Verify file creation.
- Verify duration and sync.
- Verify audio/video track presence.
- Verify export settings are respected.
- Verify failure states are reported correctly.
- Compare selected keyframes against preview output.

## Maintenance Notes
Update this file when output formats, codec behavior, or timing rules change. Keep codec specifics here and scene-specific logic in `rendering.md` [web:31][web:32][web:82].
