# Gates Module (`com.sevengates.gates`)

The gates module keeps the domain safe by deciding what the athlete is allowed to do. It translates readiness, ACWR, profile flags, and tendon health into weekly budgets and surface-level guidance.

## Responsibilities
- Compute weekly plyometric, max-speed, and VO₂ caps via `GateEngine.personalize`.
- Evaluate readiness vs. workload (`GateEngine.evaluate`) to unlock or suppress gates like VO₂ or Hypertrophy.
- Plan tendon/ligament exposures for the week (`TendonExposurePlanner`) based on ACWR, pain, and readiness signals.
- Maintain tendon program state transitions (`TendonHealthProgram`, `TendonExposureLibrary`).
- Provide user-mode toggles (`UserMode`, `PersonalizationContext`) that bias plans for Base vs. Athlete.

## Key Concepts
- **Budgets:** Rounded contact counts/minutes returned by `PersonalizationResult`. Always clamp progress to ≤15% week-over-week growth.
- **Flags:** `PersonalizationResult.flags` communicates safety constraints (e.g., `NO_STACK_L4_L5_MAXSPEED`, `BONE_DOSE_PRIORITY`).
- **Tendon Progression:** `TendonProgression` tracks phase (`ISOMETRICS`, `SLOW_ECCENTRICS`, `LOW_IMPACT_PLYOS`) and step index. Advancement requires green readiness, acceptable ACWR, and no high pain.
- **Context Inputs:** ACWR windows (28-day list), `UserProfile` settings (training age, injury flags, menopause/50+), readiness state, and deload targets.

## Testing Expectations
- Deterministic unit tests live under `app/src/test/java/com/sevengates/gates/`.
- Use fixture profiles and ACWR windows to assert rounding, progression caps, and tendon scheduling.
- Keep tests pure Kotlin—no Android dependencies. Inject clocks/counters explicitly.

## Integration Points
- Consumes domain calculators (e.g., `AcwrCalculator`) from `com.sevengates.domain`.
- Outputs feed planners in `recommendation/` and scheduling UIs in `ui/`.
- Tendon plans surface in Compose via `TendonExposurePlan` and associated flags.

## Future Work
- Expand gate evaluation beyond VO₂/Hypertrophy when additional data sources exist.
- Externalize tendon exposure templates to JSON (already supported via `TendonExposureLibrary.exportCatalog`).
- Introduce “injury watchlist” interactions with `health` module once sync/auth land.
