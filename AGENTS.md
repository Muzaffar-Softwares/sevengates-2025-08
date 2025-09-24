# Repository Guidelines

## Project Structure & Module Organization
- `app/` houses the Android module; `src/main/java` carries domain logic and Compose UI, while `res/` and the manifest track resources and configuration.
- Tests sit in `app/src/test/java`; reusable fixtures belong in `app/tests/fixtures`.
- Room schema snapshots live in `app/schemas`; refresh them whenever you add or migrate entities.
- Consult `docs/` for conventions, checklists, and ADRs; automation scripts, including `scripts/sync-roadmap.mjs`, live in `scripts/`.

## Build, Test, and Development Commands
- `./gradlew ktlintCheck` enforces Kotlin formatting rules.
- `./gradlew detekt` runs static analysis and architectural linting.
- `./gradlew testDebugUnitTest` executes the JUnit 5/Robolectric suite.
- `./gradlew jacocoTestCoverageVerification` keeps domain coverage at or above 70%.
- `./gradlew assembleDebug` builds a debuggable APK; add `./gradlew connectedAndroidTest` for device checks.

## Development Workflow
1. **Create a feature branch** from `main` using the `feature/<TASK-ID>-short-description` pattern.
2. **Write a failing test** (unit, integration, or UI) that captures the desired behaviour and prove it fails.
3. **Implement the minimal code** needed to make the new test pass while following Kotlin/Compose conventions.
4. **Run the full local gate** before committing:
   - `./gradlew ktlintCheck`
   - `./gradlew detekt`
   - `./gradlew testDebugUnitTest`
   - `./gradlew jacocoTestCoverageVerification`
   - `./gradlew assembleDebug`
5. **Commit with Conventional Commits**, including the task token (e.g. `feat(gates): add planner -- TASK-XYZ-001`).
6. **Open a PR** with the changelog/doc updates, test plan, and any required screenshots, ensuring CI is green.

## Coding Style & Naming Conventions
- Adopt the official Kotlin style (4-space indentation); `ktlint` is the source of truth.
- Compose functions stay short and descriptive (`PascalCase` composables, `camelCase` helpers); hoist state and keep models immutable.
- Use `Result` for domain error handling, prefer dependency injection for boundaries, and restrict `Timber` logs to debug builds.

## Testing Guidelines
- Practice strict TDD: add a failing test first, confirm the failure, then implement the minimal fix.
- Place JVM tests under `app/src/test/java`; pair schema changes with migration coverage and refreshed fixtures.
- Use Robolectric for UI logic and reserve `app/src/androidTest` instrumentation for flows that require device fidelity; re-run the local gate before review.

- Branch names follow `feature/<TASK-ID>-short-description`; keep changes scoped (~300 LOC).
- Use Conventional Commits with rationale plus the task token, e.g. `feat(schedule): add plyo exposure cap -- TASK-CORE-012`.
- Update `CHANGELOG.md` ("Unreleased") and any affected docs alongside code changes.
- PRs require the `TASK-...` reference, a concise summary, a test plan, and screenshots for UI updates; push only after lint, detekt, tests, coverage, and `assembleDebug` pass. Run `scripts/sync-roadmap.mjs` after merges or on Monday 06:00 UTC.

## Security & Agent Tips
- Never commit secrets, credentials, or personal data; scrub fixtures before publishing.
- Avoid interactive git commands and leave repository configuration untouched; rely on non-interactive Gradle tasks.
- Prefer semantic or `rg` searches when triaging code, and pause for an ADR if guidelines conflict.
