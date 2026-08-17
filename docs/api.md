# API

## Purpose
This document defines the public interfaces between audio, rendering, project, and export modules. The goal is to keep boundaries narrow and stable.

## Core Principles
- Prefer small interfaces.
- Keep models immutable where possible.
- Pass events rather than raw framework objects.
- Avoid leaking Android-specific types into domain APIs unless necessary.
- Version public contracts carefully.

## Shared Models
### Project
Represents the full editable composition.
- Metadata.
- Timeline.
- Layers.
- Presets.
- Export settings.

### Layer
Represents a drawable or animated item.
- Type.
- Source asset.
- Transform.
- Opacity.
- Timing.
- Effect list.

### AudioEvent
Represents an audio-reactive trigger.
- Type.
- Timestamp.
- Strength.
- Optional band data.

### ExportJob
Represents one export request.
- Project reference.
- Output settings.
- Progress.
- State.
- Error if any.

## Module Interfaces
### Audio Analyzer
- Load audio source.
- Start and stop analysis.
- Seek to timestamp.
- Emit beat and spectrum events.

### Renderer
- Attach project state.
- Render preview frames.
- Render export frames.
- Update scene parameters from events.

### Project Store
- Save project.
- Load project.
- List projects.
- Delete project.
- Migrate old versions.

### Export Service
- Start export.
- Cancel export.
- Report progress.
- Return result file path or error.

## Contract Rules
- Keep all timestamps in milliseconds unless a module explicitly uses another unit.
- Keep effect strength normalized when possible.
- Do not mutate shared state outside the owning module.
- Validate inputs at module boundaries.
- Return structured errors rather than only strings.

## Maintenance Notes
Update this file whenever a public module contract changes. Treat it as the stable reference for integration between features and core systems.
