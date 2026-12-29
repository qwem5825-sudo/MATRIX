# MATRIX

MATRIX is an offline-first scientific calculator for Android, built around a tactile, physical-calculator experience.

## Product direction
- Premium black-and-gold instrument-inspired interface.
- Responsive raised keypad with press feedback.
- Scientific expression entry with parentheses, powers, roots, trigonometry and logarithms.
- Local calculation flow; no account or network permission required.

## Build
Open this repository in Android Studio with JDK 17 and Android SDK 35, then run the app configuration.

    gradle :app:assembleDebug

The first Gradle build requires internet access to resolve the Android Gradle Plugin. Calculations run locally after installation.

## Current status
The repository contains a native Android foundation, tactile calculator shell, scientific expression engine, editable cursor-based input, expression templates, mixed-fraction parsing, LCD symbol preview, and local calculation history. Batch 2 remains in progress; the algebra/solver workstream for Batch 3 has now been started. The previously validated revision passed Android debug APK assembly and artifact upload. The latest interaction/display refinements are pushed and their corrected test suite is awaiting a fresh CI result. On-device interaction and visual checks remain outstanding. Batch 3 solver primitives already present in the repository include linear equations, quadratic equations (including complex-root classification), 2×2 linear systems, linear inequalities, and bracketed bisection roots; they are not yet integrated into the app UI. UI integration, polynomial extensions, derivatives/limits/integration, and broader verification remain pending.

## Roadmap — exactly 10 development batches
1. Android foundation, tactile calculator shell, expression engine, and basic scientific operations.
2. Editing cursor, expression templates, fractions, roots, powers, and richer display rendering.
3. Equation, inequality, polynomial, and numerical solver modes.
4. Matrix, vector, complex-number, and Base-N modes.
5. Statistics, distributions, probability, and regression.
6. Tables, graphing, and spreadsheet workspace.
7. Financial, unit-conversion, constants, and measurement tools.
8. Engineering, electronics, mechanics, and physics toolsets.
9. Persistent history, memory registers, accessibility, haptics, and sound preferences.
10. Integration, performance, localization, release packaging, and final verification.

A feature is marked complete only after implementation and verification.
