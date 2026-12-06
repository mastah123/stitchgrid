# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.2.0] - 2026-12-04

### Added
- Grid editor, opened by tapping a pattern in the library. One finger draws, two fingers pan and zoom.
- Tools: pencil, eraser, fill, color picker, line and rectangle (outline or filled), with a live preview for line and rectangle.
- Mirror drawing: left–right, top–bottom or both, with the mirror axis shown on the grid.
- Undo and redo, capped at 100 steps and a total size limit so large grids stay light on memory.
- Color palette: add custom colors (hue, saturation, brightness, hex code) or pick from a starter DMC list; edit a color by long pressing it; remove colors that are not used.
- A unique symbol for each color, with a Symbols switch to show them on the grid. Up to 54 colors per pattern.
- Grid lines with a stronger line every 10 cells, and a Grid switch.
- Automatic saving after every change. Progress is kept, except on cells that no longer have a stitch.
- Details screen is now reached from the pattern's menu.
- Unit tests for shapes, fill, mirror, history, the editor, colors, the thread palette file and saving.

### Changed
- Tapping a pattern in the library now opens the editor instead of the details screen.

### Notes
- The DMC list is a starter set with approximate screen colors. Check it against your thread card.
- Row and column numbers, selection tools, resizing, color replace, half stitches and backstitch editing are planned for 0.4.0.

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
[0.2.0]: #020---2026-12-04
[0.1.0]: #010---2026-12-02
