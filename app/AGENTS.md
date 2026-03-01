# App Module Agent Guide

## Package Identity
- Single Android app module using Kotlin + Jetpack Compose with the SevenDomains design system.
- Domain stays pure Kotlin (no Android deps); UI uses `com.sevengates.designsystem` components and tokens.

## Setup & Run
- Lint/format: `./gradlew ktlintCheck`
- Static analysis: `./gradlew detekt`
- Unit/Robolectric: `./gradlew testDebugUnitTest`
- Coverage gate: `./gradlew jacocoTestCoverageVerification`
- Assemble: `./gradlew assembleDebug`
- UI/Compose smoke: `./gradlew connectedDebugAndroidTest` (run when UI/platform behaviour changes)
- Snapshots: `./gradlew recordPaparazziDebug` (only when intentionally updating visuals)

## Patterns & Conventions
- Keep domain pure: see `app/src/main/java/com/sevengates/domain/AcwrCalculator.kt` for deterministic logic with no Android imports.
- Compose UI uses design system: copy patterns from `app/src/main/java/com/sevengates/designsystem/components/SevenCard.kt` and `SevenText.kt`; theme tokens live under `app/src/main/java/com/sevengates/designsystem/tokens/`.
- Feature/UI flows: `app/src/main/java/com/sevengates/ui/` and top-level `MainActivity.kt` show navigation and tab structure.
- Repositories/Use-cases: use interfaces in domain (e.g., `app/src/main/java/com/sevengates/domain/ReadinessRepository.kt`) and keep data layer boundaries in `app/src/main/java/com/sevengates/repository/`.
- Tests prefer `MainDispatcherExtension` and `app.cash.turbine`: see `app/src/test/java/com/sevengates/testing/` utilities and fixtures under `app/tests/fixtures/`.
- Accessibility: maintain >=48dp touch targets and meaningful content descriptions; avoid inline Material styles - wrap with Seven components instead.
- Migrations: bump Room version and export schema to `app/schemas` whenever DB entities change.

## Touch Points / Key Files
- App shell/navigation: `app/src/main/java/com/sevengates/MainActivity.kt`, `MainActivityTabContent.kt`
- Design system tokens & components: `app/src/main/java/com/sevengates/designsystem/**` (see `app/src/main/java/com/sevengates/designsystem/AGENTS.md` for deeper guidance)
- Domain utilities & policies: `app/src/main/java/com/sevengates/domain/AcwrCalculator.kt`, `WeeklyWorkload.kt`, `DeloadCadencePolicy.kt`
- Data/repository boundary: `app/src/main/java/com/sevengates/repository/`
- Tests & helpers: `app/src/test/java/com/sevengates/**`, fixtures in `app/tests/fixtures/`
- Room schemas: `app/schemas/`

## JIT Index Hints
- Find a composable: `rg -n "@Composable" app/src/main/java`
- Find design system usage: `rg -n "Seven[A-Z]" app/src/main/java`
- Find domain logic: `rg -n "class .*Calculator|Policy" app/src/main/java/com/sevengates/domain`
- Find tests for a feature: `rg -n "<FeatureName>" app/src/test/java`
- Locate fixtures: `ls app/tests/fixtures`

## Common Gotchas
- Do not reference Android APIs from `app/src/main/java/com/sevengates/domain`; keep it platform-free.
- Update Room schemas (`app/schemas`) and add migration tests when DB changes.
- Regenerate Paparazzi/Roborazzi snapshots only when UI updates are intentional.

## Pre-PR Checks (app scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest jacocoTestCoverageVerification assembleDebug`
- Add `connectedDebugAndroidTest` and `recordPaparazziDebug` when UI/platform behaviour or visuals change.
