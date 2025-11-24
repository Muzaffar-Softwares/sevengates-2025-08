# Design System AGENT Guide

## Package Identity
- Design tokens (`tokens/*.kt`) and reusable Compose components (`components/*.kt`) powering screens across the app.
- Built on Material3; wraps primitives in Seven-branded defaults via `SevenTheme`.

## Setup & Run
- No separate build step; use module commands in `app/AGENTS.md`.
- Snapshot checks target these components; run `./gradlew :app:verifyPaparazziDebug` after UI changes.

## Patterns & Conventions
- Always wrap screens with `SevenTheme` (see `designsystem/SevenTheme.kt`) before using components.
- Prefer the provided components over raw Material widgets:
  - ✅ Use `SevenButton` for primary/secondary CTAs (`components/SevenButton.kt`).
  - ✅ Use `SevenCard` for surfaced content with spacing defaults (`components/SevenCard.kt`).
  - ✅ Use `SevenText` typography helpers instead of `Text` directly when adopting branded styles (`components/SevenText.kt`).
  - ❌ Don’t hardcode colors/spacing; pull from tokens like `SevenColors`, `SevenSpacing`, `SevenTypography` (`tokens/*.kt`).
- Keep new components stateless with slot-based content (see `SevenAccordion.kt` for pattern) and expose sensible defaults via parameters.
- Maintain minimum tap targets (48dp) and accessible color contrast; reuse spacing constants from `SevenSpacing`.

## Touch Points / Key Files
- Theme/tokens: `SevenTheme.kt`, `tokens/SevenColors.kt`, `tokens/SevenSpacing.kt`, `tokens/SevenTypography.kt`.
- Core components: `components/SevenButton.kt`, `components/SevenCard.kt`, `components/SevenBadge.kt`, `components/SevenSlider.kt`, `components/SevenTooltip.kt`.
- Accordion pattern: `components/SevenAccordion.kt` and `SevenAccordionState.kt`.

## JIT Index Hints
- Find tokens: `rg -n "object Seven" app/src/main/java/com/sevengates/designsystem/tokens`
- Find components: `rg -n "@Composable" app/src/main/java/com/sevengates/designsystem/components`
- Locate theme usage: `rg -n "SevenTheme" app/src/main/java/com/sevengates/ui`

## Common Gotchas
- Paparazzi snapshots cover design system usage; update snapshots intentionally when token/component defaults change.
- Keep Material defaults consistent—avoid overriding shapes/elevation inline unless exposed via parameters.

## Pre-PR Checks
Use module gate: `./gradlew :app:verifyPaparazziDebug :app:ktlintCheck` when touching design system components.
