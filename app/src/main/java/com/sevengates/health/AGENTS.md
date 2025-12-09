# Health Integration Agent Guide

## Package Identity
- Health integrations and calculators (Health Connect adapters, trends, field tests, BLE HR) that feed domain/repository layers.
- Includes sensor adapters, trend calculators, and schedulers.

## Setup & Run
- Lint/analysis: `./gradlew ktlintCheck detekt`
- Unit/Robolectric: `./gradlew testDebugUnitTest`
- Instrumentation when platform/permissions change: `./gradlew connectedDebugAndroidTest`

## Patterns & Conventions
- Keep adapters isolated: see `HealthConnectAdapter.kt`, `BleHeartRateProvider.kt`, `HealthIntegration.kt` for platform boundaries.
- Calculators should be deterministic: `RestingHrTrendCalculator.kt`, `StepsTrendCalculator.kt`, `GripStrengthTrendCalculator.kt`, `FieldTestCalculator.kt`, `RegressionRules.kt`.
- Scheduling/tests: `FieldTestsScheduler.kt` shows scheduling; prefer injected clocks/timers.
- Watchlists and rules: `PainWatchlist.kt` should avoid UI concerns and expose clear thresholds.
- Handle permissions and fallback paths; avoid crashing on missing data sources.

## Touch Points / Key Files
- Adapters/integration: `HealthConnectAdapter.kt`, `HealthIntegration.kt`, `BleHeartRateProvider.kt`
- Calculators/rules: `RestingHrTrendCalculator.kt`, `StepsTrendCalculator.kt`, `GripStrengthTrendCalculator.kt`, `FieldTestCalculator.kt`, `RegressionRules.kt`
- Scheduling: `FieldTestsScheduler.kt`
- Watchlists: `PainWatchlist.kt`

## JIT Index Hints
- Find adapters: `rg -n "Adapter|Provider|Integration" app/src/main/java/com/sevengates/health`
- Find calculators: `rg -n "Calculator" app/src/main/java/com/sevengates/health`
- Find trend logic: `rg -n "Trend" app/src/main/java/com/sevengates/health`

## Common Gotchas
- Handle sensor/permission failures gracefully; provide fallbacks.
- Keep calculators platform-light; avoid blocking or long-running work on the main thread.
- Add tests for new rules/calculators to keep deterministic behaviour.

## Pre-PR Checks (health scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest` (add `connectedDebugAndroidTest` when changing platform/permissions flows)
