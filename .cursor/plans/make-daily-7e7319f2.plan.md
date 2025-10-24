<!-- 7e7319f2-73b0-4d14-9ada-897aeaeabc31 b215afff-8620-4475-a35e-6c011acadd6a -->
# Make Daily Screen Scrollable

## Problem

The Today screen (daily tab) displays multiple cards (Readiness, Session Preview, Snacks, Daily Log) but is not scrollable when content exceeds the screen height.

## Solution

Modify `SevenSection` component to wrap its `Column` with a `verticalScroll` modifier using `rememberScrollState()`.

## Implementation Steps

1. **Create feature branch**: `feature/TASK-UI-001-daily-screen-scrollable`

2. **Update SevenSection component** (`app/src/main/java/com/sevengates/designsystem/components/SevenSection.kt`):

- Import `androidx.compose.foundation.verticalScroll` and `androidx.compose.foundation.rememberScrollState`
- Add `.verticalScroll(rememberScrollState())` modifier to the `Column` component
- Preserve existing modifiers and layout behavior

3. **Verify existing tests pass**:

- Run `./gradlew testDebugUnitTest` to ensure `TodayScreenTest` still passes
- The change is purely visual/behavioral and shouldn't break existing assertions

## Files Changed

- `app/src/main/java/com/sevengates/designsystem/components/SevenSection.kt`

## Testing

- Manual: Launch app, navigate to Today tab, verify scrolling works when content is long
- Automated: Existing tests verify that all elements remain displayable