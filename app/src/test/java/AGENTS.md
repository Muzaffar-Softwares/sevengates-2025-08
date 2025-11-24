# Test Suite AGENT Guide

## Package Identity
- JVM test suite covering domain logic, Room migrations, Compose UI (Robolectric), and Paparazzi snapshots.
- Uses JUnit5 (via `de.mannodermaus.android-junit5`), Robolectric, Turbine, MockK, and Paparazzi.

## Setup & Run
- Full JVM suite: `./gradlew :app:testDebugUnitTest`
- Targeted packages: `./gradlew :app:testDebugUnitTest --tests "com.sevengates.<package>.*"`
- Snapshots only: `./gradlew :app:verifyPaparazziDebug`
- Coverage gate: `./gradlew :app:jacocoTestCoverageVerification`

## Patterns & Conventions
- Mirror production packages for test placement (e.g., `ui/TodayScreenTest.kt` aligns with `ui/TodayScreen.kt`).
- Use fixtures via `com.sevengates.fixtures.FixtureLoader` (`app/src/test/java/com/sevengates/fixtures/FixtureLoader.kt`) to load files under `app/tests/fixtures`.
- Compose UI tests prefer Paparazzi for layout regressions (`TodayScreenPaparazziTest.kt`, `ProgressScreenPaparazziTest.kt`) and Robolectric for logic (`TodayScreenTest.kt`).
- Room migrations must have explicit tests (`MigrationTest.kt`, `PersonaProfileMigrationTest.kt`, `SetLogWalMigrationTest.kt`) that assert schema JSON in `app/schemas`.
- Accessibility expectations are codified in tests like `TodayScreenAccessibilityTest.kt`, `WeekScorecardAccessibilityTest.kt`, and `IconContentDescriptionTest.kt`—follow similar assertions for new UI.
- Keep test clocks/dispatchers explicit; see `AppViewModelTest.kt` for coroutine usage patterns.

## Touch Points / Key Files
- Fixture helpers: `fixtures/FixtureLoader.kt`, `fixtures/FixtureLoaderTest.kt`.
- UI testing utilities: `ui/testing` helpers, Paparazzi snapshots in `ui/*PaparazziTest.kt`.
- Domain tests: `domain/progression/DoubleProgressionRulesetTest.kt`, `domain/WeeklyWorkloadTest.kt`.
- DB tests: `db/RoomSchemaTest.kt`, `db/MigrationTest.kt`, DAO tests under `db/*DaoTest.kt`.

## JIT Index Hints
- Find Paparazzi tests: `find app/src/test/java/com/sevengates/ui -name "*PaparazziTest.kt"`
- Locate Robolectric/JUnit tests: `find app/src/test/java -name "*Test.kt"`
- Search fixtures: `find app/tests/fixtures -type f`
- Scan snapshot baselines: `find app/src/test/java/com/sevengates/ui -name "*.png"` (generated artifacts)

## Common Gotchas
- Paparazzi tests can fail if compose UI uses platform resources not available to JVM; guard with defaults similar to `TodayScreenPaparazziTest.kt`.
- Keep tests deterministic: inject clocks/random seeds and avoid real time/wall-clock calls.
- When updating schemas, commit new/updated JSON under `app/schemas` to keep migration tests passing.

## Pre-PR Checks
`./gradlew :app:testDebugUnitTest :app:verifyPaparazziDebug :app:jacocoTestCoverageVerification` before merging test-impacting changes.
