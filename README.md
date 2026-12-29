# MATRIX

MATRIX is an offline-first scientific calculator for Android, built around a tactile, physical-calculator experience.

## Product direction
- Premium black-and-gold instrument-inspired interface.
- Responsive raised keypad with press feedback and cursor-aware editing.
- Scientific expression entry with parentheses, powers, roots, trigonometry, logarithms, constants and mixed fractions.
- Local calculation history and numerical/algebra solver tools; no account or network permission required for calculations.

## Build
Open this repository in Android Studio with JDK 17 and Android SDK 35, then run:

    gradle :app:testDebugUnitTest :app:assembleDebug

The first Gradle build requires internet access to resolve the Android Gradle Plugin. Calculations run locally after installation.

## Current implementation
- Native Android activity, premium calculator shell, LCD-style expression preview and tactile keypad.
- Scientific parser with operator precedence, right-associative powers, unary signs, DEG/RAD, constants, trigonometric/inverse trigonometric functions, logarithms, roots and mixed fractions.
- Cursor-aware insertion/deletion, one-shot SHIFT, sign toggle, answer chaining, persistent MC/MR/M+/M- memory, local history and expression templates.
- Algebra tools: linear and quadratic equations, 2×2 systems, linear inequalities and polynomial real roots through degree 9.
- Numerical calculus: central-difference derivative, one-/two-sided limits and adaptive Simpson definite integration.
- Advanced number systems (batch 4): complex arithmetic, integer complex powers, matrix arithmetic/determinant/inverse/transpose, vector dot/cross/magnitude/angle, arbitrary-base conversion and fixed-width bitwise operations.
- Statistics and probability (batch 5): descriptive summaries, quartiles, variance/standard deviation, least-squares regression, combinations, permutations, binomial PMF/CDF, Poisson PMF and normal PDF/CDF approximation.
- Visual mathematics (batch 6): offline function plotting with a movable trace, generated x/y tables, editable paired-data sheet and CSV export through Android's document picker.
- Unit tests cover parser, display conversion, algebra/calculus solvers, complex arithmetic, matrix/vector operations, base conversion, statistics/probability and data tables.

## Delivery plan
The product has ten feature batches, delivered in groups: 1–3, 4–6, 7–9, then 10. A final eleventh completion pass is reserved only for cross-batch missing files, integration gaps, stability, accessibility, performance and release verification; it is not a new feature batch.

A batch is accepted only when its promised capabilities are implemented, connected to the app where applicable, and verified. CI success does not replace visual and interaction testing on a physical Android device.

## Current delivery status
The second delivery group (batches 4–6) has been started and its first implementation pass is integrated into the main calculator through the TOOLS hub. The group remains in progress until CI, edge-case tests, UI review and physical-device interaction checks are complete.
