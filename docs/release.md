# Release

## Purpose
This document defines release, signing, packaging, and verification rules for the Android phonk video maker. The release process should be predictable, repeatable, and safe [web:98].

## Release Goals
- Produce signed release builds.
- Keep versioning consistent.
- Verify core functionality before shipping.
- Make rollback and hotfixes manageable.
- Preserve user project compatibility across updates.

## Build Variants
Recommended variants:
- `debug`: local development and testing.
- `qa`: internal testing and performance checks.
- `release`: signed production build.
- `staging`: optional pre-release store testing.

## Signing
Android release builds must be signed with a consistent certificate [web:98].
- Store the keystore securely.
- Use the same signing identity for future updates.
- Never commit private signing material to the repository.
- Verify generated APKs or AABs before distribution.

## Versioning
Use a simple versioning scheme.
- `versionCode` increases for every release.
- `versionName` should be human-readable.
- Mention major visual or export changes in release notes.
- Keep migration behavior aligned with project file changes.

## Release Checklist
- Build the release artifact.
- Run unit and instrumented tests.
- Run export smoke tests on at least one real device.
- Verify audio import, preview, and export paths.
- Verify app starts cleanly after install.
- Verify project load/save compatibility.
- Verify signing and artifact integrity [web:98].

## Store Readiness
Before publishing:
- Check app icon, screenshots, and description.
- Confirm permissions are accurate and minimal.
- Confirm privacy policy and data handling statements.
- Confirm large-screen and phone layouts both work.
- Confirm crash reporting and analytics settings are correct if used.

## Hotfix Rules
- Hotfixes must be small and well-scoped.
- Fix regressions without changing unrelated behavior.
- Bump version numbers correctly.
- Re-run the critical smoke tests before release.

## Rollback Rules
- Keep previous stable artifacts available.
- Tag releases in source control.
- Maintain migration compatibility when possible.
- Avoid breaking saved projects or preset packs without a clear upgrade path.

## Maintenance Notes
Update this file whenever signing, build variants, or store release rules change. Keep release steps concise and enforce them consistently for every production build [web:98].
