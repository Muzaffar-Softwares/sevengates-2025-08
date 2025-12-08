# UI Layer Agent Guide

## Package Identity
- Compose UI flows for the app (screens, components, view models). Uses Seven design system components and tokens.
- Focus on state hoisting, deterministic view models, and accessibility.

## Setup & Run
- Lint/analysis: `./gradlew ktlintCheck detekt`
- Unit/Robolectric (covers UI logic): `./gradlew testDebugUnitTest`
- Instrumentation/Compose smoke when UI/platform behaviour changes: `./gradlew connectedDebugAndroidTest`
- Snapshots when visuals intentionally change: `./gradlew recordPaparazziDebug`

## Patterns & Conventions
- Use Seven components/tokens for UI: see `components/BackTopAppBar.kt`, `SevenStepper.kt`, `SessionCard.kt`, and `BackTopAppBar.kt` for composition patterns.
- Screens should delegate logic to view models: examples in `TodayScreen.kt`, `TrainScreen.kt`, `LogSessionScreen.kt`, `ProgressScreen.kt`, `ProfileScreen.kt`, `LearnScreen.kt`.
- Shared screen models and navigation: `AppViewModel.kt`, `AppViewModelFactory.kt`, `AppNavigationBar.kt`, `ModeGates.kt`, `AppUiModels.kt`.
- Compose helpers and tokens: `TodayTokens.kt`, `TodayComponents.kt`, `LogSessionSetComponents.kt`, `LogSessionSetHelpers.kt`, `ProgramBuilderComponents.kt`.
- Keep models immutable and state hoisted: see `SessionLoggerModels.kt`, `SetAccordionModels.kt`.
- Accessibility: ensure >=48dp touch targets, content descriptions, and scaling support; prefer `SevenText` etc. over raw Material typography.
- Avoid inline Material styles; rely on design system wrappers (see `app/src/main/java/com/sevengates/designsystem/AGENTS.md`).

## Touch Points / Key Files
- Navigation/shell: `AppViewModel.kt`, `AppViewModelFactory.kt`, `AppNavigationBar.kt`
- Core screens: `TodayScreen.kt`, `TrainScreen.kt`, `LogSessionScreen.kt`, `SessionLoggerScreen.kt`, `SessionSummaryScreen.kt`, `ProgressScreen.kt`, `ProfileScreen.kt`, `LearnScreen.kt`, `OnboardingScreen.kt`, `DailyLogScreen.kt`
- Components: `components/SessionCard.kt`, `SetAccordion.kt`, `SetAccordionModels.kt`, `SevenStepper.kt`, `BackTopAppBar.kt`, `SettingsRowMetadata.kt`
- Helpers/tokens: `TodayTokens.kt`, `TodayComponents.kt`, `LogSessionSetComponents.kt`, `LogSessionSetControls.kt`, `LogSessionSetHelpers.kt`
- Models: `SessionLoggerModels.kt`, `AppUiModels.kt`, `ProgramBuilderComponents.kt`

## JIT Index Hints
- Find a screen: `rg -n "Screen" app/src/main/java/com/sevengates/ui`
- Find a view model: `rg -n "ViewModel" app/src/main/java/com/sevengates/ui`
- Find a composable: `rg -n "@Composable" app/src/main/java/com/sevengates/ui`
- Find UI tests: `rg -n "ui" app/src/test/java | head` (smoke tests colocated under `app/src/test/java/com/sevengates`)
- Search design system usage: `rg -n "Seven[A-Z]" app/src/main/java/com/sevengates/ui`

## Common Gotchas
- Do not bypass the design system; avoid raw Material widgets or hardcoded colors/spacing.
- Keep business logic out of composables; push it into view models or domain.
- Update snapshots (`recordPaparazziDebug`) when changing visuals; update instrumentation tests on behaviour changes.

## Pre-PR Checks (UI scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest`
- Add `connectedDebugAndroidTest` and `recordPaparazziDebug` when changing UI behaviour or visuals.
