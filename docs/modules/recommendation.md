# Recommendation Module (`com.sevengates.recommendation` + `com.sevengates.exercise`)

This module produces deterministic session recommendations and converts them into executable strength-session drafts in the UI layer.

## Intent

- Keep recommendation output reproducible from explicit inputs (`RecommendationContext`, profile, equipment).
- Centralize canonical exercise definitions/templates in `ExerciseCatalog`.
- Keep equipment-aware swaps predictable and testable.

## Primary code paths

- Recommendation engine: `app/src/main/java/com/sevengates/recommendation/RecommendationService.kt`
- Canonical exercise catalog: `app/src/main/java/com/sevengates/exercise/ExerciseCatalog.kt`
- Equipment mapping helpers: `app/src/main/java/com/sevengates/ui/EquipmentSelection.kt`
- Session draft integration: `app/src/main/java/com/sevengates/ui/AppViewModel.kt` (`buildSessionDraft`, `parseRecommendedExercises`)
- Preview template bootstrap: `app/src/main/java/com/sevengates/ui/AppViewModel.kt` (`strengthTemplate` from `ExerciseCatalog.previewStrengthRecipes()`)
- Swap filter summaries: `app/src/main/java/com/sevengates/repository/SwapFilterCalculator.kt`

## Public interfaces

- `RecommendationService.suggest(context, equipment): Recommendation`
  - Chooses `VO2`, `HYPERTROPHY`, or `STRENGTH`.
  - Returns gate flags plus exercise lines.
- `RecommendationService.speedBlocksFor(mode): List<String>`
  - Returns deterministic speed block text for `LONGEVITY_BASE` vs `ATHLETE`.
- `RecommendationService.recommendWeek(profile, mode): WeeklyPlan`
  - Deterministic weekly planning, including explicit no-gear mode behavior.
- `ExerciseCatalog`
  - Canonical exercise definitions (`id`, `requiredEquipment`, `swapFilterIds`).
  - Canonical recommendation templates for strength/hypertrophy.
  - Canonical preview recipes for strength logging flows.

## How recommendation selection works

1. `GateEngine.evaluate(acwrWindow28)` determines unlocked gates.
2. `GateEngine.personalize(PersonalizationContext(profile))` provides budgets and safety flags.
3. Session kind priority:
   - VO2 unlocked -> VO2 template
   - else Hypertrophy unlocked -> hypertrophy template
   - else -> strength template
4. For strength/hypertrophy, templates are passed through equipment mapping (`mapByEquipment`).

## Equipment mapping and constraints

Current `EquipmentConfig` is intentionally small:

- `hasBarbell`
- `hasDumbbells`
- `hasPulldownOrPullup`

Current substitutions are keyword-based:

- No barbell + contains `Squat` -> `Air Squat 4x20`
- No dumbbells + contains `Press` -> `Push-up 4xAMRAP`
- No pulldown/pull-up + contains `Pulldown` -> `Bodyweight Row 4x12`

Additional rule:

- No dumbbells + contains `Plank` -> `Plank 3x60s`

Important constraint: this mapping is text-driven, so template line wording matters. If line formats/names change, update mapping tests and parsing expectations together.

## UI workflow integration

- On session start, `AppViewModel.buildSessionDraft` gets inventory-aware config via:
  - `lastEquipmentInventory.toRecommendationConfig(profile.equipment)`
- Recommended exercise lines are parsed into set recipes (`parseExerciseLine`) and then time-boxed with `TimeBoxedSessionPlanner`.
- Today card swap chips are computed from `SwapFilterCalculator`, which reads canonical `ExerciseCatalog.swapExercises()` and available `EquipmentTag`s.

### Recommendation line-format contract (easy to break)

`AppViewModel.parseExerciseLine` uses regex parsing, so line shape is an operational contract:

- `Name 4x12` -> parsed as fixed-rep sets.
- `Name 3x60s` -> parsed as timed sets (`isTimed = true`, `targetSeconds = 60`).
- `Name 4xAMRAP` -> parsed as rep range `8..20`.
- Any non-matching line falls back to:
  - `name = first token before first space`
  - `sets = 3`
  - `repRange = 8..12`

Concrete implication: if you introduce a new template notation (for example `4x8-10`), it will not parse as intended until parser logic and tests are updated.

## Maintaining `ExerciseCatalog` safely

Use this checklist when adding or editing recommendation exercises:

1. Add or update `ExerciseDefinition` (stable `id`, name, `requiredEquipment`, `swapFilterIds`).
2. Add the same `exerciseId` to the appropriate recommendation template(s) and/or preview recipe list.
3. Keep line text compatible with the parser contract above.
4. Verify swap filter visibility impact (`SwapFilterCalculator`) when `requiredEquipment` or `swapFilterIds` change.
5. Run/update tests:
   - `ExerciseCatalogTest`
   - `RecommendationServiceTest`
   - `RecommendationServiceEquipmentTest`
   - `SwapFilterCalculatorTest`

Guardrails enforced in code:

- `ExerciseCatalog` IDs must be unique (`require(definitionsById.size == definitions.size)`).
- Template and preview references must point to known IDs (`definition(template.exerciseId)` checks in init).

## Troubleshooting runbook

### "Inventory changed but recommendations did not"

- Verify onboarding/settings persisted inventory (`PreferencesRepository.saveEquipmentInventory`).
- Verify `equipmentInventoryFlow` emission reaches `AppViewModel.observeEquipmentInventory()`.
- Verify custom inventory maps to recommendation booleans in `toRecommendationConfig(...)`.

### "Unexpected bodyweight fallback for specialty equipment"

- Expected when selected items do not map to `hasBarbell`, `hasDumbbells`, or `hasPulldownOrPullup` (for example some specialty equipment by itself).
- Check `EquipmentSelectionTest` before changing mapping assumptions.

### "Swap chips count looks wrong"

- Check `ExerciseCatalog` `requiredEquipment` and `swapFilterIds` for each exercise.
- Check `SwapFilterCalculator.summaries(...)` filtering (`availableEquipment.containsAll(requiredEquipment)`).

### "Crash or error after adding a new template exercise"

- Check for unknown or misspelled `exerciseId` in templates/preview recipes.
- `ExerciseCatalog` validates references at startup and throws on unknown IDs.
- Ensure IDs are unique and mapped to `ExerciseDefinition` entries.

## Test coverage references

- Recommendation behavior: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceTest.kt`
- Equipment substitution coverage: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceEquipmentTest.kt`
- Catalog integrity coverage: `app/src/test/java/com/sevengates/exercise/ExerciseCatalogTest.kt`
- Inventory mapping regressions: `app/src/test/java/com/sevengates/ui/EquipmentSelectionTest.kt`
- Swap filter coverage: `app/src/test/java/com/sevengates/repository/SwapFilterCalculatorTest.kt`
- Draft integration behavior: `app/src/test/java/com/sevengates/ui/AppViewModelTest.kt`
