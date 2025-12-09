# Testing Utilities Agent Guide

## Package Identity
- Shared test utilities/extensions for JVM/Robolectric tests.
- Provides dispatcher management and helpers to keep tests deterministic.

## Setup & Run
- Unit/Robolectric: `./gradlew testDebugUnitTest`
- Lint/analysis: `./gradlew ktlintCheck detekt`

## Patterns & Conventions
- Use `MainDispatcherExtension.kt` for coroutine tests; prefer `StandardTestDispatcher`.
- Keep new helpers small and composable; avoid introducing global state.
- Reuse fixture loader (`app/src/test/java/com/sevengates/fixtures/FixtureLoader.kt`) instead of manual file IO.

## Touch Points / Key Files
- Coroutine dispatchers: `MainDispatcherExtension.kt`
- Fixtures loader reference: `app/src/test/java/com/sevengates/fixtures/FixtureLoader.kt`

## JIT Index Hints
- Find dispatcher extension: `rg -n "MainDispatcherExtension" app/src/test/java`
- Find fixtures usage: `rg -n "FixtureLoader" app/src/test/java`

## Common Gotchas
- Avoid `TestCoroutineDispatcher`; stick to `StandardTestDispatcher`.
- Keep tests isolated/deterministic; inject clocks/random providers.
- Do not add Android/Compose dependencies here; keep helpers JVM-friendly.

## Pre-PR Checks (testing utilities scope)
- `./gradlew testDebugUnitTest ktlintCheck detekt`
