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

    gradle testDebugUnitTest assembleDebug

Debug APK output: `build/outputs/apk/debug/`.

## Delivery status
Batches 7–9 have initial implementations connected to the TOOLS hub. Batch 10 release hardening and stage 11 completion are tracked in `docs/RELEASE-CHECKLIST.md`. CI verifies unit tests, APK assembly, offline manifest policy and artifact upload. A green CI run does not replace physical-device, visual, TalkBack or offline-hardware testing.

## Android project layout
The repository intentionally uses a single-root Android application module: `settings.gradle.kts` and the root `build.gradle.kts` configure the app, with production sources in `src/main` and unit tests in `src/test`. There is no included `:app` Gradle module. Duplicate legacy Kotlin sources under `app/src` have been removed to prevent editing or reviewing an inactive copy of the calculator UI.
