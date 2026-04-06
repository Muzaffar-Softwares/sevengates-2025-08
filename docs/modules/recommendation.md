# Recommendation Module (`com.sevengates.recommendation` + `com.sevengates.exercise`)

This module produces deterministic session recommendations and converts them into executable strength-session drafts in the UI layer.

## Intent

- Keep recommendation output reproducible from explicit inputs (`RecommendationContext`, profile, equipment).
- Centralize canonical exercise definitions/templates in `ExerciseCatalog`.
- Keep equipment-aware swaps predictable and testable.
- Keep catalog growth low-risk by coupling template/swap updates to explicit regression tests.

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

## Catalog maintenance workflow

When adding or modifying an exercise in this module, update these surfaces together:

1. Add or update `ExerciseDefinition` in `ExerciseCatalog` with a stable `id`.
2. Wire that `id` into one or more recommendation templates (`strengthRecommendationTemplate` / `hypertrophyRecommendationTemplate`) when it should be user-facing.
3. Set `requiredEquipment` and `swapFilterIds` so Today swap chips and counts stay accurate.
4. Keep recommendation line text compatible with keyword-based equipment mapping in `RecommendationService.mapByEquipment(...)`.
5. Update regression tests in:
   - `app/src/test/java/com/sevengates/exercise/ExerciseCatalogTest.kt`
   - `app/src/test/java/com/sevengates/recommendation/RecommendationServiceEquipmentTest.kt`
   - `app/src/test/java/com/sevengates/repository/SwapFilterCalculatorTest.kt`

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

## Current longevity coverage snapshot (TASK-REC-010)

Recent catalog expansion added low-equipment longevity movements:

- `chair_sit_to_stand` -> `Chair Sit-to-Stand`
- `supported_step_up` -> `Supported Step-Up`
- `half_kneeling_to_stand` -> `Half-Kneeling to Stand`
- `tandem_walk` -> `Tandem Walk`
- `suitcase_carry` -> `Suitcase Carry`
- `pallof_press` -> `Pallof Press`

No-equipment recommendation coverage is guarded by tests that assert bodyweight-friendly lines still include Bird Dog plus Sit-to-Stand and Tandem Walk options.

## UI workflow integration

- On session start, `AppViewModel.buildSessionDraft` gets inventory-aware config via:
  - `lastEquipmentInventory.toRecommendationConfig(profile.equipment)`
- Recommended exercise lines are parsed into set recipes (`parseExerciseLine`) and then time-boxed with `TimeBoxedSessionPlanner`.
- Today card swap chips are computed from `SwapFilterCalculator`, which reads canonical `ExerciseCatalog.swapExercises()` and available `EquipmentTag`s.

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
- Ensure the exercise appears in `ExerciseCatalog.swapExercises()` (only entries with non-empty `swapFilterIds` are counted).

### "I added an exercise but it does not appear in recommendations"

- Confirm the new `ExerciseDefinition` ID is referenced by either `strengthRecommendationTemplates` or `hypertrophyRecommendationTemplates`.
- Confirm there is no typo between template `exerciseId` and the `definitions` ID (catalog init fails fast on unknown IDs).
- If the line includes `Squat`/`Press`/`Pulldown`, verify keyword substitutions in `mapByEquipment(...)` still produce the intended user-facing movement.

## Test coverage references

- Recommendation behavior: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceTest.kt`
- Equipment substitution coverage: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceEquipmentTest.kt`
- Inventory mapping regressions: `app/src/test/java/com/sevengates/ui/EquipmentSelectionTest.kt`
- Draft integration behavior: `app/src/test/java/com/sevengates/ui/AppViewModelTest.kt`
- Catalog integrity and canonical naming: `app/src/test/java/com/sevengates/exercise/ExerciseCatalogTest.kt`
- Swap filter counts by equipment inventory: `app/src/test/java/com/sevengates/repository/SwapFilterCalculatorTest.kt`
