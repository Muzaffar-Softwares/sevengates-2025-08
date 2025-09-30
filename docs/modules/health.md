# Health Module (`com.sevengates.health`)

The health module ingests and interprets physiological signals. Everything here is pure Kotlin so it can run in unit tests without Android dependencies.

## Responsibilities
- Abstract data ingestion behind `HealthConnectAdapter` so production can plug in Health Connect or custom providers.
- Track tendon/pain regressions and generate regression rules (`PainWatchlist`, `RegressionRules`).
- Compute trends for steps, resting heart rate, grip strength, and field tests (`StepsTrendCalculator`, `RestingHrTrendCalculator`, `GripStrengthTrendCalculator`, `FieldTestsScheduler`).
- Provide BLE heart rate stubs for workouts (`BleHeartRateProvider`).

## Key Types
- `HealthConnectAdapter`/`StubHealthConnectAdapter`: asynchronous interface for RHR, sleep, and steps.
- `StepsTrendCalculator`: compares last-week totals vs. prior 3-week baseline, returning `UP`, `DOWN`, or `FLAT`.
- `RestingHrTrendCalculator`: computes a 7-day moving average vs. baseline to flag wins (≤ −5%) or fatigue (≥ +5%).
- `FieldTestsScheduler`: schedules monthly re-tests with deterministic rollover.
- `PainWatchlist`: enforces automatic regressions (plyos → isometrics, VO₂ → Zone 2) when pain flags trip.

## Interactions
- Feeds gate personalization (`TendonExposurePlanner`) with readiness and pain inputs.
- Future sync will serialize health snapshots for cloud storage (see `docs/modules/sync.md`).
- UI layer consumes these outputs to render trends and safety warnings.

## Testing Guidance
- All calculators use fixtures in `app/tests/fixtures/health/**`; keep tests deterministic.
- Inject `Clock`/`LocalDate` providers when adding time-based logic.
- Add domain-level tests in `app/src/test/java/com/sevengates/health/` for any new metric or regression rule.

## Follow-ups
- Add hydration/sleep quality inputs once instrumentation is ready.
- Wire BLE heart rate provider into workouts after MVP.
- Document JSON format for exporting health history as part of data portability.
