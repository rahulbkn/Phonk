# Presets

## Purpose
This document defines the preset system for phonk templates, beat-reactive effects, and reusable visual styles. Presets let users create high-quality videos quickly without manually configuring every layer [web:75][web:76][web:79].

## Preset Goals
- Make the app easy for beginners.
- Keep advanced controls available for power users.
- Store presets in a stable, versioned format.
- Support theme packs and style variations.
- Keep preview and export behavior consistent.

## Preset Structure
A preset is a structured definition of:
- Visual theme.
- Background and foreground layers.
- Audio trigger mappings.
- Animation curves.
- Effect parameters.
- Default export recommendations.
- Optional UI labels and thumbnail metadata.

## Recommended Fields
Each preset should have:
- `id`
- `name`
- `version`
- `category`
- `description`
- `tags`
- `author`
- `thumbnail`
- `defaultAspectRatio`
- `defaultQualityProfile`
- `layers`
- `effects`
- `triggers`
- `animations`
- `colors`
- `fonts`
- `exportHints`

## Example Schema
```json
{
  "id": "drift_phonk_neon",
  "name": "Drift Phonk Neon",
  "version": 1,
  "category": "phonk",
  "tags": ["neon", "glitch", "dark"],
  "defaultAspectRatio": "9:16",
  "defaultQualityProfile": "standard",
  "layers": [],
  "effects": [],
  "triggers": [],
  "animations": [],
  "colors": {
    "primary": "#ff2d55",
    "secondary": "#7a5cff",
    "accent": "#00d4ff"
  },
  "fonts": {
    "title": "Bebas Neue",
    "body": "Inter"
  },
  "exportHints": {
    "fps": 30,
    "bitrate": 12000000
  }
}		
