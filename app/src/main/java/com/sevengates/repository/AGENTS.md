# Repository Layer Agent Guide

## Package Identity
- Data/repository layer boundaries for the app: orchestrates data sources, applies domain contracts, and keeps side-effects contained.
- Uses Room and platform/data integrations; keep domain contracts implemented here, not in domain.

## Setup & Run
- Unit/Robolectric: `./gradlew testDebugUnitTest`
- Lint/analysis: `./gradlew ktlintCheck detekt`
- Room schema updates: export to `app/schemas` when entities change; add migration tests in `app/src/test/java/com/sevengates/repository/`.

## Patterns & Conventions
- Keep interfaces in domain; concrete implementations here (e.g., `HealthIntegrationRepository.kt`, `SessionRepository.kt`, `ContentRepository.kt`, `EquipmentRepository.kt`, `SharpnessRepository.kt`).
- Calculators tied to data layer stay here: `SwapFilterCalculator.kt`.
- Persisted stores (Room): e.g., `RoomHealthSnapshotStore.kt` should handle migrations and schema exports.
- Map data models to domain types explicitly; avoid leaking Room/DTO classes across layers.
- Tests should stub external boundaries and use fixtures where possible: see `app/src/test/java/com/sevengates/repository/*Test.kt`.

## Touch Points / Key Files
- Repositories: `HealthIntegrationRepository.kt`, `SessionRepository.kt`, `ContentRepository.kt`, `EquipmentRepository.kt`, `LessonRepository.kt`, `SharpnessRepository.kt`
- Calculators: `SwapFilterCalculator.kt`
- Storage: `RoomHealthSnapshotStore.kt`
- Tests: `app/src/test/java/com/sevengates/repository/SessionRepositoryTest.kt`, `ContentRepositoryTest.kt`, `HealthIntegrationRepositoryTest.kt`, `SwapFilterCalculatorTest.kt`, `ProgressRepositoryTest.kt`
- Schemas: `app/schemas/`

## JIT Index Hints
- Find repository implementations: `rg -n "Repository" app/src/main/java/com/sevengates/repository`
- Find repository tests: `rg -n "RepositoryTest" app/src/test/java/com/sevengates/repository`
- Find schema snapshots: `ls app/schemas`

## Common Gotchas
- Keep Room migrations in sync with schema exports; add migration tests on version bumps.
- Do not pull Android/Compose UI concerns into repositories; keep them data-boundary only.
- Avoid leaking Room entities to domain/UI; map to domain models.

## Pre-PR Checks (repository scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest` (add schema export/migration tests when DB changes)
