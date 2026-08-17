# UI

## Purpose
This document defines the user interface rules for the Android phonk video maker. The UI should stay fast, composable, and easy to maintain while supporting preview, editing, presets, and export workflows [web:90][web:93][web:96].

## UI Goals
- Keep the editor intuitive for beginners.
- Keep advanced controls available without clutter.
- Make the UI responsive during playback and live preview.
- Follow Jetpack Compose best practices for state, recomposition, and modifiers [web:91][web:93][web:94][web:99].
- Ensure UI state never becomes the source of truth for audio or render logic.

## UI Architecture
Use unidirectional data flow.
- State flows down into composables.
- Events flow up through callbacks.
- ViewModels or state holders own UI state.
- Long-running work must happen outside composition [web:93][web:99].

### Rules
- Keep composables fast, idempotent, and side-effect free [web:99].
- Avoid expensive calculations inside composables [web:91][web:96].
- Use `remember` for expensive derived values when appropriate [web:91][web:96].
- Never write to state during composition unless it is part of an event callback [web:91][web:93].
- Prefer immutable state objects and event lambdas [web:93][web:99].
- Every composable should accept a `modifier` parameter and pass it through correctly [web:94].

## Main Screens
The app should have a small set of clear screens.
- **Home**: recent projects, templates, and quick actions.
- **Editor**: preview canvas, layer list, beat timeline, and tool panels.
- **Preset Library**: browse, search, preview, and apply templates.
- **Export**: quality settings, resolution, aspect ratio, and export progress.
- **Settings**: performance, storage, and app preferences.

## Editor Layout
The editor should use a clear hierarchy.
- Top area: project name, undo/redo, save, export.
- Center: video preview or real-time visual canvas.
- Side or bottom panel: layers, presets, and tools.
- Timeline: beat markers, keyframes, and clip controls.
- Inspector: selected layer properties and effect parameters.

## Interaction Rules
- Taps should select items immediately.
- Dragging should move layers or scrub the timeline.
- Long press should open contextual actions.
- Pinch and zoom can control canvas or timeline scale if needed.
- Selection state should be visible at all times.
- All destructive actions should require confirmation.

## Composition Performance
Compose performance matters for an editor app [web:96].
- Use stable keys in lazy lists.
- Defer state reads where possible.
- Limit recompositions in frequently updating preview controls.
- Use lambda-based modifiers for rapidly changing values.
- Keep the preview canvas separate from UI overlays so frequent animation does not recompose unrelated panels.

## Preview UI
The preview area should be the visual center of the app.
- Show the current frame clearly.
- Expose play, pause, seek, and loop controls.
- Allow safe toggles for effects and overlays.
- Show beat markers and section markers on the timeline.
- Keep overlay controls lightweight and unobtrusive.

## Preset Library UI
Preset browsing should feel like a gallery.
- Show category chips or tabs.
- Display thumbnails and short descriptions.
- Allow filtering by style, mood, or color scheme.
- Show export recommendations for each preset.
- Let users preview a preset before applying it.

## Export UI
Export flow should be simple and explicit.
- Let users choose aspect ratio, quality, and bitrate.
- Show file size estimates when possible.
- Show progress, ETA, and cancel action.
- Surface export failures with actionable messages.
- Keep advanced export options behind an expandable section.

## Accessibility
The UI must be usable and legible.
- Maintain strong contrast.
- Support dynamic text where practical.
- Make touch targets large enough.
- Use clear labels for buttons and icons.
- Do not rely on color alone to indicate state.

## Responsiveness
- Use loading indicators for audio import, analysis, and export.
- Keep navigation and selection responsive under heavy render load.
- Avoid blocking the main thread with decoding or encoding work.
- Show graceful fallbacks for low-end devices.

## Theming
The default theme should match the phonk aesthetic.
- Dark background by default.
- Neon accent colors.
- Clear typography with strong contrast.
- Theme variants for dark, minimal, and high-contrast modes.
- Keep the UI theme separate from the visual scene theme.

## Testing
- Test screen state rendering.
- Test navigation and editor interactions.
- Test Compose recomposition-sensitive components.
- Test accessibility labels and touch targets.
- Verify preview, preset, and export screens on multiple device sizes [web:90][web:96].

## Maintenance Notes
Update this file when screen structure, interaction behavior, or Compose patterns change. Keep UI policy here and business logic in ViewModels or domain code [web:93][web:94][web:99].
