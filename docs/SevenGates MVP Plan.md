## Microdose Engine + Today Loop (Config-Driven) With Zone 5 (VO₂ Microdose)

### Summary
Implement the microdosed “Today” loop as the primary daily experience, driven entirely by a JSON rules config and persisted logs. This version includes the new **Zone 5 (VO₂ microdose)** session type end-to-end: eligibility + caps + spacing + Today recommendation + a dedicated Zone 5 session screen with interval timer and completion logging.

---

## Decisions Locked In
- Config is source of truth: `app/src/main/assets/rules/mvp_rules_v2.json` (bump `app_version` so stored recommendations recompute).
- Determinism: engine output is fully determined by persisted logs + config + stored preferences.
- Persistence: new Room tables for readiness + daily recommendation (no `day_logs` overloading).
- Zone 5 completion tracking: add `SessionType.ZONE5` and persist a `sessions` row for Zone 5; store details (modality/template/effort/pain) in a dedicated table.
- Symptom flags: stored in DataStore booleans (default `false`), no UI toggles in this slice.
- Spacing approximation: enforce 48h rules using epoch-day spacing (`todayEpochDay - lastEpochDay >= 2`) until sessions include timestamps.

---

## Config Changes (Zone 5 Patch Applied)
Create/ship a single config file that already includes your Zone 5 additions:
- **Weekly targets:** `weekly_targets.zone5_defaults`, `weekly_targets.zone5_max_per_week`
- **Patterns:** `patterns.zone5` with `default_modality_priority` and `templates`
- **New top-level:** `zone5` eligibility/caps/stacking/yellow_red_handling
- **Session selection:** GREEN branch includes `ZONE5` between Strength and Zone 2, with helper booleans.
- **Explainability:** add `green_zone5_needed` template

Also add a test fixture copy:
- `app/tests/fixtures/microdose/mvp_rules_v2.json`

---

## New/Updated Types & Modules

### Domain (pure Kotlin): `app/src/main/java/com/sevengates/domain/microdose/`
Add:
- `MicrodoseRulesConfig` (subset + Zone 5 fields required for this PR)
- Enums:
  - `PainLevel` = `NONE|MILD|SIGNIFICANT`
  - `PainRegion` = config regions
  - `EnergyLevel` = `LOW|OK|HIGH`
  - `ReadinessState` = `GREEN|YELLOW|RED`
  - `MicrodoseSessionType` adds `ZONE5`
  - `EffortBucket` = `EASY|HARD|GRIND`
- `MicrodoseDecisionInput` extended with:
  - rolling 7d done counts: strength/zone2/mobility/zone5
  - all-time `zone2SessionsCompletedTotal` (for Zone 5 eligibility)
  - `lastZone5EpochDay` (nullable)
  - `symptomFlagsAny` (boolean)
  - `zone5PausedUntilEpochDay` (nullable)
- `MicrodoseDecision` includes `sessionType`, `reasonKey`, `reasonText`, `configVersion`

Engine updates:
- Readiness state exactly per config rules.
- `zone5_needed = zone5Done7d < zone5Target7d`
- `zone5_eligible = readiness GREEN && zone2Total >= min_zone2_sessions_completed && !symptomFlagsAny && painRegion !in blocked && pauseUntil not active`
- `zone5_spacing_ok = lastZone5EpochDay == null || today-last >= 2`
- GREEN decision order:
  1) Strength planned (if needed + spacing ok)
  2) Zone 5 (if needed + eligible + spacing ok + not stacking blocked)
  3) Zone 2 (if needed)
  4) Mobility/Recovery

### Config parsing (Android/data layer, not domain)
Add a loader that reads the assets JSON and parses into `MicrodoseRulesConfig`, located in something like:
- `app/src/main/java/com/sevengates/data/microdose/MicrodoseRulesLoader.kt`

---

## Persistence (Room)
### 1) New entities/tables
Add to `app/src/main/java/com/sevengates/db/`:

1. `MicrodoseReadinessCheckEntity` → `microdose_readiness_checks`
- `dateEpochDay` PK
- `painLevel`, `painRegion?`, `energy`
- `createdAtEpochMillis`, `updatedAtEpochMillis`

2. `MicrodoseDailyRecommendationEntity` → `microdose_daily_recommendations`
- `dateEpochDay` PK
- `readinessState`, `sessionType`
- `reasonKey`, `reasonText`, `configVersion`
- `computedAtEpochMillis`
- `userOverrideSessionType` nullable (reserved)

3. `Zone5SessionLogEntity` → `zone5_session_logs`
- `sessionId` PK + FK to `sessions(id)`
- `templateId`, `modality`
- `effortBucket?`, `painLevel`, `painRegion?`
- `createdAtEpochMillis`, `updatedAtEpochMillis`

### 2) DAOs
Add:
- `MicrodoseReadinessDao`: `upsert`, `getByDate`
- `MicrodoseRecommendationDao`: `upsert`, `getByDate`
- `Zone5SessionLogDao`: `insert`, `getBySessionId`

Extend `SessionDao` with non-migrating query helpers:
- `countByType(type: SessionType): Int` (for Zone 2 base; counts `SessionType.CARDIO`)
- `latestSessionDateEpochDayByType(type: SessionType): Long?`
- reuse `findSince` for rolling-window counts

### 3) AppDatabase + migration
- Bump `AppDatabase` `version = 19`
- Add new entities and DAO getters
- Add `MIGRATION_18_19` creating the 3 new tables + indexes
- Export Room schema to `app/schemas/.../19.json` as part of implementation

### 4) SessionType
Update `app/src/main/java/com/sevengates/db/Session.kt`:
- Add `ZONE5` to `SessionType` enum (keep existing values; do not rename `CARDIO`)

---

## DataStore (PreferencesRepository)
Extend `app/src/main/java/com/sevengates/data/PreferencesRepository.kt`:
- `KEY_MICRODOSE_TRAINING_AGE` with default `"intermediate"`
- Symptom flags (default false):
  - `KEY_SYMPTOM_CHEST_PAIN`
  - `KEY_SYMPTOM_FAINTING`
  - `KEY_SYMPTOM_NEW_SEVERE_BREATHLESSNESS`
- `KEY_ZONE5_PAUSED_UNTIL_EPOCH_DAY` (nullable)
- Expose flows and setters used by the engine/UI:
  - `microdoseTrainingAgeFlow`
  - `symptomFlagsAnyFlow`
  - `zone5PausedUntilEpochDayFlow`
  - setters for each (UI not wired in this slice)

---

## UI + Navigation
### Routes/state
Update `app/src/main/java/com/sevengates/ui/AppUiModels.kt`:
- Add `AppRoute.Zone5Session`
- Add a `Zone5SessionUiState` held in `AppUiState` (or reuse an existing session-state slot)

### Today updates
Update `app/src/main/java/com/sevengates/ui/TodayScreen.kt` + `app/src/main/java/com/sevengates/ui/TodayComponents.kt`:
- Add readiness capture card:
  - Pain chips `none/mild/significant`
  - If mild/significant: pain region chips
  - Energy chips `low/ok/high`
  - Save button calls `onMicrodoseReadinessSubmitted`
  - `testTag`: `Today-MicrodoseReadinessCard`
- If no readiness stored for today: hide/disable recommendation content.
- If readiness exists: show Today recommendation card:
  - session type label (Strength planned / Strength modified / Zone2 / Zone5 / Mobility)
  - duration estimate (Zone5 derived from template total time; others use midpoints)
  - reason text (`reasonText`)
  - `testTag`: `Today-MicrodoseRecommendationCard`
- Replace the current week summary with rolling 7-day targets card:
  - Strength / Zone2 / Mobility / Zone5 done vs target
  - `testTag`: `Today-RollingTargetsCard`

### Start Session behavior
Update `app/src/main/java/com/sevengates/ui/AppViewModel.kt`:
- On profile emission/buildTodayState:
  - load today readiness + recommendation; compute and persist recommendation when missing or config version changed
  - compute rolling 7d done counts via `SessionDao.findSince(today-6)`
  - compute targets (training age from DataStore)
- `onMicrodoseReadinessSubmitted(...)`:
  - persist readiness
  - compute+persist recommendation
  - refresh Today UI
- `startSession`:
  - if today recommendation is `ZONE5`, route to `AppRoute.Zone5Session` and initialize `Zone5SessionUiState` using the config template + default modality priority
  - otherwise proceed with current strength log flow

### Zone 5 screen
Add `app/src/main/java/com/sevengates/ui/Zone5SessionScreen.kt`:
- Modality selection (chips ordered by `default_modality_priority`)
- Interval timer (start/pause; shows hard/easy phases and reps remaining; uses coroutine ticking)
- Effort bucket chips (optional)
- Pain chips (none/mild/significant + region if mild/significant)
- Completion button:
  - insert `Session(date=today, type=ZONE5, durationMinutes=derived)`
  - insert `Zone5SessionLogEntity` with template/modality/effort/pain
  - if pain is significant, set `zone5PausedUntilEpochDay = today+7` (engine will hard-block)
  - route to `SessionSummary` (reuse existing summary UI)

Update `app/src/main/java/com/sevengates/MainActivity.kt` `renderAppState` to handle `AppRoute.Zone5Session`.

---

## Tests

### Domain tests (JVM): `app/src/test/java/com/sevengates/domain/microdose/`
- `MicrodoseConfigParsingTest`: loads fixture, asserts Zone5 blocks/targets/templates parse.
- `MicrodoseReadinessStateTest`: none/low/mild/significant rules.
- `MicrodoseSessionSelectionTest` additions:
  - GREEN + zone5_needed + eligible + spacing ok ⇒ `ZONE5` + `green_zone5_needed`
  - zone5 blocked if zone2Total < 6
  - zone5 blocked if symptomFlagsAny
  - zone5 blocked if pauseUntil active
  - zone5 blocked if spacing violated

### Migration test: `app/src/test/java/com/sevengates/db/`
- Add `Migration18To19MicrodoseAndZone5Test`:
  - runs migration
  - asserts new tables exist
  - inserts/reads one readiness row, one recommendation row, one zone5 log row (with a linked session)

### UI/ViewModel tests
- Update `app/src/test/java/com/sevengates/ui/TodayScreenTest.kt` (and any dependent tests) to assert:
  - before readiness: readiness card visible, recommendation hidden
  - after readiness submit: recommendation visible and shows reasonText
- Add a focused view-model test (or extend existing) to assert:
  - when recommendation is ZONE5, `startSession()` routes to `AppRoute.Zone5Session`

---

## Implementation Breakdown (3 PRs)
1. **PR A (Config + Domain + Tests):**
   - add assets JSON + fixture
   - add domain microdose engine + config model
   - add loader/parser in data layer
   - add domain unit tests (including Zone5)

2. **PR B (DB + Preferences + Tests):**
   - add Room entities/DAOs + migration 18→19 + schema export
   - extend `SessionType` with `ZONE5` + `SessionDao` helpers
   - add DataStore keys/flows for microdose training age + symptom flags + zone5 pause
   - add migration test

3. **PR C (Wiring + Today + Zone 5 UI + Tests):**
   - inject config into `AppViewModel` via `MainActivity`/factory
   - update `AppViewModel` to compute/persist recommendation and drive Today UI
   - add Zone 5 screen + new route + completion persistence
   - update/extend UI tests + view-model routing test
   - update `CHANGELOG.md` “Unreleased”

---

## Assumptions
- `min_zone2_sessions_completed` is interpreted as **all-time count** of `SessionType.CARDIO` sessions in the DB.
- Yellow/Red handling for Zone 5 is enforced by the selection logic (Zone 5 never recommended unless Green).
- Plyometrics primer stacking is deferred until primer logging exists; stacking prevention is fully enforced for Strength planned vs Zone 5.

