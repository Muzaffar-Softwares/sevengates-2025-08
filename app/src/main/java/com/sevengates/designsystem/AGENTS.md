# Design System Agent Guide

## Package Identity
- Design System v1 for the app: Compose components + tokens living under `com.sevengates.designsystem`.
- Primary goal: enforce consistent styling; downstream UI should consume these wrappers instead of raw Material components.

## Setup & Run
- Lint/format: `./gradlew ktlintCheck`
- Static analysis: `./gradlew detekt`
- Unit/Robolectric: `./gradlew testDebugUnitTest` (design system tests live under `app/src/test/java/com/sevengates/designsystem/`)
- Snapshots when visuals intentionally change: `./gradlew recordPaparazziDebug`

## Patterns & Conventions
- Always style via tokens: see `tokens/SevenColors.kt`, `SevenTypography.kt`, `SevenSpacing.kt`, `SevenElevation.kt`.
- Wrap Material primitives with Seven components: e.g., `components/SevenButton.kt`, `SevenCard.kt`, `SevenText.kt` show spacing, typography, and color usage.
- Keep component state models explicit: `components/SevenChipState.kt`, `SevenAccordionState.kt` illustrate sealed/enum state holders.
- Follow existing composition patterns: `components/SevenTooltip.kt` and `SnackTimeline.kt` show theming + layout.
- Theming entrypoint is `SevenTheme.kt`; prefer passing typography/spacing from tokens rather than hardcoded values.
- Tests mirror components: see `app/src/test/java/com/sevengates/designsystem/components/SevenSliderTest.kt` and friends for expected behaviours.

## Touch Points / Key Files
- Tokens: `tokens/SevenColors.kt`, `SevenTypography.kt`, `SevenSpacing.kt`, `SevenElevation.kt`
- Theme: `SevenTheme.kt`
- Core components: `components/SevenButton.kt`, `SevenCard.kt`, `SevenText.kt`, `SevenBadge.kt`, `SevenChip.kt`, `SevenAccordion.kt`, `SevenTooltip.kt`, `SevenSlider.kt`, `SnackTimeline.kt`
- Component state models: `components/SevenChipState.kt`, `SevenAccordionState.kt`
- Tests: `app/src/test/java/com/sevengates/designsystem/components/*Test.kt`

## JIT Index Hints
- Find a component: `rg -n "Seven[A-Z][A-Za-z]*" components`
- Find token usage: `rg -n "Seven(Color|Typography|Spacing|Elevation)" components`
- Find tests for a component: `rg -n "Seven[A-Z][A-Za-z]*Test" app/src/test/java/com/sevengates/designsystem/components`

## Common Gotchas
- Do not hardcode colors/typography/spacing - import from `tokens/**`.
- Keep previews/snapshots in sync: regenerate Paparazzi/Roborazzi only when visuals intentionally change.
- Maintain accessibility: ensure touch targets meet 48dp and content descriptions are set where applicable.

## Pre-PR Checks (design system scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest`
- Add `recordPaparazziDebug` when altering component visuals.
