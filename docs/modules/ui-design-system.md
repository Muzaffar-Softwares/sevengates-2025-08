# UI and Design System (`com.sevengates.ui` + `com.sevengates.designsystem`)

This doc captures the current Compose UI contract for SevenDomains screens and shared design-system components. Keep it in sync when changing core UI wrappers, responsive layout behavior, or accessibility expectations.

## Intent

- Keep app screens visually consistent by routing common primitives through Seven components and tokens.
- Keep screen logic testable by hoisting state into view models or immutable UI models.
- Preserve accessibility defaults such as readable labels, meaningful semantics, and minimum 48dp touch targets.

## Primary code paths

- Theme entrypoint: `app/src/main/java/com/sevengates/designsystem/SevenTheme.kt`
- Design tokens: `app/src/main/java/com/sevengates/designsystem/tokens/**`
- Shared components: `app/src/main/java/com/sevengates/designsystem/components/**`
- Screen layer and app UI models: `app/src/main/java/com/sevengates/ui/**`
- Settings row helpers: `app/src/main/java/com/sevengates/ui/components/SettingsRowMetadata.kt`

## Current component contract

### Theme and tokens

`SevenTheme` wraps Material 3 and exposes:

- `SevenTheme.colors`
- `SevenTheme.typography`
- `SevenTheme.spacing`
- `SevenTheme.elevation`

New app UI should prefer these tokens instead of inline colors, typography, or spacing. Existing source-hygiene tests enforce this for selected high-risk screens such as Today and Week Scorecard.

### Core wrappers

- `SevenButton`
  - Applies Seven spacing and typography defaults.
  - Enforces a minimum 48dp width and height.
- `SevenCard`
  - Applies default shape, elevation, and content padding.
  - Supports optional clickable-card behavior.
- `SevenText`
  - Resolves `SevenTextStyle` values through `SevenTheme.typography`.
  - Supports standard text alignment, max-lines, and overflow controls.
- `SevenChip`
  - Wraps Material `FilterChip` with Seven colors and typography.
  - Applies `minimumInteractiveComponentSize()`.
  - Supports leading icons plus max-line/overflow controls for constrained layouts.
- `SevenBadge`
  - Displays readiness/status labels with optional click handling.
  - Adds minimum interactive size only when `onClick` is provided.
  - Keeps the visual icon decorative (`contentDescription = null`); make the badge text itself descriptive.

Design-system internals may use raw Material components to build wrappers. Downstream app screens should consume the Seven wrapper when one exists.

## Responsive and accessibility constraints

- Interactive app UI should meet a 48dp minimum tap target.
  - Wrapper examples: `SevenButton`, `SevenChip`, clickable `SevenBadge`, `SnackTimeline` markers.
  - Settings rows enforce height through `heightIn(min = SevenTheme.spacing.xxl + SevenTheme.spacing.lg)`.
- Icons and images in app screens need meaningful content descriptions unless they are intentionally decorative inside a labeled wrapper.
- Prefer readable display labels over enum tokens. Use `String.toReadableLabel()` for enum-style strings such as `VERY_HARD`; mixed-case labels such as `Assault Bike` are preserved.
- Avoid fixed-width assumptions in dense surfaces. Prefer wrapping, max-lines, overflow controls, or shared row helpers before adding screen-specific layout hacks.

## Movement snack timeline contract

`SnackTimeline` renders a horizontal waking-hours timeline from `wakeTime` to `bedTime`.

- Incomplete markers use scheduled time.
- Completed markers use `completedTime` when present.
- Current-time marker is shown only when `currentTime` is within waking hours.
- Marker touch targets are 48dp even though the visual marker is smaller.
- When enlarged touch targets overlap, earlier markers intentionally sit above later markers.

If marker sizing, placement, or z-order changes, update both `SnackTimelineTest` and `SnackTimelineMarkerPlacementTest`.

## Troubleshooting runbook

### "A UI change looks visually inconsistent"

Check whether the new surface bypassed Seven wrappers or tokens:

- Component wrapper: `SevenButton`, `SevenCard`, `SevenText`, `SevenChip`, or a purpose-built component under `ui/components`.
- Tokens: `SevenTheme.colors`, `SevenTheme.typography`, `SevenTheme.spacing`, `SevenTheme.elevation`.

For Today or Week Scorecard changes, run the source-hygiene tests before assuming a screenshot difference is purely visual.

### "A chip or badge is clipped, tiny, or hard to tap"

- For chips, use `SevenChip` with `maxLines` and `overflow` instead of replacing it with raw Material chips.
- For clickable badges, pass `onClick`; non-clickable `SevenBadge` instances do not opt into the larger interactive modifier.
- For compact custom rows, use the settings row helper pattern (`selectable`/`toggleable` on the row plus `heightIn`).

### "Screen readers announce raw enum names"

Run labels through `String.toReadableLabel()` at the display boundary. Do not mutate persisted enum/string values just to improve UI copy.

### "Snack timeline taps select the wrong nearby marker"

Overlapping marker hitboxes prioritize earlier markers by z-index. If the product expectation changes, update the z-order rule and the overlapping-tap regression test together.

## Test coverage references

- Design-system components: `app/src/test/java/com/sevengates/designsystem/components/*Test.kt`
- Timeline placement: `SnackTimelineTest`, `SnackTimelineMarkerPlacementTest`
- UI accessibility helpers: `app/src/test/java/com/sevengates/ui/testing/AccessibilityAssertions.kt`
- Source hygiene helpers: `app/src/test/java/com/sevengates/ui/testing/SourceHygiene.kt`
- Label formatting: `app/src/test/java/com/sevengates/ui/StringLabelUtilsTest.kt`
