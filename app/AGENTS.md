# app Module AGENT Guide

## Package Identity
- Android application module with Jetpack Compose UI, Room database, WorkManager background tasks, and Kotlin coroutines.
- Entry points live in `MainActivity.kt` and `MainActivityTabContent.kt`; feature logic is split by package (ui, db, domain, repository, etc.).

## Setup & Run
- Lint/format: `./gradlew :app:ktlintCheck :app:detekt`
- Unit tests + coverage: `./gradlew :app:testDebugUnitTest :app:jacocoTestCoverageVerification`
- Snapshot tests: `./gradlew :app:verifyPaparazziDebug`
- Build/debug APK: `./gradlew :app:assembleDebug`
- Instrumentation: `./gradlew :app:connectedDebugAndroidTest` when UI/platform behaviour changes.
- Regenerate Room schemas (KSP): `./gradlew :app:kspDebugKotlin` or rerun unit tests that touch Room.

## Patterns & Conventions
- Package by feature/boundary: `ui/` for screens, `db/` for Room entities/DAOs, `domain/` for pure logic, `repository/` for data orchestration, `designsystem/` for shared UI primitives.
- Prefer dependency injection via constructors (see `AppViewModelFactory.kt`) and pass clocks/dispatchers for testability.
- Compose screens should pull UI state from view models (`AppViewModel.kt`, `LogSessionViewModel.kt`) and render with design system components (`designsystem/components`).
- Keep domain logic free of Android types; reuse helpers from `domain/progression` and `domain/logger` rather than embedding rules in UI/repositories.
- Use Room access through DAOs and repository facades (e.g., `SessionRepository.kt`, `HealthIntegrationRepository.kt`); avoid direct SQL in UI.
- Keep WorkManager/notification hooks in `snacks/` and `notifications/` packages; encapsulate scheduling behind controllers like `MovementSnackWorkController`.

## Touch Points / Key Files
- App shell & navigation: `MainActivity.kt`, `MainActivityTabContent.kt`, `ui/AppViewModel.kt`, `ui/AppNavigationBar.kt`.
- Design system primitives: `designsystem/components/*.kt`, tokens in `designsystem/tokens/*.kt`.
- Database wiring: `db/AppDatabase.kt`, `db/DatabaseProvider.kt`, migrations in `db/Migrations.kt`.
- Domain rules: `domain/progression/DoubleProgressionRuleset.kt`, `domain/DeloadCadencePolicy.kt`, `domain/AcwrCalculator.kt`.
- Data pipelines: `repository/SessionRepository.kt`, `repository/SwapFilterCalculator.kt`, `data/PreferencesRepository.kt`.

## JIT Index Hints
- Search feature packages: `rg -n "package com\.sevengates\.(ui|db|domain|repository)" app/src/main/java`
- Find composables: `rg -n "@Composable" app/src/main/java/com/sevengates/ui`
- Locate Room annotations: `rg -n "@Entity|@Dao|@Database" app/src/main/java/com/sevengates/db`
- Spot tests per feature: `find app/src/test/java -maxdepth 3 -name "*<Feature>*Test.kt"`

## Common Gotchas
- Room schemas must stay in sync: update JSON under `app/schemas` after entity/migration changes.
- Paparazzi tests live alongside UI tests (e.g., `TodayScreenPaparazziTest.kt`); regenerate snapshots via `verifyPaparazziDebug` when UI changes are intentional.
- Coverage gate requires ≥70% on domain classes; keep new logic unit-testable without Android dependencies.

## Pre-PR Checks
`./gradlew :app:ktlintCheck :app:detekt :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:verifyPaparazziDebug :app:assembleDebug` (plus `:app:connectedDebugAndroidTest` when UI/platform updates occur)
