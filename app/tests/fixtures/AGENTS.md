# Fixtures Agent Guide

## Package Identity
- Deterministic JSON fixtures for tests across gates/recommendations/users/etc. Used by JVM tests to avoid live data.

## Usage Patterns
- Load fixtures via `FixtureLoader` (`app/src/test/java/com/sevengates/fixtures/FixtureLoader.kt`); avoid manual file IO in tests.
- Keep fixtures small and focused on scenarios; prefer adding new files over overloading existing ones with unrelated cases.
- Match fixture folders to domains: e.g., `gates/`, `tendon/`, `users/`.

## Touch Points / Key Files
- Loader: `app/src/test/java/com/sevengates/fixtures/FixtureLoader.kt`
- Gate fixtures: `gates/rest_hard_block.json`, `tendon_baseline_acwr.json`, `vo2_unlock.json`, `vo2_block_shortfall.json`, `tendon_acwr_overload.json`, `plyo_block.json`
- Tendon fixtures: `tendon/exposure_library.json`
- User fixtures: `users/sample_user.json`

## JIT Index Hints
- List fixtures: `ls app/tests/fixtures` and `ls app/tests/fixtures/gates`
- Find fixture references: `rg -n "fixtures/" app/src/test/java`
- Locate loader usage: `rg -n "FixtureLoader" app/src/test/java`

## Common Gotchas
- Do not embed secrets or PII; scrub before adding.
- Keep JSON schema stable per test; avoid breaking existing consumers without updating tests.
- Prefer immutable fixtures; duplicate and modify for new scenarios instead of mutating shared ones.

## Pre-PR Checks (fixtures scope)
- `./gradlew testDebugUnitTest` (ensures fixture-dependent tests still pass)
