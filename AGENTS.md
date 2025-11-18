# Repository Guidelines

This document is the canonical source of truth for all repo processes and policies; defer to it whenever other guidance conflicts.

## Using This Document
- Start with the quick-start checklist below before diving into individual sections.
- Each section title maps to a discipline (structure, workflow, testing, security, etc.); follow links or notes inside for deeper docs in `docs/**`.
- When in doubt, re-run the relevant Gradle gate from the tables and confirm the expectations in the matching section.

## Project Structure & Module Organization
- `app/` houses the Android module; `src/main/java` carries domain logic and Compose UI, while `res/` and the manifest track resources and configuration.
- Tests sit in `app/src/test/java`; reusable fixtures belong in `app/tests/fixtures`.
- Room schema snapshots live in `app/schemas`; refresh them whenever you add or migrate entities.
- Consult `docs/` for conventions, checklists, and ADRs; automation scripts, including `scripts/sync-roadmap.mjs`, live in `scripts/`.

## Build, Test, and Development Commands
- Windows hosts run the project inside WSL 2 (Ubuntu 24.04) so the shell, scripts, and tooling match CI.
- Toolchain: JDK 17, Gradle 8.9, Android SDK Platform 34, Build Tools 34.0.0.

| Command | Purpose | When to Run |
| --- | --- | --- |
| `./gradlew ktlintCheck` | Kotlin formatting gate (source of truth enforced by ktlint) | Before committing or when formatting changes land |
| `./gradlew detekt` | Static + architecture lint | Part of `check`, or standalone when touching boundaries |
| `./gradlew testDebugUnitTest` | JUnit/Robolectric JVM suite | Every feature; proves logic and Compose behaviour |
| `./gradlew jacocoTestCoverageVerification` | Ensures ≥70% domain coverage | After adding/altering domain logic |
| `./gradlew assembleDebug` | Produces installable debug APK | Before sharing builds or verifying install |
| `./gradlew connectedDebugAndroidTest` | Instrumentation/Compose smoke pass | On UI changes and before releases; matches CI |
| `./gradlew recordPaparazziDebug` | Regenerates Paparazzi/Roborazzi snapshots | Whenever UI snapshots intentionally change |

## Quick-Start Checklist
1. Confirm you are on WSL 2 + toolchain versions above; update SDK/Gradle as needed.
2. Create `feature/<TASK-ID>-short-description` from `main` (see Development Workflow).
3. Write a failing test or fixture first; prove it fails (see Testing).
4. Implement the minimal change, update docs/CHANGELOG, and refresh snapshots/Room schemas if applicable.
5. Run the full local gate: `./gradlew check`, `assembleDebug`, and `connectedDebugAndroidTest` when UI/platform behaviour changes.
6. Commit with the correct token, push only on green, and include the test plan/screenshots in the PR.

> **Harness timeout fallback:** If your CLI kills `./gradlew check` before it completes, run the split gates in this order instead: `./gradlew ktlintCheck`, `./gradlew detekt`, `./gradlew testDebugUnitTest`, and `./gradlew jacocoTestCoverageVerification`. Capture and share the results just as you would for the single aggregated command.

## Development Workflow
1. **Create a feature branch** from `main` using the `feature/<TASK-ID>-short-description` pattern.
2. **Write a failing test** (unit, integration, or UI) that captures the desired behaviour and prove it fails.
3. **Implement the minimal code** needed to make the new test pass while following Kotlin/Compose conventions.
4. **Run the full local gate** before committing:
   - `./gradlew check` (runs ktlint, detekt, unit tests, Jacoco coverage verification, and Paparazzi)
   - `./gradlew assembleDebug`
   - `./gradlew connectedDebugAndroidTest` (execute locally when device/Android platform behaviour changes; CI runs it on every PR)
   - The pre-commit hook automatically runs ktlint, detekt, unit tests, and the coverage gate for code changes while skipping docs-only commits.
5. **Commit with Conventional Commits**. For code/test/config changes, include the `TASK-[A-Z]+-[0-9]+` token (e.g. `feat(gates): add planner -- TASK-XYZ-001`). For docs-only commits (`docs/**`, `**/*.md`), no token is required and no new token should be minted.
6. **Open a PR** with the changelog/doc updates, test plan, and any required screenshots, ensuring CI is green.

## Coding Style & Naming Conventions
- Adopt the official Kotlin style (4-space indentation); `ktlint` is the source of truth.
- Compose functions stay short and descriptive (`PascalCase` composables, `camelCase` helpers); hoist state and keep models immutable.
- Use `Result` for domain error handling, prefer dependency injection for boundaries, and restrict `Timber` logs to debug builds.
- Domain layer must remain pure Kotlin with no Android framework deps; computations (e.g., ACWR) stay deterministic and side-effect free.
- UI: Use Design System v1 wrappers located under `app/src/main/java/com/sevengates/designsystem/components` (`SevenButton`, `SevenCard`, `SevenText`) plus tokens from `theme.kt`; no inline Material styles for new UI.
- Accessibility: Min 48dp tap targets, meaningful content descriptions, respect system font scaling, verify with `./gradlew testDebugUnitTest` assertions.

## Testing
### Principles
- Practice strict TDD: add a failing test first, confirm the failure, then implement the minimal fix.
- Keep tests deterministic: inject clocks/random providers, isolate file I/O, and avoid real network or wall-clock calls.

### JVM & Domain
- Place JVM tests under `app/src/test/java`; every schema change must ship with migration coverage plus refreshed fixtures.
- Use JSON fixtures in `app/tests/fixtures/**` (load with `FixtureLoader` in `app/src/test/java/com/sevengates/fixtures/FixtureLoader.kt`) for gate/recommendation scenarios so flows stay deterministic.
- Prefer `MainDispatcherExtension` (StandardTestDispatcher) and `app.cash.turbine` for coroutine/Flow assertions; avoid `TestCoroutineDispatcher`.

### UI & Instrumentation
- Use Robolectric for Compose/UI logic that can stay on the JVM; reserve `app/src/androidTest` for flows needing device fidelity.
- Compose smoke tests live under `app/src/androidTest`; cover the Today journey and run `./gradlew connectedDebugAndroidTest` whenever UI behaviour changes or before a release build.

### Visual Regression & Snapshots
- Add Paparazzi/Roborazzi snapshots for every new screen or component; regenerate on intentional UI updates with `./gradlew recordPaparazziDebug`.

## Branching, Commits, and PRs
- Branch names follow `feature/<TASK-ID>-short-description`; keep changes scoped (≤300 LOC). No `WIP` commits; squash/fixup locally.
- Use Conventional Commits with rationale plus the task token, e.g. `feat(schedule): add plyo exposure cap -- TASK-CORE-012`.
- Docs-only commits (`docs/**`, `**/*.md` changes only) omit the task token, e.g. `docs(roadmap): clarify M6 dependencies`. Mixed changes (code + docs/CHANGELOG) require the token, e.g. `feat(gates): add deload -- TASK-GATE-006`.
- Update `CHANGELOG.md` ("Unreleased") and any affected docs alongside code changes.
- PRs require the `TASK-[A-Z]+-[0-9]+` token in the title or body (docs-only PRs are exempt), a concise summary, a test plan, and screenshots for UI updates. Push only after lint, detekt, tests, coverage, and `assembleDebug` pass. Run `scripts/sync-roadmap.mjs` (keeps `docs/DEVELOPMENT_ROADMAP.md` in sync with merged/closed TASK IDs) weekly (Mon 06:00 UTC), after merges, and on non-docs pushes to `main`.

## Database (Room) Conventions
- Use explicit table names; stable primary keys; dates as `epochDay` (UTC) for logs.
- DAO methods are `suspend` and streams are `Flow` for observation; specify ordering and limits.
- No destructive migrations in production; bump `version`, export schema, and add explicit `Migration` objects. Add migration tests on version change.

## CI Expectations
- CI runs: ktlint, detekt, unit tests (incl. Robolectric as configured), Paparazzi, coverage gate (domain ≥70%), and connectedDebugAndroidTest on an emulator. Fail fast on violations; do not merge on red.

## Architecture Decision Records (ADRs)
- Significant architectural decisions must be documented in `docs/adr/NNNN-title.md` using the [MADR format](https://adr.github.io/madr/).
- Write an ADR when: guidelines conflict, introducing new module boundaries, choosing between competing domain approaches, making migration/data model changes with long-term implications, or selecting technologies with lock-in risk.
- See `docs/adr/0001-adr-process.md` for the full template and workflow.

## Security & Operational Hygiene
- Never commit secrets, credentials, or personal data; use `local.properties` locally, GitHub Actions Secrets in CI, and keep keystores/signing configs out of VCS.
- Favor minimal permissions and document how data flows through new features; if a guideline conflicts, pause for an ADR.
- Avoid interactive git commands and leave repository configuration untouched; rely on non-interactive Gradle/CLI workflows.
- Prefer semantic search (`rg`/IDE index) when triaging to avoid missing references during refactors.
- GitHub returns 404 for private run logs without auth—export a read-only `GITHUB_API_TOKEN` and run `scripts/fetch-github-actions-log.sh --url <run-or-job-url>` to pull logs locally; never check the token into source control.

