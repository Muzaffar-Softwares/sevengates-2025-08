# UI Package AGENT Guide

## Package Identity
- Jetpack Compose screens, UI models, and view models for the app shell and feature flows (Today, Train, Log Session, Profile, etc.).
- Relies on design system components (`com.sevengates.designsystem`) and domain/repository layers for data.

## Setup & Run
- Build and UI unit tests: `./gradlew :app:testDebugUnitTest`
- Paparazzi snapshots (UI visuals): `./gradlew :app:verifyPaparazziDebug`
- Lint/typecheck: `./gradlew :app:ktlintCheck :app:detekt`
- Instrumentation when needed: `./gradlew :app:connectedDebugAndroidTest`

## Patterns & Conventions
- Structure screens as pure composables backed by state holders:
  - ✅ Screen composables: `TodayScreen.kt`, `TrainScreen.kt`, `LogSessionScreen.kt`, `ProfileScreen.kt`, `LearnScreen.kt`.
  - ✅ View models: `AppViewModel.kt`, `LogSessionViewModel.kt` supply `StateFlow` UI state; create helper mappers in the same package.
- Compose best practices:
  - Use design system primitives (`SessionCard.kt`, `BackTopAppBar.kt`, `ModeGates.kt`) instead of raw Material widgets.
  - Keep state hoisted; functions in `TodayComponents.kt` and `TodayTokens.kt` show how to derive display data from UI state.
  - Provide accessibility (content descriptions, minimum sizes); follow patterns in `SharpnessCard.kt` and `SettingsRowMetadata.kt`.
- UI copy and tokens live in `Copy.kt` and `TodayTokens.kt`; reuse constants instead of inline strings/spacing.
- Navigation bar/tab setup is centralized in `AppNavigationBar.kt` and `MainActivityTabContent.kt`; avoid duplicating tab definitions.

## Touch Points / Key Files
- App shell: `MainActivity.kt`, `MainActivityTabContent.kt`, `AppViewModel.kt`.
- Today experience: `TodayScreen.kt`, `TodayComponents.kt`, `TodayTokens.kt`, `WeekScorecard.kt`, `SharpnessCard.kt`.
- Session logging: `LogSessionScreen.kt`, `LogSessionSetComponents.kt`, `LogSessionSetControls.kt`, `LogSessionSetHelpers.kt`, `LogSessionViewModel.kt`.
- Other screens: `TrainScreen.kt`, `LearnScreen.kt`, `ProgressScreen.kt`, `ProfileScreen.kt`, `DailyLogScreen.kt`, `SessionSummaryScreen.kt`.
- Shared UI pieces: `AppNavigationBar.kt`, `SessionCard.kt`, `BackTopAppBar.kt`, `ModeGates.kt`, `TendonSurfaces.kt`.

## JIT Index Hints
- Find composables: `rg -n "@Composable" app/src/main/java/com/sevengates/ui`
- Locate view model logic: `rg -n "class .*ViewModel" app/src/main/java/com/sevengates/ui`
- Search UI strings/tokens: `rg -n "Copy\." app/src/main/java/com/sevengates/ui`
- Identify tests: `find app/src/test/java/com/sevengates/ui -name "*Test.kt" -o -name "*PaparazziTest.kt"`

## Common Gotchas
- Keep long-lived state in view models, not composables; prefer `StateFlow` exposure like `AppViewModel.uiState`.
- Paparazzi tests (e.g., `TodayScreenPaparazziTest.kt`, `LogSessionScreenPaparazziTest.kt`) must be updated when layout changes are intentional.
- Avoid hardcoded colors/spacing—wrap content with `SevenTheme` and reuse design system components.

## Pre-PR Checks
`./gradlew :app:testDebugUnitTest :app:verifyPaparazziDebug :app:ktlintCheck` for UI changes; add `:app:connectedDebugAndroidTest` when touching platform-dependent flows.
