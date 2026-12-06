# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.1.0] - 2026-12-02

### Added
- Android project setup: Kotlin, Jetpack Compose, Material 3, Room, minimum Android 8.0 (API 26).
- Pattern library screen with an empty state, a create dialog (name, size 1–250, craft type with default sizes), and rename, duplicate and delete actions with a confirmation for delete.
- Pattern details screen showing craft, size, stitch count, progress and dates.
- Local storage for patterns. The data model already supports a color palette with symbols, half and quarter stitches, backstitch lines, and per-cell progress.
- Light and dark themes that follow the system setting.
- Unit tests for the data model, codecs, validation and repository.
- GitHub Actions workflow that runs tests, builds a debug APK, and builds a signed release APK when signing secrets are present.
- README, MIT license and a manual testing checklist.

### Notes
- Duplicating a pattern copies its design and starts progress again from zero.
- The app asks for no permissions and keeps all data on the device.

[Unreleased]: #unreleased
[0.1.0]: #010---2026-12-02
