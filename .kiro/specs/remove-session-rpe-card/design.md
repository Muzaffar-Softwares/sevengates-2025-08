# Design Document: Remove Session RPE Card

## Overview

This feature removes the Session RPE (Rating of Perceived Exertion) card from the Log Strength Session screen. The card is redundant because the screen already captures RIR (Reps in Reserve) for every set, providing granular effort data at the exercise level.

Since the app is pre-release with no existing user data, we can perform a clean removal of the `perceivedExertion` field from both the UI and data layers without migration concerns.

## Architecture

The change touches three layers:

1. **UI Layer**: Remove the `RpeCard` composable and related callbacks from `LogSessionScreen.kt`
2. **ViewModel Layer**: Remove the `updateSessionRpe` function from `AppViewModel`
3. **Data Layer**: Remove `perceivedExertion` from `SessionLogDraft` and `Session` entity

```mermaid
graph TD
    A[LogSessionScreen] -->|remove RpeCard| B[Simplified UI]
    C[AppViewModel] -->|remove updateSessionRpe| D[Simplified ViewModel]
    E[SessionLogDraft] -->|remove perceivedExertion| F[Simplified Draft]
    G[Session Entity] -->|remove perceivedExertion| H[Updated Schema]
```

## Components and Interfaces

### Files to Modify

| File | Change |
|------|--------|
| `LogSessionScreen.kt` | Remove `RpeCard` composable, remove `onRpeChange` parameter |
| `AppViewModel.kt` | Remove `updateSessionRpe` function |
| `AppUiModels.kt` | Remove `perceivedExertion` from `SessionLogDraft` |
| `Session.kt` | Remove `perceivedExertion` field from entity |
| `MainActivity.kt` | Remove `onUpdateRpe` callback wiring |
| `AppViewModelTest.kt` | Remove tests for `updateSessionRpe` |
| `SessionLoggerTest.kt` | Remove/update tests referencing RPE card |

### Removed Components

- `RpeCard` composable function (private in `LogSessionScreen.kt`)
- `SessionLoggerRpeCard` composable function (private in `SessionLoggerScreen.kt`)
- `updateSessionRpe(newRpe: Int)` function in `AppViewModel`
- `onRpeChange` callback parameter in screen composables

## Data Models

### Before

```kotlin
// Session.kt
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val type: SessionType,
    val durationMinutes: Int,
    val perceivedExertion: Int,  // TO BE REMOVED
)

// AppUiModels.kt
data class SessionLogDraft(
    val draftId: String,
    val sets: List<SetLogDraft>,
    val durationMinutes: Int,
    val perceivedExertion: Int,  // TO BE REMOVED
    val activeToast: CoachToastUi? = null,
    val missingRirSetIds: Set<String> = emptySet(),
    val foundationState: FoundationUiState? = null,
)
```

### After

```kotlin
// Session.kt
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val type: SessionType,
    val durationMinutes: Int,
)

// AppUiModels.kt
data class SessionLogDraft(
    val draftId: String,
    val sets: List<SetLogDraft>,
    val durationMinutes: Int,
    val activeToast: CoachToastUi? = null,
    val missingRirSetIds: Set<String> = emptySet(),
    val foundationState: FoundationUiState? = null,
)
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property Reflection

After analyzing the acceptance criteria, most are code cleanup tasks (removing unused code) rather than runtime behaviors. The testable criteria are:
- 1.1: UI should not display RPE card - this is an example test, not a property
- 1.2: Session saves without RPE - this is an example test, not a property

Since this feature is purely a removal/cleanup task with no new logic being introduced, there are no universally quantified properties to test. The correctness is verified by:
1. Compilation success after removing the field
2. Existing tests passing (with RPE-specific tests removed)
3. Manual verification that the RPE card no longer appears

**No testable properties identified** - this is a code removal task where correctness is verified through compilation and existing test suite.

## Error Handling

No new error handling is required. The removal simplifies the codebase by eliminating:
- RPE value validation (previously `coerceIn(1, 10)`)
- RPE-related state management

## Testing Strategy

### Approach

Since this is a removal task, testing focuses on:
1. Ensuring existing functionality continues to work without RPE
2. Removing obsolete RPE-specific tests
3. Verifying the UI no longer displays the RPE card

### Unit Tests

- Remove `updateSessionRpe` tests from `AppViewModelTest.kt`
- Update any tests that construct `SessionLogDraft` or `Session` with `perceivedExertion`
- Update `SessionLoggerTest.kt` to remove RPE card assertions

### UI Tests

- Verify `LogSession-RPECard` test tag is no longer present
- Verify `SessionLogger-RPECard` test tag is no longer present

### Property-Based Testing

Not applicable for this feature - no new logic is being introduced that would benefit from property-based testing. The feature is purely subtractive.

### Database Schema

- Increment Room database version
- Export new schema to `app/schemas/`
- Use destructive migration (acceptable since app is pre-release)
