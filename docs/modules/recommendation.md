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

## Exercise catalog contract (what must stay in sync)

`ExerciseCatalog` is guarded by runtime checks in `init`:

- Exercise IDs must be unique (`definitionsById.size == definitions.size`).
- Every recommendation template entry must reference a known `exerciseId`.
- Every preview recipe entry must reference a known `exerciseId`.

Operationally this means template edits are not "string-only" changes; they are coupled to catalog IDs and tests.

Current preview strength recipe order is intentionally stable (validated in `ExerciseCatalogTest`):

1. Trap-bar Deadlift
2. Tempo Push-up
3. Single-leg RDL
4. Split Squat ISO
5. Dead Bug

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

## Recommendation line format contract (AppViewModel parser)

`AppViewModel.parseExerciseLine(...)` is the parser that converts recommendation lines into draft set recipes. It currently recognizes:

- Reps format: `"<Exercise name> <sets>x<reps>"`
  - Example: `Back Squat 5x5 @ RPE7` (trailing notes are tolerated because regex uses `containsMatchIn`)
- Timed format: `"<Exercise name> <sets>x<seconds>s"`
  - Example: `Plank 3x60s`
- AMRAP format: `"<Exercise name> <sets>xAMRAP"`
  - Example: `Push-up 4xAMRAP`

Fallback behavior when no pattern matches:

- Exercise name falls back to the text before the first space.
- Sets default to `3`.
- Rep range defaults to `8..12`.

This fallback is lossy for multi-word exercise names, so recommendation templates should keep one of the supported explicit formats.

## UI workflow integration

- On session start, `AppViewModel.buildSessionDraft` gets inventory-aware config via:
  - `lastEquipmentInventory.toRecommendationConfig(profile.equipment)`
- Recommended exercise lines are parsed into set recipes (`parseExerciseLine`) and then time-boxed with `TimeBoxedSessionPlanner`.
- Today card swap chips are computed from `SwapFilterCalculator`, which reads canonical `ExerciseCatalog.swapExercises()` and available `EquipmentTag`s.

## Runbook: adding or editing recommendation exercises safely

1. Update `ExerciseCatalog`:
   - Add/update `ExerciseDefinition` (`id`, `requiredEquipment`, `swapFilterIds`) as needed.
   - Keep `exerciseId` references valid in recommendation templates and preview recipes.
2. Keep recommendation lines parseable by `AppViewModel.parseExerciseLine(...)` (`<sets>x<reps>`, `<sets>x<seconds>s`, or `<sets>xAMRAP`).
3. Update tests together:
   - `ExerciseCatalogTest` for ordering/labels/swap metadata.
   - `RecommendationServiceTest` and `RecommendationServiceEquipmentTest` for recommendation output.
   - `SwapFilterCalculatorTest` when `requiredEquipment` or `swapFilterIds` change.
4. If time-boxing behavior changes due to new block labels/order, update `TimeBoxedPlanTest`.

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

### "Exercise name looks truncated in draft logging"

- Check whether a recommendation line fell through parser fallback in `parseExerciseLine(...)`.
- Fallback uses only the text before the first space as the exercise name; lines should include explicit `NxM`, `Nxs`, or `NxAMRAP` notation.

## Test coverage references

- Recommendation behavior: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceTest.kt`
- Equipment substitution coverage: `app/src/test/java/com/sevengates/recommendation/RecommendationServiceEquipmentTest.kt`
- Inventory mapping regressions: `app/src/test/java/com/sevengates/ui/EquipmentSelectionTest.kt`
- Draft integration behavior: `app/src/test/java/com/sevengates/ui/AppViewModelTest.kt`
