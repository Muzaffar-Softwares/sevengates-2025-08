# Feature Spec: TASK-REC-009 Central Exercise Catalog

## Status
Implemented (updated through TASK-REC-010)

## Problem Statement
The app currently defines user-visible exercises in multiple disconnected places. Recommendation templates, swap filters, and the Today preview each hard-code their own exercise lists. That duplication makes it easy for exercise names, counts, and supported equipment to drift apart as the catalog grows.

## Proposed Solution

### Overview
Introduce a pure-Kotlin exercise catalog that becomes the single source of truth for canonical exercise definitions. Surface-specific presets will reference catalog exercise IDs instead of hard-coding their own names repeatedly.

The first refactor pass will centralize:
- recommendation templates
- swap filter exercise definitions
- Today preview strength block recipes

### API Contracts
```kotlin
data class ExerciseDefinition(
    val id: String,
    val name: String,
    val requiredEquipment: Set<EquipmentTag> = emptySet(),
    val swapFilterIds: Set<String> = emptySet(),
)

data class RecommendationExerciseTemplate(
    val exerciseId: String,
    val line: String,
)

data class PreviewExerciseRecipe(
    val exerciseId: String,
    val block: Block,
    val sets: Int,
    val repRange: IntRange?,
    val defaultWeightKg: Float,
    val rirRequired: Boolean = true,
    val isTimed: Boolean = false,
    val targetSeconds: Int? = null,
)

object ExerciseCatalog
```

### Key Decisions
- Decision 1: Keep the catalog pure Kotlin with no Android dependencies so it can serve UI, repository, and recommendation code.
- Decision 2: Centralize canonical names first, while preserving current user-visible prescriptions and behavior.
- Decision 3: Refactor existing surfaces to consume the catalog instead of creating a second migration path or partial registry.

## Data Model Changes

### New Entities
| Entity | Fields | Notes |
|--------|--------|-------|
| `ExerciseDefinition` | `id`, `name`, `requiredEquipment`, `swapFilterIds` | Canonical exercise metadata |
| `RecommendationExerciseTemplate` | `exerciseId`, `line` | Recommendation surfaces keep exact prescription text |
| `PreviewExerciseRecipe` | `exerciseId`, `block`, `sets`, `repRange`, `defaultWeightKg`, `rirRequired`, `isTimed`, `targetSeconds` | Today preview and draft planner share the same source |

### Modified Entities
| Entity | Change | Migration Required |
|--------|--------|-------------------|
| `RecommendationService` | Replace local templates with catalog-backed templates | No |
| `SwapFilterCalculator` | Replace local exercise list with catalog-backed definitions | No |
| `AppViewModel` | Replace local strength preview template with catalog-backed recipes | No |

## Edge Cases & Error Handling

| Scenario | Expected Behavior |
|----------|-------------------|
| A surface references an unknown exercise ID | Fail fast with a clear error instead of silently falling back |
| Bodyweight-only equipment is selected | Existing bodyweight substitutions remain unchanged |
| Swap filters include catalog entries without filter tags | Those entries are excluded from swap summaries |

## Affected Components

| Layer | Component | Change Type |
|-------|-----------|-------------|
| Domain | - | - |
| Data | `ExerciseCatalog` | New |
| Data | `SwapFilterCalculator` | Modified |
| UI | `AppViewModel` | Modified |
| Recommendation | `RecommendationService` | Modified |

## Out of Scope
- Adding the full expert-recommended new exercise shortlist to user-visible plans
- Refactoring foundation drills, tendon exposure templates, or microdose config into the same catalog in this pass

## Post-implementation updates

Follow-on catalog changes now covered by this architecture:

- TASK-REC-008: added `bird_dog` to recommendation templates and bodyweight swap coverage.
- TASK-REC-010: added longevity-focused IDs (`chair_sit_to_stand`, `supported_step_up`, `half_kneeling_to_stand`, `tandem_walk`, `suitcase_carry`, `pallof_press`) plus expanded equipment-aware swap coverage.

## Test Scenarios
Key test cases derived from this spec (to guide TDD):
1. [x] Catalog-backed recommendation templates preserve canonical exercise names (`ExerciseCatalogTest`).
2. [x] Catalog-backed preview recipes preserve the current Today strength exercise ordering (`ExerciseCatalogTest`).
3. [x] Catalog-backed swap summaries preserve current filter counts and equipment requirements (`SwapFilterCalculatorTest`).

## References
- Related ADRs: `docs/adr/0002-hybrid-spec-tdd-workflow.md`
- Related follow-up tasks: `TASK-REC-008`, `TASK-REC-010`
- Design mockups: -
