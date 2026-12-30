# MATRIX Release Checklist — Batch 10 and Stage 11

## Batch 10 — Integration and release
- [x] Keep the Android manifest free of the INTERNET permission for offline calculation.
- [x] Disable Android app backup for local calculation history and named registers.
- [x] Run unit tests and assemble debug and release APKs in GitHub Actions.\n- [x] Upload separate debug and unsigned-release APK artifacts from CI.
- [x] Fail CI if the APK artifact is missing.
- [ ] Manually verify every calculation engine is reachable from the user interface and produces expected results.
- [ ] Review numerical edge cases and parser/display integration across all batches.
- [ ] Verify portrait/landscape and small-screen layouts on physical Android devices.
- [ ] Run an on-device offline check with network disabled.
- [ ] Produce and verify a signed release APK/AAB; debug artifacts are not release-signed.
- [ ] Complete user-facing documentation and release notes.

## Stage 11 — Final completion pass (not a feature batch)
- [ ] Replace temporary dialog-heavy tool navigation with consistent accessible screens where needed.\n- [x] Apply a compact scientific-calculator shell, LCD panel, tactile key styling and small-screen scrolling to the main screen (physical-device visual review still required).
- [ ] Verify real stacked fraction entry/display and CASIO-style LCD/keypad geometry.
- [ ] Verify all themes and large-text preference on device; verify Android TalkBack navigation.
- [ ] Verify persistent history, named registers, memory and CSV export across process restarts.
- [x] Run all configured unit tests and build debug/unsigned-release APKs on the latest verified commit.
- [ ] Conduct end-to-end testing on at least one physical Android device.
- [ ] Confirm no accidental network dependency or permission was introduced.
- [ ] Publish a verified artifact and document known limitations.

## Acceptance note
A green CI run proves only that automated tests and configured build steps passed. It does not prove visual parity, physical-device behavior, TalkBack usability, offline operation on hardware, or release signing. Those checks require explicit evidence before final acceptance.
