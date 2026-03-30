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
- Swap filter summaries: `app/src/main/java/com/sevengates/repository/SwapFilterCalculator.kt`

## Public interfaces

- `RecommendationService.suggest(context, equipment): Recommendation`
  - Chooses `VO2`, `HYPERTROPHY`, or `STRENGTH`.
  - Returns gate flags plus exercise lines.
- `RecommendationService.recommendWeek(profile, mode): WeeklyPlan`
  - Deterministic weekly planning, including explicit no-gear mode behavior.
- `ExerciseCatalog`
  - Canonical exercise definitions (`id`, `requiredEquipment`, `swapFilterIds`).
  - Canonical recommendation templates for strength/hypertrophy.
  - Canonical preview recipes for strength logging flows.
  - APIs used by other layers:
    - `definition(id)` for lookup (throws on unknown IDs)
    - `strengthRecommendationTemplate()` / `hypertrophyRecommendationTemplate()`
    - `swapExercises()` for Today swap chip counts
    - `previewStrengthRecipes()` for preview draft blocks in `AppViewModel`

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

## Exercise line parsing contract (AppViewModel)

Recommendation lines are parsed by `AppViewModel.parseExerciseLine(...)` and currently support only these deterministic formats:

- `"<name> <sets>x<reps>"` (example: `Bird Dog 3x8`)
- `"<name> <sets>x<seconds>s"` (example: `Plank 3x60s`)
- `"<name> <sets>xAMRAP"` (example: `Push-up 4xAMRAP`)

Important parser constraints:

- The parser uses regex matching and accepts trailing suffixes after the numeric segment (for example `Back Squat 5x5 @ RPE7`).
- If a line does not match any supported pattern, fallback behavior is permissive:
  - exercise name defaults to the first word only
  - defaults to `3x8-12`
- Because of fallback behavior, malformed template lines can silently degrade recommendation quality instead of crashing.

## UI workflow integration

- On session start, `AppViewModel.buildSessionDraft` gets inventory-aware config via:
  - `lastEquipmentInventory.toRecommendationConfig(profile.equipment)`
- Recommended exercise lines are parsed into set recipes (`parseExerciseLine`) and then time-boxed with `TimeBoxedSessionPlanner`.
- Block assignment is position-based in `parseRecommendedExercises(...)`:
  - index `0` -> primary block
  - indices `1..2` -> secondary blocks
  - all remaining lines -> accessory blocks
- Today card swap chips are computed from `SwapFilterCalculator`, which reads canonical `ExerciseCatalog.swapExercises()` and available `EquipmentTag`s.

## Runbook: safely adding/editing catalog exercises

When editing `ExerciseCatalog`, keep these surfaces aligned:

1. **Definitions**
   - Add/update `ExerciseDefinition` with unique `id`.
   - Set `requiredEquipment` and `swapFilterIds` so swap chips are accurate.
2. **Templates**
   - Strength/hypertrophy lines should stay parseable by `parseExerciseLine(...)` formats above.
   - Keep line wording compatible with keyword equipment fallbacks (`Squat`, `Press`, `Pulldown`, `Plank`) when expected.
3. **Preview recipes**
   - Ensure `previewStrengthRecipes()` references valid `exerciseId`s and user-facing block labels stay intentional.
4. **Verification**
   - `app/src/test/java/com/sevengates/exercise/ExerciseCatalogTest.kt`
   - `app/src/test/java/com/sevengates/recommendation/RecommendationServiceTest.kt`
   - `app/src/test/java/com/sevengates/recommendation/RecommendationServiceEquipmentTest.kt`
   - `app/src/test/java/com/sevengates/repository/SwapFilterCalculatorTest.kt`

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

## Test coverage references

- Recommendation behavior: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceTest.kt`
- Equipment substitution coverage: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceEquipmentTest.kt`
- Inventory mapping regressions: `app/src/test/java/com/sevengates/ui/EquipmentSelectionTest.kt`
- Draft integration behavior: `app/src/test/java/com/sevengates/ui/AppViewModelTest.kt`
