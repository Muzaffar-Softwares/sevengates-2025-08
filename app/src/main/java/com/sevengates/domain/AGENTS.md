# Domain Package AGENT Guide

## Package Identity
- Pure Kotlin business rules for readiness, progression, logging, and classification; no Android dependencies.
- Includes progression heuristics (`progression/`), readiness and streak utilities, and logger helpers.

## Setup & Run
- Unit tests only: `./gradlew :app:testDebugUnitTest --tests "com.sevengates.domain.*"`
- Coverage gate applies here (≥70%); verify with `./gradlew :app:jacocoTestCoverageVerification`.

## Patterns & Conventions
- Keep functions deterministic and side-effect free; inject inputs instead of reading system state.
- Use data classes for inputs/results (see `progression/DoubleProgressionRuleset.kt`, `logger/SetLogHistoryEntry.kt`).
- Handle invalid inputs defensively (e.g., `AcwrCalculator.compute` returns 0.0 for bad data) and document expectations.
- Centralize thresholds/constants in companion objects; avoid magic numbers in call sites.
- Prefer `Result`/sealed enums for outcomes (e.g., `ProgressionDelta`, `ReadinessGate`) rather than nullable flags.
- Tests should cover edge cases and readability—see `app/src/test/java/com/sevengates/domain/progression/DoubleProgressionRulesetTest.kt` and `app/src/test/java/com/sevengates/domain/WeeklyWorkloadTest.kt` (if adding new tests, colocate in matching package).

## Touch Points / Key Files
- Progression logic: `progression/DoubleProgressionRuleset.kt`, `progression/DeloadHeuristic.kt`, `progression/ReadinessGate` enums and signals.
- Readiness & workloads: `ReadinessRepository.kt`, `AcwrCalculator.kt`, `WeeklyWorkload.kt`, `DeloadCadencePolicy.kt`.
- Logging utilities: `logger/SetAdviceCalculator.kt`, `logger/SetLogHistoryEntry.kt`, `logger/SetAdvice.kt`.
- Personas/classification: `PersonaClassification.kt`, `StreakUtils.kt`.

## JIT Index Hints
- Search for progression enums: `rg -n "ProgressionDelta" app/src/main/java/com/sevengates/domain`
- Locate readiness helpers: `rg -n "Readiness" app/src/main/java/com/sevengates/domain`
- Find logger calculations: `rg -n "SetAdvice" app/src/main/java/com/sevengates/domain/logger`
- Tests: `find app/src/test/java/com/sevengates/domain -name "*Test.kt"`

## Common Gotchas
- Do not import Android/Compose types; keep domain portable for JVM tests.
- When adding new thresholds/policies, extend migration/documentation in matching tests to satisfy coverage gates.

## Pre-PR Checks
`./gradlew :app:testDebugUnitTest --tests "com.sevengates.domain.*" :app:jacocoTestCoverageVerification :app:ktlintCheck` for domain changes.
