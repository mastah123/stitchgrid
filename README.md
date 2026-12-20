# StitchGrid

Design pixel patterns and track your progress, one stitch at a time. Built for cross stitch, crochet, beading, embroidery and any other craft that works from a grid.

**Version 1.15.1** · Android 8.0+ · Kotlin + Jetpack Compose · works fully offline

## Status

All planned features are implemented. The code has been written without access to an Android build environment, so report anything that does not work as described in `docs/TESTING.md`.

| Area | Status |
| --- | --- |
| Pattern library (create, rename, duplicate, delete) | Available |
| Local storage with a data model ready for half stitches and backstitch | Available |
| Light and dark themes | Available |
| Grid editor: pencil, eraser, fill, picker, line, rectangle, circle, ellipse, symmetry, tile repeat, undo/redo, zoom and pan | Available |
| Color palette: custom colors, DMC starter list, symbol per color | Available |
| View mode with tick-off tracking | Done (0.3.0) |
| Select, copy, paste, move, flip, rotate; resize; replace color; row/column numbers | Done (0.4.0) |
| Half and quarter stitches, backstitch | Done (0.5.0) |
| Import a pattern from an image | Done (0.6.0) |
| Export (PNG, PDF, shopping list) and backup file | Done (0.7.0) |
| Thumbnails, folders and search in the library | Done (0.8.0) |
| Stitching timer and stats | Done (0.9.0) |
| Privacy policy screen, accessibility and localization review | Done (1.0.0) |
| New editor layout: icon toolbar, color strip, brush sizes, new color picker | Done (1.1.0) |
| Pixel art craft; each craft shows only its own functions | Done (1.2.0) |
| Perler beads craft with square, circle and hexagon boards | Done (1.3.0) |
| Pixel-art import with automatic grid detection; size presets and drop-downs in New pattern | Done (1.5.0) |

## Screenshots

<!-- Add your screenshots to docs/screenshots/ and link them below. -->

| Library | Pattern details | Dark theme |
| --- | --- | --- |
| _screenshot here_ | _screenshot here_ | _screenshot here_ |

## Features

- Square grids up to 250 × 250 cells
- Free color picker plus thread palettes (DMC first), with a symbol per color for black and white printing
- Editor tools: pencil, fill, eraser, eyedropper, line, rectangle, circle, ellipse, symmetry (left-right, top-bottom, both, diagonal, rotate), tile repeat, undo and redo
- View mode: tap to tick stitches, row highlight, touch lock, progress and auto-save
- New pattern with drop-down choices for craft, board shape and size (presets 8 × 8 to 250 × 250)
- Image import in two modes: pixel art (the grid is detected automatically) or normal image (size and colors by hand)
- Export to PNG and PDF, share or print the chart, color counts, and a versioned backup file

## Thread colors

The DMC list in `app/src/main/assets/threads/dmc.json` is a starter set with approximate screen colors. Check it against your thread card, and add or fix entries in that file (no code change needed).

## Privacy

StitchGrid asks for no permissions and has no internet access. Your patterns stay on your device. See [docs/PRIVACY.md](docs/PRIVACY.md); the same text is in the app (Library → ⋮ → Privacy policy).

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- Room (SQLite) for storage
- kotlinx.serialization for the sparse parts of a pattern
- Gradle (Kotlin DSL) with a version catalog

## Project structure

```
app/src/main/java/com/example/stitchgrid/
  domain/   Pattern model, editor logic (tools, undo history), colors
  data/     Room database, codecs, repository
  ui/       Theme, navigation, library, details, editor and tracker screens
app/src/test/                     Unit tests
docs/TESTING.md                   Manual test checklist
.github/workflows/build.yml       CI build
```

## Build

You need JDK 17 and the Android SDK (Android Studio installs both).

```
gradle testDebugUnitTest   # run unit tests
gradle assembleDebug       # build the debug APK
```

The project does not include the Gradle wrapper. Run `gradle wrapper` once if you want one.

## Continuous integration and signing

GitHub Actions builds the project on every push to `master`. It runs the unit tests and uploads a debug APK. When the signing secrets exist, it also builds a signed release APK.

Add these repository secrets (Settings → Secrets and variables → Actions):

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | The release keystore, base64 encoded on one line |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias |
| `KEY_PASSWORD` | Key password |

Never commit a keystore or password to the repository.

## Package ID

The app currently uses the placeholder ID `com.example.stitchgrid`. Change `namespace` and `applicationId` in `app/build.gradle.kts` (and move the source folders) before publishing to the Play Store.

## License

MIT. See [LICENSE](LICENSE).
