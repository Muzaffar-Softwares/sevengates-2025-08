# Design Document: Remove Quick Adjust Weight Feature

## Overview

This design describes the removal of the redundant "Quick adjust" weight buttons from the Log Session screen. The feature currently provides AssistChip buttons for -5kg, -2.5kg, +2.5kg, +5kg weight adjustments, but this duplicates functionality already available in the Weight stepper control (which provides ±2.5kg adjustments). Removing this redundancy simplifies the UI and reduces code complexity.

## Architecture

The removal affects three layers of the application:

1. **UI Layer** (`LogSessionSetComponents.kt`): Remove the `WeightQuickAdjustRow` composable and its invocation
2. **Callback Chain** (`MainActivity.kt`, composable parameters): Remove `onWeightDelta`/`onWeightQuickAdjust` parameters throughout the composable hierarchy
3. **ViewModel Layer** (`AppViewModel.kt`): Remove the `adjustSetWeight` function

```mermaid
graph TD
    subgraph "Before Removal"
        A[SetEditorCard] --> B[StepperRow - Weight]
        A --> C[WeightQuickAdjustRow]
        B --> D[onWeightChange]
        C --> E[onWeightDelta]
        D --> F[updateSetWeight]
        E --> G[adjustSetWeight]
        G --> F
    end
```

```mermaid
graph TD
    subgraph "After Removal"
        A2[SetEditorCard] --> B2[StepperRow - Weight]
        B2 --> D2[onWeightChange]
        D2 --> F2[updateSetWeight]
    end
```

## Components and Interfaces

### Components to Remove

| Component | File | Description |
|-----------|------|-------------|
| `WeightQuickAdjustRow` | `LogSessionSetComponents.kt` | Private composable rendering the quick adjust chips |
| `adjustSetWeight` | `AppViewModel.kt` | ViewModel function that applies weight delta |

### Parameters to Remove

| Parameter | Affected Composables |
|-----------|---------------------|
| `onWeightDelta` | `ExerciseSetList`, `SetEditorCard`, `SetControlRows` |
| `onWeightQuickAdjust` | `LogSessionContent`, `ExerciseCard`, `ExerciseCardContent` |

### Components to Modify

| Component | File | Change |
|-----------|------|--------|
| `SetControlRows` | `LogSessionSetComponents.kt` | Remove `onWeightDelta` parameter and `WeightQuickAdjustRow` call |
| `SetEditorCard` | `LogSessionSetComponents.kt` | Remove `onWeightDelta` parameter |
| `ExerciseSetList` | `LogSessionSetComponents.kt` | Remove `onWeightDelta` parameter |
| `LogSessionContent` | `MainActivity.kt` | Remove `onWeightQuickAdjust` parameter |
| `ExerciseCard` | `MainActivity.kt` | Remove `onWeightQuickAdjust` parameter |
| `ExerciseCardContent` | `MainActivity.kt` | Remove `onWeightQuickAdjust` parameter |

## Data Models

No data model changes required. The `SetLogDraft` model remains unchanged as it only stores the weight value, not the mechanism used to change it.

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Based on the prework analysis, the acceptance criteria for this feature are primarily structural (code removal) rather than behavioral. The testable criteria are examples/regression tests rather than universal properties:

- **1.1** (UI verification) - Example test: verify SetEditorCard does not render quick adjust chips
- **1.2** (Regression) - Example test: verify weight stepper still functions
- **1.3** (Existing behavior) - Example test: verify ±2.5kg increments work

Since this is a removal feature with no new behavioral properties to verify across all inputs, there are no property-based tests required. The existing weight stepper functionality is already covered by existing tests.

## Error Handling

No new error handling required. The removal is purely subtractive and does not introduce new failure modes.

## Testing Strategy

### Unit Testing

Since this is a code removal task, testing focuses on regression verification:

1. **Compile-time verification**: The code compiles successfully after removal, confirming all parameter references are cleaned up
2. **Existing test maintenance**: Any existing tests that reference `WeightQuickAdjustRow`, `onWeightDelta`, or `adjustSetWeight` must be removed or updated
3. **Regression tests**: Verify the Weight stepper continues to function correctly (existing tests should cover this)

### Property-Based Testing

No property-based tests are required for this feature because:
- The feature is purely subtractive (removing code, not adding behavior)
- No new universal properties are introduced
- Existing weight adjustment behavior is unchanged and already tested

### Test Cleanup

Search for and remove any tests that:
- Test the `WeightQuickAdjustRow` composable
- Test the `adjustSetWeight` ViewModel function
- Reference `onWeightDelta` or `onWeightQuickAdjust` callbacks
- Use test tags like `LogSession-WeightDelta-*`
