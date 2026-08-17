# Audio

## Purpose
This module handles audio import, decoding, waveform generation, FFT analysis, beat detection, and time-synced audio-reactive events for the phonk video maker. Android provides media playback and visualization APIs, but for a professional editor you should separate decoding from analysis so the app can support both preview and export workflows cleanly [web:69][web:72][web:66].

## Audio Inputs
Support local files first, then extend to recordings and streamed sources.
- Audio files: MP3, WAV, AAC, FLAC, OGG/Vorbis, and M4A where supported [web:71][web:73].
- Optional live input: microphone or system audio capture where platform and permissions allow.
- Imported stems or loops: useful for advanced editing and layered visuals.

## Supported Analysis
The module should expose these derived values:
- Waveform amplitude over time.
- FFT magnitude bands for bass, mids, and highs.
- RMS energy for intensity mapping.
- Beat/onset events for triggers.
- Tempo/BPM estimate for timeline sync.
- Section markers such as intro, drop, build, and breakdown when available.

Android’s Visualizer API can provide waveform and FFT data for currently playing audio, but it is limited and low quality, so it is best used for simple visualization or as a fallback rather than the core engine [web:66]. For a professional app, implement your own analysis pipeline on decoded audio samples so you can control accuracy and timing [web:21][web:67][web:68].

## Analysis Pipeline
Use a predictable pipeline so audio analysis can feed both the preview renderer and the export renderer.

1. Decode the source audio into PCM frames.
2. Buffer samples into fixed-size windows.
3. Apply a window function and compute FFT.
4. Calculate RMS and spectral band energy.
5. Detect onsets and beat candidates.
6. Smooth results over time to avoid jitter.
7. Emit normalized events to the visual engine.

## Beat Detection Rules
Beat detection should be stable rather than overly sensitive.
- Use short windows for transient detection and longer windows for BPM estimation.
- Separate bass-driven hits from snare or hi-hat transients.
- Normalize thresholds per track so quiet and loud songs both work.
- Add smoothing to reduce flicker in flashes and camera shake.
- Allow manual override of BPM and beat grid in the editor.

A hybrid strategy works well: simple on-device DSP for fast real-time response, and optional deeper analysis for project generation or auto-sync [web:67][web:68][web:21].

## Audio Events
Expose audio events as a stream of timestamped values.
- `onBeat(strongness, timeMs)`
- `onBassHit(energy, timeMs)`
- `onSnareHit(energy, timeMs)`
- `onHiHatHit(energy, timeMs)`
- `onIntensityChanged(level, timeMs)`
- `onSectionChanged(sectionType, timeMs)`

These events should be deterministic enough that the same track produces nearly the same animation behavior during preview and export.

## Data Model
Recommended core data types:
- `AudioTrack`: source metadata, duration, sample rate, channels, path.
- `AudioBuffer`: decoded PCM window.
- `SpectrumFrame`: FFT bins and band energies.
- `BeatEvent`: timestamped beat trigger.
- `TempoProfile`: BPM, confidence, beat intervals.
- `AnalysisState`: progress, current window, errors.

## API Design
Keep audio analysis behind a narrow interface so the rest of the app does not depend on implementation details.
