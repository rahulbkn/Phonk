# Security

## Purpose
This document defines the security and privacy rules for the Android phonk video maker. The app should keep user files local by default, request minimal permissions, and avoid unnecessary data exposure.

## Security Goals
- Minimize permissions.
- Keep local project data private.
- Avoid hardcoded secrets.
- Prevent unsafe file handling.
- Keep network features optional and explicit.

## Permission Rules
- Request only the permissions required for import, export, and optional microphone use.
- Explain every permission with a clear user-facing reason.
- Do not request background access unless it is truly needed.
- Do not gate core editing behind unrelated permissions.

## File Handling
- Read only from user-approved locations.
- Write exports to app-approved or user-approved destinations.
- Sanitize filenames and paths.
- Use temporary files safely and delete them after failure when appropriate.
- Never execute imported files as code.

## Project Data
- Treat project files as user content.
- Keep local autosaves private.
- Avoid storing sensitive data in logs.
- Do not embed tokens, secrets, or credentials in project metadata.
- Back up only with explicit user action.

## Network Rules
- Keep the app fully usable offline for core editing.
- Make cloud AI features optional and clearly labeled.
- Use secure transport for any network request.
- Do not transmit audio or project data without explicit consent.
- Document every remote dependency.

## Logging Rules
- Logs should be useful for debugging but not overly verbose.
- Do not log file contents, keys, or user credentials.
- Mask sensitive paths when practical.
- Separate debug logs from release telemetry.

## Third-Party Components
- Audit libraries before adding them.
- Prefer well-maintained dependencies.
- Track licenses for assets, fonts, and sound packs.
- Review any SDK that can access audio, files, or network content.

## Maintenance Notes
Update this file when permissions, storage behavior, network features, or third-party integrations change. Security rules should remain strict even if future product features expand.
