# StitchGrid

Design pixel patterns and track your progress, one stitch at a time. Built for cross stitch, crochet, beading, embroidery and any other craft that works from a grid.

**Version 0.1.0** · Android 8.0+ · Kotlin + Jetpack Compose · works fully offline

## Status

StitchGrid is in early development. The foundation is in place; the editor and tracker are coming in the next releases.

| Area | Status |
| --- | --- |
| Pattern library (create, rename, duplicate, delete) | Available |
| Local storage with a data model ready for half stitches and backstitch | Available |
| Light and dark themes | Available |
| Grid editor | Planned (0.2.0) |
| View mode with tick-off tracking | Planned (0.3.0) |
| Selection tools, resize, half stitches, backstitch | Planned (0.4.0) |
| Import a pattern from an image | Planned (0.5.0) |
| Export (PNG, PDF, shopping list) and backup file | Planned (0.6.0) |
| Thumbnails, folders, search, stats | Planned (0.7.0) |

## Screenshots

<!-- Add your screenshots to docs/screenshots/ and link them below. -->

| Library | Pattern details | Dark theme |
| --- | --- | --- |
| _screenshot here_ | _screenshot here_ | _screenshot here_ |

## Features (planned)

- Square grids up to 250 × 250 cells
- Free color picker plus thread palettes (DMC first), with a symbol per color for black and white printing
- Editor tools: pencil, fill, eraser, eyedropper, line, rectangle, mirror, undo and redo
- View mode: tap to tick stitches, row highlight, touch lock, progress and auto-save
- Image import with automatic size and color detection, and manual control
- Export to PNG and PDF, color counts, and a versioned backup file

## Privacy

StitchGrid asks for no permissions. Your patterns stay on your device.

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- Room (SQLite) for storage
- kotlinx.serialization for the sparse parts of a pattern
- Gradle (Kotlin DSL) with a version catalog

## Project structure

```
app/src/main/java/com/example/stitchgrid/
  domain/   Pattern model, validation rules, progress bits
  data/     Room database, codecs, repository
  ui/       Theme, navigation, library and details screens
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
