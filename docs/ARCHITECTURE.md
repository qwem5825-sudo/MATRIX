# MATRIX Architecture

## Current baseline
MATRIX is a native Android application written in Kotlin. The current UI uses Android Views so the calculator shell stays lightweight and responsive. The calculation engine is a pure Kotlin component and does not request network access.

## Boundaries
- Presentation: `MainActivity` owns the current calculator screen and key interaction.
- Domain: `CalculatorEngine` parses and evaluates numeric expressions.
- Platform: Android provides display metrics, haptics, and lifecycle integration.
- Verification: JVM unit tests cover deterministic mathematical behavior.

## Engineering rules
1. Keep mathematical logic out of view click handlers.
2. Never evaluate user input as executable code.
3. Reject malformed expressions and non-finite results with clear errors.
4. Keep calculations available offline.
5. Keep angle mode explicit and test both DEG and RAD.
6. Do not mark a feature complete until tests and an Android build pass.

## Planned evolution
As modes expand, split the engine into focused modules for algebra, complex numbers, matrices, vectors, statistics, numerical methods, units, and engineering. UI modes should call domain APIs rather than implement formulas in views.
