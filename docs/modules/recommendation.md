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

## Exercise catalog change runbook

Use this checklist when adding or changing entries in `ExerciseCatalog`:

1. Add or update an `ExerciseDefinition`.
   - Keep `id` stable and snake_case; templates and preview recipes reference it directly.
   - The catalog initializer fails fast on duplicate IDs or template/recipe references to unknown IDs.
   - Treat `name` as user-facing. Recommendation template tests assert that canonical names are used.
2. Decide which surfaces should include the exercise:
   - Recommendation output: add a `RecommendationExerciseTemplate` to the strength or hypertrophy list.
   - Strength log preview: add a `PreviewExerciseRecipe`; `AppViewModel` converts these recipes into `BlockRecipe`s.
   - Swap chips: set `swapFilterIds`; exercises without `swapFilterIds` are intentionally excluded from `ExerciseCatalog.swapExercises()`.
3. Set `requiredEquipment` for swap filtering.
   - `SwapFilterCalculator` only exposes a filter when the user's available tags contain every required tag for at least one exercise in that filter.
   - Bodyweight swap options should explicitly include `EquipmentTag.BODYWEIGHT` so limited inventories still surface them.
4. Preserve recommendation line formats unless parser coverage is updated.
   - `AppViewModel.parseExerciseLine` consumes compact lines such as `Back Squat 5x5 @ RPE7`, `Plank 3x60s`, and `Supported Step-Up 3x8 each side`.
   - `RecommendationService.mapByEquipment` also performs keyword substitutions on those lines (`Squat`, `Press`, `Pulldown`, `Plank`).
5. Update focused tests:
   - `ExerciseCatalogTest` for canonical names, preview recipe ordering/labels, and swap metadata.
   - `RecommendationServiceEquipmentTest` for no-equipment substitutions.
   - `SwapFilterCalculatorTest` when filter counts or required equipment change.
   - `AppViewModelTest` if the recommendation line notation changes.

Important constraint: `requiredEquipment` and `swapFilterIds` drive Today swap-chip availability, but recommendation substitutions still use the smaller `EquipmentConfig` booleans (`hasBarbell`, `hasDumbbells`, `hasPulldownOrPullup`).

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
