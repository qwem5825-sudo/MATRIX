# MATRIX — Ten Feature Batches + Final Completion Pass

The product scope consists of ten feature batches. Work is organized into delivery groups: batches 1–3, 4–6, 7–9, and batch 10. After those ten batches, a final completion pass (stage 11) closes missing files, integration gaps and advanced refinements across the ten batches. Stage 11 is not a new feature batch.

1. **Foundation and scientific core:** native Android project, responsive calculator shell, robust expression parser, numeric formatting, input model, DEG/RAD, memory and basic scientific operations.
2. **Natural calculator interaction:** editable cursor, expression templates, fractions, mixed fractions, roots, powers, replay, history and readable mathematical display.
3. **Algebra and solvers:** linear and quadratic equations, polynomial equations, systems, inequalities, numerical roots, derivatives, limits and numerical integration methods with stated numerical limits.
4. **Advanced number systems:** complex arithmetic and integer powers; matrix addition/subtraction/multiplication, determinant, inverse and transpose; vector magnitude, dot/cross products and angle; arbitrary-precision Base-N conversion and bitwise operations.
5. **Statistics and probability:** descriptive summaries, quartiles, variance and standard deviation; linear regression; combinations and permutations; binomial PMF/CDF, Poisson PMF, normal PDF/CDF approximation and data lists.
6. **Visual mathematics:** offline function plotting and trace slider; generated x/y tables; editable paired-data sheet; CSV export through the Android document picker.
7. **Everyday professional tools:** finance, dates, time, unit conversions, constants, significant figures and measurement.
8. **Engineering and physics:** electrical circuits, electronics, mechanics, kinematics, geometry and physics calculators with units.
9. **Personal workflow and accessibility:** persistent history, named memories/registers, themes, haptics, optional sounds, accessibility and localization foundations.
10. **Integration and release:** performance, numerical edge cases, device layouts, offline audit, automated tests, APK/AAB packaging, documentation and final verification.
11. **Final completion pass (not a feature batch):** finish any missing files and incomplete integrations across batches 1–10; improve numerical reliability, UX, accessibility, performance, documentation, release packaging and end-to-end verification.

A batch may contain many internal workstreams, but each batch must be complete and verified before the next group is accepted. Progress is reported against implemented and verified capabilities, not raw file totals.

## Group 2 implementation checkpoint (in progress)
- Batch 4 engines and UI: complex numbers; matrix/vector operations; arbitrary-base conversion and bitwise utilities.
- Batch 5 engines and UI: descriptive statistics, quartiles, regression, combinatorics and discrete/continuous probability distributions.
- Batch 6 engines and UI: graph plotting/tracing, function tables, editable paired data and CSV export.
- Automated tests were added for each new calculation domain. Group 2 is not accepted until the current CI run succeeds, edge cases are reviewed, and the UI is exercised on an Android device. CI is not a substitute for device testing.
