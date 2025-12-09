# Domain Layer Agent Guide

## Package Identity
- Pure Kotlin domain layer: calculators, policies, and contracts (repositories) with no Android framework dependencies.
- Goal: deterministic, side-effect-free logic usable across platforms.

## Setup & Run
- Unit/Robolectric (covers domain): `./gradlew testDebugUnitTest`
- Coverage gate: `./gradlew jacocoTestCoverageVerification`
- Lint/analysis: `./gradlew ktlintCheck detekt`

## Patterns & Conventions
- Keep domain Android-free: only Kotlin/JVM stdlib; inject boundaries via interfaces (e.g., `ReadinessRepository.kt`).
- Deterministic calculators/policies: see `AcwrCalculator.kt`, `WeeklyWorkload.kt`, `DeloadCadencePolicy.kt`, `PersonaClassification.kt`.
- Utilities stay stateless: `StreakUtils.kt` is a reference for pure helpers.
- Inputs/outputs are data classes or simple value types; avoid passing contexts or platform types.
- Tests must pin behaviour with fixtures or explicit values: see `app/src/test/java/com/sevengates/domain/*Test.kt`.

## Touch Points / Key Files
- Calculators/policies: `AcwrCalculator.kt`, `WeeklyWorkload.kt`, `DeloadCadencePolicy.kt`
- Classification/logic: `PersonaClassification.kt`, `StreakUtils.kt`
- Contracts: `ReadinessRepository.kt`
- Tests: `app/src/test/java/com/sevengates/domain/AcwrCalculatorTest.kt`, `WeeklyWorkloadTest.kt`, `PersonaClassificationTest.kt`, `StreakUtilsTest.kt`

## JIT Index Hints
- Find calculators/policies: `rg -n "(Calculator|Policy)" app/src/main/java/com/sevengates/domain`
- Find domain tests: `rg -n "Test" app/src/test/java/com/sevengates/domain`
- Search contracts: `rg -n "Repository" app/src/main/java/com/sevengates/domain`

## Common Gotchas
- Do not import Android/Compose/Room in domain files.
- Keep randomness/time injected for determinism; avoid `System.currentTimeMillis()` directly.
- Update/add tests when adjusting formulas or policies to keep coverage gate passing.

## Pre-PR Checks (domain scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest jacocoTestCoverageVerification`
