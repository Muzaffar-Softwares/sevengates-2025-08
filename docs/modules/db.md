# Database Module (`com.sevengates.db`)

The database module owns all Room persistence for SevenDomains. It is the source of truth for training history, microdose decisions, movement snacks, and supporting profile signals used by `AppViewModel`.

## Current schema snapshot

- `AppDatabase` version: **19** (`app/src/main/java/com/sevengates/db/AppDatabase.kt`)
- Schema exports: `app/schemas/com.sevengates.db.AppDatabase/*.json`
- Migration registry: `AppDatabase.allMigrations()`

### Tables/entities in version 19

- Core training:
  - `sessions`, `strength_sets`, `day_logs`, `set_log_wal`
- Snack and engagement:
  - `movement_snacks`, `analytics_events`, `lesson_progress`
- Planning/profile:
  - `equipment_profiles`, `persona_profiles`
- Health/foundation:
  - `health_snapshots`, `balance_log`, `carry_log`, `sharpness`
- Microdose:
  - `microdose_readiness_checks`
  - `microdose_daily_recommendations`
  - `zone5_session_logs`

## Public interfaces and ownership

- Database entry point: `DatabaseProvider.get(context)`
- Room DB contract: `AppDatabase` DAO getters (`sessionDao`, `microdoseRecommendationDao`, etc.)
- Migration implementation: `app/src/main/java/com/sevengates/db/Migrations.kt`

`DatabaseProvider` registers the explicit `AppDatabase.allMigrations()` list and does not enable destructive migration fallback. It currently uses `allowMainThreadQueries()`, which keeps local/dev flows simple, but any new call sites should still prefer IO dispatchers for real app paths.

## Migration workflow (runbook)

When changing schema:

1. Update entities/DAOs in `app/src/main/java/com/sevengates/db/**`.
2. Bump `@Database(version = X)` in `AppDatabase.kt`.
3. Add explicit migration SQL in `Migrations.kt`.
4. Register the migration in `AppDatabase.allMigrations()`.
5. Run unit + migration tests:
   - `./gradlew testDebugUnitTest`
6. Commit updated Room schema JSON under `app/schemas/...`.

## Troubleshooting and known pitfalls

### 1) Startup crash during migration around `movement_snacks`

Recent hardening in `MIGRATION_3_4` checks table/column existence before `ALTER TABLE`. This protects against legacy/dev databases where `movement_snacks` shape differs.

If a regression appears here, inspect:

- `MIGRATION_3_4` guards (`hasTable`, `tableColumns`)
- `app/src/test/java/com/sevengates/db/MigrationTest.kt`

### 2) Legacy `set_log_wal` shape mismatch

`ensureSetLogWalTable()` rebuilds the table if columns do not match the expected schema. If WAL-related migration failures happen, verify this helper is still called from migrations 8->9 and 9->10.

Primary tests:

- `app/src/test/java/com/sevengates/db/SetLogWalMigrationTest.kt`

### 3) Microdose tables missing in migrated installs

Microdose persistence is introduced in migration 18->19. If installs upgraded from older DBs cannot read/write daily recommendations, validate:

- `MIGRATION_18_19` creation SQL
- `app/src/test/java/com/sevengates/db/Migration18To19MicrodoseAndZone5Test.kt`

### 4) Session rows fail around version 17->18

Migration 17->18 removes the session-level `perceivedExertion` column. SQLite cannot drop a column directly in the supported path here, so `migration17To18()` rebuilds `sessions` as `sessions_new`, copies `id`, `date`, `type`, and `durationMinutes`, drops the old table, and renames the replacement.

If upgraded installs crash or lose session history around this migration, inspect:

- `migration17To18()` and `removePerceivedExertionFromSessions()` in `Migrations.kt`
- `Session.kt`, which should only expose `id`, `date`, `type`, and `durationMinutes`
- The version 17 and 18 Room schema JSON files under `app/schemas/...`

Do not assume a destructive fallback is available in production app wiring; missing migrations should be fixed with explicit migration coverage.

### 5) Movement snack alarms appear "lost" after restart/reboot

This is not only a DB issue: alarms are recovered from DB state on startup and boot.

- App startup recovery: `MainActivity.ensureAlarmRecovery()`
- Boot recovery: `snacks/BootCompletedReceiver`
- Scheduler/recovery logic: `snacks/AlarmRecoveryManager`, `snacks/MovementSnackAlarmScheduler`

If alarms do not return, inspect the `movement_snacks` records first (`done/missed/dismissed` flags), then recovery code paths.

## Testing references

- General migration coverage: `MigrationTest.kt`, `AnalyticsEventMigrationTest.kt`, `PersonaProfileMigrationTest.kt`
- Session persistence and DAO contracts: `SessionPersistenceTest.kt`, `SessionDaoContractTest.kt`
- Microdose migration coverage: `Migration18To19MicrodoseAndZone5Test.kt`
- WAL migration coverage: `SetLogWalMigrationTest.kt`
