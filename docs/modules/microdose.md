# Microdose Today Loop (`com.sevengates.domain.microdose` + `AppViewModel`)

This module decides the day’s recommended session type from persisted readiness + training history, then routes Today into Zone 5 / Zone 2 / mobility / strength flows.

## Intent

- Keep daily recommendation decisions deterministic from persisted state + JSON rules config.
- Make recommendation reasoning explicit (`reasonKey`, `reasonText`, `configVersion`).
- Recompute safely when readiness/preferences/session history changes.

## Primary code paths

- Rules loading/parsing: `app/src/main/java/com/sevengates/data/microdose/MicrodoseRulesLoader.kt`
- Decision engine: `app/src/main/java/com/sevengates/domain/microdose/MicrodoseEngine.kt`
- Domain models/enums: `app/src/main/java/com/sevengates/domain/microdose/MicrodoseModels.kt`
- Today integration + routing: `app/src/main/java/com/sevengates/ui/AppViewModel.kt`
- Today cards (readiness/recommendation/rolling targets): `app/src/main/java/com/sevengates/ui/TodayScreen.kt`
- Session screens:
  - `app/src/main/java/com/sevengates/ui/Zone5SessionScreen.kt`
  - `app/src/main/java/com/sevengates/ui/Zone2SessionScreen.kt`
  - `app/src/main/java/com/sevengates/ui/MobilitySessionScreen.kt`

## Public interfaces

- `MicrodoseRulesLoader.loadFromAssets(context, assetPath)` / `parse(json)`
  - Loads `rules/mvp_rules_v2.json` into `MicrodoseRulesConfig`.
- `MicrodoseEngine.readinessStateFor(check): ReadinessState`
- `MicrodoseEngine.decide(input): MicrodoseDecision`
- `AppViewModel.onMicrodoseReadinessSubmitted(...)`
  - Upserts readiness for today and forces recommendation recompute.
- `AppViewModel.startSession(...)`
  - Routes to Zone 5 / Zone 2 / mobility / strength based on stored recommendation.

## End-to-end workflow

1. User submits Today readiness (`painLevel`, optional `painRegion`, `energy`) in `MicrodoseReadinessCard`.
2. `AppViewModel.onMicrodoseReadinessSubmitted` upserts `microdose_readiness_checks`.
3. `ensureTodayMicrodoseRecommendation(...)` builds `MicrodoseDecisionInput` from:
   - readiness check,
   - rolling done counts from `SessionDao.findSince(...)`,
   - targets from training-age config,
   - pause/symptom flags and same-day strength/primer markers.
4. `MicrodoseEngine.decide(...)` returns session type + explainability text.
5. Recommendation is persisted to `microdose_daily_recommendations`.
6. `startSession()` reads today’s recommendation and routes:
   - `ZONE5` -> `AppRoute.Zone5Session`
   - `ZONE2` / `ZONE2_OR_MOBILITY` -> `AppRoute.Zone2Session`
   - `MOBILITY_RECOVERY` / `REST` -> `AppRoute.MobilitySession`
   - `STRENGTH_*` -> strength draft flow (with power-primer checks)
7. Completing Zone 2 / mobility / Zone 5 sessions inserts `sessions` rows and forces recommendation recompute.

## Config contract and constraints

- Config file: `app/src/main/assets/rules/mvp_rules_v2.json`
- Current config version: `"app_version": "mvp_rules_v2"`
- Recommendation caching rule:
  - Existing recommendation is reused when `configVersion == appVersion`.
  - If config behavior changes, bump `app_version` so persisted recommendations recompute.

### Current defaults in config (example)

- Weekly targets (`intermediate`): Strength 3, Zone 2 = 2, Mobility = 1
- Zone 5 defaults (`intermediate`): 1, capped by `zone5_max_per_week` (2)
- Zone 5 eligibility includes:
  - readiness must be GREEN,
  - minimum total Zone 2 sessions completed = 6,
  - blocked pain regions list,
  - spacing/cap rules (`max_sessions_per_rolling_7d`, `min_hours_between_zone5`).

### Important implementation constraints

- Spacing is epoch-day based: hour spacing is rounded up to full days.
  - Example: 36h minimum strength spacing becomes 2 day spacing.
- Zone 5 rolling cap check uses the last 7 days (`dateEpochDay - 6`), independent of configurable rolling target window.
- Parser/enum fallbacks are defensive:
  - unknown readiness -> `YELLOW`,
  - unknown training age -> `INTERMEDIATE`,
  - unknown session type label parse -> `MOBILITY_RECOVERY`.

## Persistence and ownership

- `microdose_readiness_checks`
  - Daily readiness input (`painLevel`, `painRegion`, `energy`, timestamps).
- `microdose_daily_recommendations`
  - Daily decision (`sessionType`, `reasonKey`, `reasonText`, `configVersion`).
- `zone5_session_logs`
  - Zone 5 session metadata tied to `sessions` row by foreign key.
- Session history source of truth for counts/spacing:
  - `sessions` table via `SessionDao`.

## Troubleshooting runbook

### "Today recommendation card is missing"

- Expected when no readiness is saved for today (`ensureTodayMicrodoseRecommendation` exits early).
- Save readiness first; recommendation is then persisted and rendered.

### "I changed rules JSON but recommendation did not change"

- Confirm `app_version` changed in JSON; otherwise cached recommendation is reused.
- Or trigger a forced recompute path (readiness submit, session completion, profile refresh paths with force flag).

### "Zone 5 is never recommended"

Check these blockers in order:

1. readiness must evaluate to GREEN,
2. `zone2SessionsCompletedTotal >= min_zone2_sessions_completed`,
3. not paused (`zone5PausedUntilEpochDay`),
4. no recent symptom flags,
5. pain region not in blocked list,
6. rolling cap + spacing checks pass,
7. no same-day stacking blocker (strength or plyometrics primer).

### "Start session opened strength despite no recommendation"

- Current fallback behavior: if no persisted recommendation exists, `startSession()` defaults to `STRENGTH_PLANNED`.

## Known gaps to account for before extending

- `Zone5Eligibility.blockedIfRecentSymptomFlagsAny` values are parsed from config, but engine currently applies a single aggregate boolean (`symptomFlagsAny`) instead of per-flag matching.
- `microdoseTrainingAgeFlow` is observed by `AppViewModel`, but there is currently no in-app UI writer calling `PreferencesRepository.setMicrodoseTrainingAge(...)`.

## Test coverage references

- Domain decision/readiness coverage:
  - `app/src/test/java/com/sevengates/domain/microdose/MicrodoseSessionSelectionTest.kt`
  - `app/src/test/java/com/sevengates/domain/microdose/MicrodoseReadinessStateTest.kt`
  - `app/src/test/java/com/sevengates/domain/microdose/MicrodoseConfigParsingTest.kt`
- Persistence migration coverage:
  - `app/src/test/java/com/sevengates/db/Migration18To19MicrodoseAndZone5Test.kt`
- Today integration/routing coverage:
  - `app/src/test/java/com/sevengates/ui/AppViewModelTest.kt`
