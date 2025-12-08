# Data Layer Agent Guide

## Package Identity
- Data-layer models/services (baseline assessments, goals, preferences, equipment, foundations). Bridges repositories and domain without UI concerns.

## Setup & Run
- Lint/analysis: `./gradlew ktlintCheck detekt`
- Unit/Robolectric: `./gradlew testDebugUnitTest`
- Coverage gate: `./gradlew jacocoTestCoverageVerification`

## Patterns & Conventions
- Keep models immutable and focused: e.g., `BaselineAssessment.kt`, `DecathlonGoal.kt`, `FoundationDrill.kt`, `EquipmentInventory.kt`.
- Selection/services stay deterministic: `FoundationDrillSelector.kt`, `FoundationProgressService.kt` should avoid side effects.
- Preferences/config flows through `PreferencesRepository.kt`; keep I/O out of domain and UI.
- Map data models to domain types explicitly; avoid leaking persistence/network DTOs.

## Touch Points / Key Files
- Models: `BaselineAssessment.kt`, `DecathlonGoal.kt`, `FoundationDrill.kt`, `EquipmentInventory.kt`, `PersonalDetails.kt`
- Services/helpers: `FoundationDrillSelector.kt`, `FoundationProgressService.kt`
- Config/preferences: `PreferencesRepository.kt`

## JIT Index Hints
- Find data models: `rg -n "data class" app/src/main/java/com/sevengates/data`
- Find selectors/services: `rg -n "(Selector|Service)" app/src/main/java/com/sevengates/data`
- Find preferences: `rg -n "PreferencesRepository" app/src/main/java/com/sevengates/data`

## Common Gotchas
- Keep this layer Android-free unless strictly necessary; push platform concerns to repository or integration layers.
- Avoid embedding UI logic; keep it pure data/model transformations.
- Add/update tests when changing selectors/services to keep deterministic behaviour.

## Pre-PR Checks (data scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest jacocoTestCoverageVerification`
