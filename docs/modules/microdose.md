# Microdose Today Loop (`com.sevengates.domain.microdose` + Today UI)

This module turns the daily readiness check, recent training logs, user preferences, and `mvp_rules_v2.json` into the Today recommendation shown to the user.

## Intent

- Keep daily recommendations deterministic from persisted inputs plus rules config.
- Persist the readiness check separately from the derived recommendation so Today can reload without recomputing unless inputs or config change.
- Route Zone 2, Zone 5, mobility, planned strength, and modified strength into the correct session flow from a single Today CTA.

## Primary code paths

- Rules asset: `app/src/main/assets/rules/mvp_rules_v2.json`
- Rules loader: `app/src/main/java/com/sevengates/data/microdose/MicrodoseRulesLoader.kt`
- Pure decision engine: `app/src/main/java/com/sevengates/domain/microdose/MicrodoseEngine.kt`
- Domain models/config: `MicrodoseModels.kt`, `MicrodoseRulesConfig.kt`
- Today integration: `app/src/main/java/com/sevengates/ui/AppViewModel.kt`
  - `onMicrodoseReadinessSubmitted`
  - `ensureTodayMicrodoseRecommendation`
  - `buildMicrodoseDecisionInput`
  - `startSession`
- Persistence:
  - `microdose_readiness_checks`
  - `microdose_daily_recommendations`
  - `zone5_session_logs`

## Data and config contract

### Readiness input

The readiness card captures:

- `PainLevel`: `NONE`, `MILD`, `SIGNIFICANT`
- Optional `PainRegion`
- `EnergyLevel`: `LOW`, `OK`, `HIGH`

`AppViewModel.onMicrodoseReadinessSubmitted(...)` upserts one row per `dateEpochDay` in `microdose_readiness_checks`, preserving the original `createdAtEpochMillis` and updating `updatedAtEpochMillis`.

### Recommendation cache

`microdose_daily_recommendations` stores:

- derived readiness state
- session type
- reason key/text
- `configVersion`
- compute timestamp
- optional user override

Today reuses an existing recommendation only when:

1. `forceRecompute` is false, and
2. the stored `configVersion` equals `microdoseRulesConfig.appVersion`.

If recommendation behavior changes in `mvp_rules_v2.json`, bump `app_version`; otherwise existing rows for the day can keep the previous decision.

### Preference inputs

`PreferencesRepository` exposes DataStore-backed flows for:

- microdose training age
- aggregate symptom flags
- Zone 5 pause-until epoch day

`AppViewModel.observeMicrodosePreferences()` refreshes Today and force-recomputes the recommendation when these values change. Current source observes training age and uses it for rolling targets/Zone 5 templates, but no app UI callback calls `setMicrodoseTrainingAge(...)` yet, so the default remains `INTERMEDIATE` unless another path writes it.

## Decision flow

`MicrodoseEngine.decide(...)` first maps readiness:

- `SIGNIFICANT` pain -> `RED`
- `MILD` pain or `LOW` energy -> `YELLOW`
- otherwise -> `GREEN`

Then it chooses a session:

1. `RED` -> `MOBILITY_RECOVERY`
2. `YELLOW`
   - strength target still needed and spacing allows -> `STRENGTH_MODIFIED`
   - otherwise -> `ZONE2_OR_MOBILITY`
3. `GREEN`
   - strength target still needed and spacing allows -> `STRENGTH_PLANNED`
   - else Zone 5 is considered
   - else Zone 2 target still needed -> `ZONE2`
   - else -> `MOBILITY_RECOVERY`

Spacing uses `epochDay` precision. Configured hour spacing is rounded up to whole-day spacing before comparison.

## Zone 5 constraints

Zone 5 can be selected only when all of these are true:

- Zone 5 is enabled in config.
- Rolling Zone 5 target is not met.
- Rolling 7-day Zone 5 cap is not exceeded.
- Readiness matches the configured required state (`GREEN` in the MVP config).
- No aggregate symptom flag is set.
- User is not paused through `zone5PausedUntilEpochDay`.
- Pain region is not one of the configured blocked regions.
- User has at least the configured lifetime Zone 2 session count.
- Last Zone 5 session satisfies the configured spacing.
- Same-day stacking blockers do not apply.

Current Today integration maps same-day `SessionType.OTHER` to the plyometrics-primer stacking input. Be careful when adding non-plyometric `OTHER` sessions, because they can block Zone 5 while `PLYOMETRICS_PRIMER` remains in `zone5.stacking_blocks.block_if_same_day_has`.

When a Zone 5 session is completed, `completeZone5Session(...)` writes:

- a generic `sessions` row with `SessionType.ZONE5`
- a `zone5_session_logs` row with template, modality, effort bucket, and post-session pain data

If the user reports significant pain after Zone 5, the ViewModel pauses Zone 5 for seven epoch days.

## Today routing

`startSession(...)` reads today's stored recommendation:

- `ZONE5` -> `AppRoute.Zone5Session`
- `ZONE2` or `ZONE2_OR_MOBILITY` -> Zone 2 session state
- `MOBILITY_RECOVERY` or `REST` -> mobility session state
- `STRENGTH_PLANNED` or `STRENGTH_MODIFIED` -> strength session draft

Completing Zone 2, mobility, or Zone 5 sessions force-recomputes today's recommendation so rolling counts are reflected immediately.

## Troubleshooting runbook

### "Rules changed but Today still shows the old recommendation"

- Confirm `app_version` changed in `mvp_rules_v2.json`.
- Confirm the app loaded the new asset through `MicrodoseRulesLoader.loadFromAssets(...)`.
- If testing same-day behavior, force recompute through readiness submission, preference changes, or session completion.

### "Zone 5 is never recommended"

Check the blockers in this order:

1. training age targets (`beginner` has Zone 5 target `0` in the MVP config)
2. total Zone 2 sessions completed (`min_zone2_sessions_completed`)
3. rolling 7-day Zone 5 cap
4. last Zone 5 spacing
5. symptom flags and pause-until date
6. blocked pain regions
7. same-day strength or `OTHER` session stacking

### "Config typo did not crash"

`MicrodoseRulesLoader` has safe fallbacks for unknown training age, readiness state, and pain region strings. This protects runtime loading, but it can hide config mistakes. Add or update parsing/selection tests for any new config shape.

## Tests to update when changing this module

- Config parsing: `app/src/test/java/com/sevengates/domain/microdose/MicrodoseConfigParsingTest.kt`
- Readiness mapping: `app/src/test/java/com/sevengates/domain/microdose/MicrodoseReadinessStateTest.kt`
- Session selection and Zone 5 gates: `app/src/test/java/com/sevengates/domain/microdose/MicrodoseSessionSelectionTest.kt`
- Today/ViewModel integration: `app/src/test/java/com/sevengates/ui/AppViewModelTest.kt`
- Room migration/persistence: `app/src/test/java/com/sevengates/db/Migration18To19MicrodoseAndZone5Test.kt`
