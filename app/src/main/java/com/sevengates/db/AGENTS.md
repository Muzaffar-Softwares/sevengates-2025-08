# Database Package AGENT Guide

## Package Identity
- Room database layer for the app: entities, DAOs, migrations, and helpers for exporting schemas.
- Primary database defined in `AppDatabase.kt` with entities such as `Session`, `DayLog`, `MovementSnack`, `SharpnessEntry`, and analytics tables under `analytics/`.

## Setup & Run
- Regenerate schemas: `./gradlew :app:kspDebugKotlin` or rerun `:app:testDebugUnitTest` (Room annotation processing writes to `app/schemas`).
- Run DB tests: `./gradlew :app:testDebugUnitTest --tests "com.sevengates.db.*"`
- Lint/typecheck: `./gradlew :app:ktlintCheck :app:detekt`

## Patterns & Conventions
- Define entities with stable primary keys and explicit table names (see `Session.kt`, `DayLog.kt`, `MovementSnack.kt`).
- Keep DAO interfaces small and descriptive (e.g., `SessionDao.kt`, `DayLogDao.kt`, `AnalyticsEventDao.kt`). Prefer `suspend` functions and `Flow` for observers.
- Centralize database wiring in `AppDatabase.kt`; expose `DatabaseProvider.kt` for instantiation. Avoid instantiating Room directly elsewhere.
- Store conversions in `Converters.kt`; add new type adapters here rather than inline converters.
- Migrations live in `Migrations.kt` and helpers like `PersonaMigrationHelper.kt`; always bump the version, export schemas, and add migration tests.
- Use seeders such as `PersonaProfileSeeder.kt` for default data; keep them idempotent.

## Touch Points / Key Files
- Database config: `AppDatabase.kt`, `DatabaseProvider.kt`, `Migrations.kt`, `Converters.kt`.
- Entities/DAOs: `Session.kt` + `SessionDao.kt`, `DayLog.kt` + `DayLogDao.kt`, `MovementSnack.kt` + `MovementSnackDao.kt`, `StrengthSet.kt` + `StrengthSetDao.kt`, `AnalyticsEventEntity.kt` + `AnalyticsEventDao.kt`.
- Utilities: `PersonaMigrationHelper.kt`, `SetLogWalDao.kt`/`SetLogWalEntry.kt`, `HealthSnapshotDao.kt`/`HealthSnapshotEntity.kt`.

## JIT Index Hints
- Find entities/DAOs: `rg -n "@Entity|@Dao" app/src/main/java/com/sevengates/db`
- Locate migrations: `rg -n "Migration" app/src/main/java/com/sevengates/db`
- Schemas for tests: `ls app/schemas` (kept under version control)
- DB tests: `find app/src/test/java/com/sevengates/db -name "*Test.kt"`

## Common Gotchas
- Always export/update schema JSON in `app/schemas` when entities or migrations change—tests assert schema consistency (see `RoomSchemaTest.kt`).
- Migration coverage is mandatory; add/adjust tests like `MigrationTest.kt`, `PersonaProfileMigrationTest.kt`, `SetLogWalMigrationTest.kt` when bumping versions.
- Avoid blocking calls on the main thread; use suspend DAO APIs and dispatch to IO from repositories.

## Pre-PR Checks
`./gradlew :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:ktlintCheck` (ensure DB tests pass and schemas refreshed).
