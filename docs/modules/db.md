# Database Module (`com.sevengates.db`)

The database module owns all persistence for SevenDomains. It exposes a Room database (`AppDatabase`) with DAOs for sessions, day logs, movement snacks, strength sets, sharpness metrics, and analytics events.

## Entities & Tables
- `DayLog` / `day_logs`: nutrition + sleep fields (`proteinMet`, `creatineTaken`, `sleepHours`).
- `Session` / `sessions`: training sessions with readiness/meta data.
- `MovementSnack` / `movement_snacks`: scheduled 30-minute movement prompts.
- `StrengthSet` / `strength_sets`: strength set logging keyed to sessions (FK cascade).
- `SharpnessEntry` / `sharpness`: balance/reaction testing history.
- `AnalyticsEventEntity` / `analytics_events`: local analytics payloads for activation, session completion, “Green Week”, etc.

Entities live under `app/src/main/java/com/sevengates/db/**`. Room schema exports are committed in `app/schemas/` and must be refreshed whenever the version changes.

## Migrations & Versioning
- `AppDatabase` is currently **version 8**.
- Migration objects live in `Migrations.kt` and are registered through `AppDatabase.ALL_MIGRATIONS`.
- We never run destructive migrations. On version bumps:
  1. Add a `Migration_x_y` entry with explicit SQL (no implicit `DROP TABLE`).
  2. Update fixtures/DAOs/tests alongside the schema change.
  3. Export the schema (`./gradlew :app:generateSafeArgs` is not needed—use Room export) and commit JSON snapshots.
  4. Add a migration test covering both forward migration and data backfill.

## Access Patterns
- All DAO methods should be `suspend` or return `Flow` as per `AGENTS.md`. Several DAOs (e.g., `MovementSnackDao`) already follow this pattern; new methods must do the same.
- `DatabaseProvider` wires a singleton Room instance. It currently calls `allowMainThreadQueries()` to simplify agent usage—production should move to `Dispatchers.IO` before shipping.
- Consumers live under `repository/` or domain services; keep Android dependencies out of the domain layer.

## Testing & Tooling
- Unit tests belong in `app/src/test/java/com/sevengates/db/` with Robolectric as needed.
- Migration tests should assert both schema shape and data transformation (fixtures in `app/tests/fixtures/db/**`).
- Every PR touching the DB must run: `ktlintCheck`, `detekt`, `testDebugUnitTest`, `jacocoTestCoverageVerification`, and refresh `app/schemas`.
- When adding new tables/columns, update the [Data Retention & Deletion guide](../policies/data-retention.md).

## Open Questions / TODOs
- Replace `allowMainThreadQueries()` with dispatcher-aware builders before public beta.
- Add automated purging of `analytics_events` (target ≤ 30 days retained) once sync is enabled.
- Document the planned export format for user-requested data.
