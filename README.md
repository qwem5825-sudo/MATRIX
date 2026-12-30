# MATRIX

MATRIX is an offline-first scientific calculator for Android, built around a tactile physical-calculator experience.

## Product capabilities
- Scientific expression parser, DEG/RAD, memory, cursor-aware editing, history and expression templates.
- Algebra solvers and numerical calculus.
- Complex arithmetic, matrices, vectors, arbitrary-base conversion and bitwise operations.
- Statistics, probability, graph plotting/tracing, function tables, editable paired data and CSV export.
- Everyday professional tools: finance, dates, unit conversions, constants and significant figures.
- Engineering and physics: Ohm's law, electrical power, parallel resistance, constant-acceleration kinematics, force, work, kinetic/potential energy and circle/sphere/cylinder/triangle geometry.
- Personal workflow foundations: persistent calculation history, up to 20 named numeric registers, classic/high-contrast/light theme preferences, optional key haptics, large-display text option and calculator-key accessibility labels.
- Offline/local-data foundation: no INTERNET permission; history and named registers use app-private preferences; Android backup is disabled.

## Build
Use JDK 17, Android SDK 35 and Gradle 8.9:

    gradle testDebugUnitTest assembleDebug assembleRelease

Debug APK output: `build/outputs/apk/debug/`.\n\nRelease APK output: `build/outputs/apk/release/` (unsigned unless a release signing configuration is supplied). CI publishes separate debug and unsigned-release artifacts.

## Delivery status
Batches 1–10 have calculator engines and tool entry points with automated unit coverage. The main calculator screen uses a compact, classic scientific-calculator shell with an LCD-style display, tactile keypad styling and scroll support for smaller screens. CI builds debug and unsigned release APKs, runs unit tests, verifies the offline manifest and uploads both artifacts. A green CI run does not replace physical-device, visual, TalkBack or offline-hardware testing. See `docs/RELEASE-CHECKLIST.md` before treating this project as production-ready.

## Android project layout
The repository intentionally uses a single-root Android application module: `settings.gradle.kts` and the root `build.gradle.kts` configure the app, with production sources in `src/main` and unit tests in `src/test`. There is no included `:app` Gradle module. Duplicate legacy Kotlin sources under `app/src` have been removed to prevent editing or reviewing an inactive copy of the calculator UI.
