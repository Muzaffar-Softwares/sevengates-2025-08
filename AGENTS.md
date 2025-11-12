# Repository Guidelines

## Project Structure & Module Organization
- `app/` houses the Android module; `src/main/java` carries domain logic and Compose UI, while `res/` and the manifest track resources and configuration.
- Tests sit in `app/src/test/java`; reusable fixtures belong in `app/tests/fixtures`.
- Room schema snapshots live in `app/schemas`; refresh them whenever you add or migrate entities.
- Consult `docs/` for conventions, checklists, and ADRs; automation scripts, including `scripts/sync-roadmap.mjs`, live in `scripts/`.

## Build, Test, and Development Commands
- Windows hosts run the project inside WSL 2 (Ubuntu 24.04) so the shell, scripts, and tooling match CI.
- Toolchain: JDK 17, Gradle 8.9, Android SDK Platform 34, Build Tools 34.0.0.
- `./gradlew ktlintCheck` enforces Kotlin formatting rules.
- `./gradlew detekt` runs static analysis and architectural linting.
- `./gradlew testDebugUnitTest` executes the JUnit 5/Robolectric suite.
- `./gradlew jacocoTestCoverageVerification` keeps domain coverage at or above 70%.
- `./gradlew assembleDebug` builds a debuggable APK; add `./gradlew connectedDebugAndroidTest` for device checks (same instrumentation suite as `connectedAndroidTest`, standardized on the debug variant).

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
- UI: Use Design System v1 wrappers (`SevenButton`, `SevenCard`, `SevenText`) and tokens from `theme.kt`; no inline Material styles for new UI.
- Accessibility: Min 48dp tap targets, meaningful content descriptions, respect system font scaling, verify with `./gradlew testDebugUnitTest` assertions.

## Testing Guidelines
- Practice strict TDD: add a failing test first, confirm the failure, then implement the minimal fix.
- Place JVM tests under `app/src/test/java`; pair schema changes with migration coverage and refreshed fixtures.
- Fixture-driven: Prefer JSON fixtures in `app/tests/fixtures/**` for gate/recommendation scenarios; load via `FixtureLoader` for deterministic tests.
- Use Robolectric for UI logic and reserve `app/src/androidTest` instrumentation for flows that require device fidelity; re-run the local gate before review.
- Compose instrumentation smoke tests live in `app/src/androidTest`; keep the Today screen journey covered and run `./gradlew connectedDebugAndroidTest` when UI behaviour changes or before release.
- Visual regression: Add Paparazzi/Roborazzi snapshots for new screens/components; regenerate on intentional UI changes with `./gradlew recordPaparazziDebug`.
- Tests must be deterministic: inject time/random providers, avoid real network and wall-clock calls.

- Branch names follow `feature/<TASK-ID>-short-description`; keep changes scoped (≤300 LOC). No `WIP` commits; squash/fixup locally.
- Use Conventional Commits with rationale plus the task token, e.g. `feat(schedule): add plyo exposure cap -- TASK-CORE-012`.
- Docs-only commits (`docs/**`, `**/*.md` changes only) omit the task token, e.g. `docs(roadmap): clarify M6 dependencies`. Mixed changes (code + docs/CHANGELOG) require the token, e.g. `feat(gates): add deload -- TASK-GATE-006`.
- Update `CHANGELOG.md` ("Unreleased") and any affected docs alongside code changes.
- PRs require the `TASK-[A-Z]+-[0-9]+` token in the title or body (docs-only PRs are exempt), a concise summary, a test plan, and screenshots for UI updates; push only after lint, detekt, tests, coverage, and `assembleDebug` pass. Run `scripts/sync-roadmap.mjs` weekly (Mon 06:00 UTC), after merges, and on non-docs pushes to `main`.

## Database (Room) Conventions
- Use explicit table names; stable primary keys; dates as `epochDay` (UTC) for logs.
- DAO methods are `suspend` and streams are `Flow` for observation; specify ordering and limits.
- No destructive migrations in production; bump `version`, export schema, and add explicit `Migration` objects. Add migration tests on version change.

## CI Expectations
- CI runs: ktlint, detekt, unit tests (incl. Robolectric as configured), Paparazzi, coverage gate (domain ≥70%), and connectedDebugAndroidTest on an emulator. Fail fast on violations; do not merge on red.

## Security & Secrets
- Do not commit secrets. Use `local.properties` locally and GitHub Actions Secrets in CI. Keep keystores/signing configs out of VCS; load via env/secret store. Prefer minimal permissions and document data flows.

## Architecture Decision Records (ADRs)
- Significant architectural decisions must be documented in `docs/adr/NNNN-title.md` using the [MADR format](https://adr.github.io/madr/).
- Write an ADR when: guidelines conflict, introducing new module boundaries, choosing between competing domain approaches, making migration/data model changes with long-term implications, or selecting technologies with lock-in risk.
- See `docs/adr/0001-adr-process.md` for the full template and workflow.

## Security & Agent Tips
- Never commit secrets, credentials, or personal data; scrub fixtures before publishing.
- Avoid interactive git commands and leave repository configuration untouched; rely on non-interactive Gradle tasks.
- Prefer semantic or `rg` searches when triaging code, and pause for an ADR if guidelines conflict (see ADR section above).
- GitHub returns 404 for private run logs unless you authenticate. Export a local `GITHUB_API_TOKEN` (read-only PAT) and run `scripts/fetch-github-actions-log.sh --url <run-or-job-url>` to pull logs without using the browser; keep the token out of version control.

## Testing Updates
- Compose instrumentation smoke coverage now lives under `app/src/androidTest`; run `./gradlew connectedDebugAndroidTest` when UI behaviour changes and before release builds.
- JVM coroutine tests should lean on `MainDispatcherExtension` (StandardTestDispatcher) and `app.cash.turbine` for Flow assertions instead of `TestCoroutineDispatcher`.
