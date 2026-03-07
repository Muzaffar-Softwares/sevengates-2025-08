# Repository Guidelines

This document is the canonical source of truth for all repo processes and policies; defer to it whenever other guidance conflicts.

## Project Snapshot
- Single Android app (Compose) using Kotlin, Gradle 8.9, JDK 17, and Android SDK Platform 34/Build Tools 34.0.0.
- Domain logic and UI live in `app/src/main/java`; design system wrappers live in `app/src/main/java/com/sevengates/designsystem/components`; resources sit in `app/src/main/res`.
- The config-driven microdose engine lives under `app/src/main/java/com/sevengates/domain/microdose` and loads rules from `app/src/main/assets/rules/mvp_rules_v2.json`.
- JVM/Robolectric tests are under `app/src/test/java`; fixtures sit in `app/tests/fixtures`; bash hook tests live in `app/src/test/bash/`; Room schemas are exported to `app/schemas`.
- Docs: checklists (`docs/DEVELOPMENT_CHECKLIST.md`), CI/PR rules (`docs/CI_AND_PR_RULES.md`), ADRs (`docs/adr/**`), templates (`docs/templates/**`); automation lives in `scripts/`.
- Fast navigation: `rg -n "<term>" app/src` for code and `rg -n "<term>" docs` for policy; module-specific guidance lives in `app/AGENTS.md`.

### Microdose MVP Alignment
- Treat `docs/SevenGates MVP Plan.md` as the implementation contract for the config-driven Today loop and Zone 5 microdose scope.
- For microdose work, keep behavior deterministic from persisted inputs + config (`app/src/main/assets/rules/mvp_rules_v2.json`) and bump config `app_version` when recommendation behavior changes.
- When changing microdose engine, recommendation persistence, or Today routing, update the corresponding domain tests (`app/src/test/java/com/sevengates/domain/microdose`), migration/data tests (`app/src/test/java/com/sevengates/db`), and Today/UI tests (`app/src/test/java/com/sevengates/ui`).

## Using This Document
- Start with the quick-start checklist below to align on environment, scope, and review gates.
- Each section title maps to a discipline (structure, workflow, testing, security, etc.); follow links or notes inside for deeper docs in `docs/**`.
- When in doubt, re-run the relevant Gradle gate from the tables and confirm the expectations in the matching section.

## Quick-Start Checklist
1. Confirm you are on WSL 2 (Ubuntu 24.04) with the toolchain versions listed under Build, Test, and Development Commands; update SDK/Gradle as needed.
2. Set up GitHub CLI: run `gh repo set-default Muzaffar-Softwares/sevengates-2025-08` if this is a fresh clone (see GitHub CLI Setup).
3. Create `feature/<TASK-ID>-short-description` from `main` or from another feature branch when stacking diffs (details in Branching, Commits, and PRs).
4. For non-trivial features (>=3 components, new screens, domain logic), draft a brief spec covering API contracts, data models, and edge cases (see `docs/templates/feature-spec.md` and ADR-0002).
5. Write a failing test or fixture first; prove it fails (see Testing).
6. Implement the minimal change, update docs/`CHANGELOG.md`, and refresh snapshots or Room schemas if applicable.
7. Run the full local gate: `./gradlew check`, `./gradlew assembleDebug`, and `./gradlew connectedDebugAndroidTest` whenever UI or platform behaviour changes.
8. Commit with the correct token; push only on green builds and include the test plan/screenshots in the PR.

> **Harness timeout fallback:** If `./gradlew check` times out in your CLI, run these gates individually instead: `./gradlew ktlintCheck`, `./gradlew detekt`, `./gradlew testDebugUnitTest`, `./gradlew jacocoTestCoverageVerification`. Capture their output as you would for the aggregate task.

## Project Structure & Module Organization
- `app/` houses the Android module; `src/main/java` carries domain logic and Compose UI, while `res/` and the manifest track resources and configuration.
- Tests sit in `app/src/test/java`; reusable fixtures belong in `app/tests/fixtures`.
- Room schema snapshots live in `app/schemas`; refresh them whenever you add or migrate entities.
- Consult `docs/` for conventions, checklists, and ADRs; automation scripts, including `scripts/sync-roadmap.mjs`, live in `scripts/`.

## Build, Test, and Development Commands
All development happens inside WSL 2 (Ubuntu 24.04) on Windows hosts to keep tooling aligned with CI. Use JDK 17, Gradle 8.9, Android SDK Platform 34, and Build Tools 34.0.0.

| Command | Purpose | When to Run |
| --- | --- | --- |
| `./gradlew ktlintCheck` | Kotlin formatting gate (ktlint is the source of truth) | Before committing or after formatting changes |
| `./gradlew detekt` | Static + architecture lint | Part of `check`, or standalone when touching boundaries |
| `./gradlew testDebugUnitTest` | JUnit/Robolectric JVM suite | Every feature; proves logic and Compose behaviour |
| `./gradlew jacocoTestCoverageVerification` | Ensures >=70% domain coverage | After adding/altering domain logic |
| `./gradlew assembleDebug` | Produces installable debug APK | Before sharing builds or verifying install |
| `./gradlew connectedDebugAndroidTest` | Instrumentation/Compose smoke pass | On UI changes and before releases; matches CI |
| `./gradlew recordPaparazziDebug` | Regenerates Paparazzi/Roborazzi snapshots | Whenever UI snapshots intentionally change |
| `bats app/src/test/bash/` | Bash tests for pre-commit hook | When modifying `.githooks/pre-commit` |

## GitHub CLI Setup
The GitHub CLI (`gh`) is used for creating PRs and interacting with GitHub. On first use in a fresh clone, configure it to recognize this repository:

```bash
gh repo set-default Muzaffar-Softwares/sevengates-2025-08
```

Verify the setup with `gh repo set-default --view` (should output `Muzaffar-Softwares/sevengates-2025-08`) or `gh pr list`. Without this, `gh` commands may fail with "Could not resolve to a Repository" errors even when authenticated.

## AI Agent GitHub Access (MCP/API)
AI coding agents (Kiro, Claude Code, Codex CLI, Factory Droid, etc.) need GitHub API access to push commits, create branches, and open PRs. This section documents the setup for WSL 2 environments.

### Token Requirements
Create a fine-grained PAT at GitHub > Settings > Developer settings > Personal access tokens > Fine-grained tokens:
- **Resource owner**: Select `Muzaffar-Softwares` (the organization, not your personal account)
- **Repository access**: All repositories (or select `sevengates-2025-08`)
- **Permissions**: Contents (Read and write), Pull requests (Read and write), Metadata (Read)

### Token Storage (WSL)
Store the token in `~/.profile` so login shells pick it up (agents often spawn login shells):

```bash
echo 'export GITHUB_PERSONAL_ACCESS_TOKEN=ghp_YOUR_TOKEN' >> ~/.profile
```

Do NOT store tokens in:
- Workspace config files (tracked by git)
- `~/.bashrc` alone (not sourced by all login shells)
- MCP/agent config files with hardcoded values

### MCP Configuration (Kiro)
For Kiro, configure the GitHub MCP server in the user-level config (`~/.kiro/settings/mcp.json`), not the workspace config:

```json
{
  "mcpServers": {
    "github": {
      "command": "wsl",
      "args": ["-e", "bash", "-lc", "npx -y @modelcontextprotocol/server-github"],
      "env": {},
      "disabled": false,
      "autoApprove": []
    }
  }
}
```

The `-lc` flag makes bash act as a login shell, sourcing `~/.profile` where the token lives.

### Troubleshooting
- **404 errors**: Token lacks org access. Ensure the token's resource owner is `Muzaffar-Softwares`.
- **Token not loaded**: Verify with `bash -lc 'echo $GITHUB_PERSONAL_ACCESS_TOKEN'`. If empty, add to `~/.profile`.
- **Wrong MCP package**: Use `@modelcontextprotocol/server-github` (npm), not `mcp-server-github` (wrong PyPI package).

## Research Guidelines (Exa + Ref MCP)
- Use this flow for external research; prefer internal sources first (docs/**, ADRs, `app/AGENTS.md`, and code via `rg -n "<term>" docs` / `rg -n "<term>" app/src`).
- Never paste proprietary code or secrets into external queries; describe errors or APIs instead.

### Priority Order
1. Search internal repo context first.
2. Exa `get_code_context_exa` with a precise, code-aware query.
3. Exa `web_search_exa` only if `get_code_context_exa` does not surface useful results or recency is needed.
4. Ref only when the user requests official docs, Exa results conflict or look stale, or after two unsuccessful external passes where documentation drift is suspected.

### Ref Usage Rules
- Use only `ref_search_documentation` to locate docs; never `search_docs` or `my_docs`.
- Open selected primary docs/quickstarts/API pages with `ref_read_url` when they materially clarify or validate details.
- Keep queries specific; favor several small, targeted queries over one broad query.
- Pull only what you need and note source URLs/versions when code depends on them.

### Operational Flow
1. Internal search -> Exa `get_code_context_exa`.
2. If unclear, Exa `web_search_exa` for targeted top sources.
3. If integration still fails or you need authoritative docs, Ref `ref_search_documentation` (specify library/framework and version when known) -> open with `ref_read_url`.
4. When code relies on doc details, annotate critical links/versions in comments or PR notes.
5. After two unproductive external passes, stop and surface the gap/ask for clarification.

## Development Workflow
1. **Verify you are NOT on `main`** before making any changes. Run `git branch --show-current` and confirm the output is a feature branch, not `main`. If on `main`, create or switch to a feature branch first.
2. **Create a feature branch** using the `feature/<TASK-ID>-short-description` pattern. Branch from `main` for standalone work, or from another feature branch when stacking diffs (see Branching, Commits, and PRs for guardrails).
3. **Draft a spec** (for non-trivial features): If the work involves >=3 components, new screens, domain logic changes, or schema migrations, write a brief spec using `docs/templates/feature-spec.md`. Review the spec before proceeding. Skip for bug fixes, single-file changes, or refactors with clear scope. See ADR-0002 for guidance.
4. **Write a failing test** (unit, integration, or UI) that captures the desired behaviour, and prove it fails. Use the spec (if written) to guide test scenarios and edge cases.
5. **Implement the minimal code** needed to make the new test pass while following Kotlin/Compose conventions.
6. **Run the full local gate** before committing:
   - `./gradlew check` (runs ktlint, detekt, unit tests, Jacoco coverage verification, and Paparazzi)
   - `./gradlew assembleDebug`
   - `./gradlew connectedDebugAndroidTest` (run locally when device or Android platform behaviour changes; CI runs it nightly and on PRs that touch Android app or CI-relevant files)
   - The pre-commit hook automatically runs ktlint, detekt, unit tests, and the coverage gate for code changes while skipping docs-only commits.
7. **Commit with Conventional Commits** using the task token rules below.
8. **Open a PR** with changelog/doc updates, a test plan, and any required screenshots, ensuring CI is green.

## Coding Style & Naming Conventions
- Adopt the official Kotlin style (4-space indentation); `ktlint` is the source of truth.
- Compose functions stay short and descriptive (`PascalCase` composables, `camelCase` helpers); hoist state and keep models immutable.
- Use `Result` for domain error handling, prefer dependency injection for boundaries, and restrict `Timber` logs to debug builds.
- Domain layer must remain pure Kotlin with no Android framework dependencies; computations (e.g., ACWR) stay deterministic and side-effect free.
- UI must use Design System v1 wrappers in `app/src/main/java/com/sevengates/designsystem/components` (`SevenButton`, `SevenCard`, `SevenText`) plus tokens from `theme.kt`; avoid inline Material styles in new UI.
- Accessibility: maintain >=48dp tap targets, meaningful content descriptions, respect system font scaling, and cover expectations with `./gradlew testDebugUnitTest` assertions.

## Testing
### Principles
- Practice strict TDD: add a failing test first, confirm the failure, then implement the minimal fix. When a spec exists (see ADR-0002), use it to identify test scenarios and edge cases - but TDD discipline remains unchanged.
- Keep tests deterministic: inject clocks/random providers, isolate file I/O, and avoid real network or wall-clock calls.

### JVM & Domain
- Place JVM tests under `app/src/test/java`; every schema change ships with migration coverage plus refreshed fixtures.
- Use JSON fixtures in `app/tests/fixtures/**` (load with `FixtureLoader` at `app/src/test/java/com/sevengates/fixtures/FixtureLoader.kt`) for gate/recommendation scenarios so flows stay deterministic.
- Prefer `MainDispatcherExtension` (StandardTestDispatcher) and `app.cash.turbine` for coroutine/Flow assertions; avoid `TestCoroutineDispatcher`.

### UI & Instrumentation
- Use Robolectric for Compose/UI logic that can stay on the JVM; reserve `app/src/androidTest` for flows needing device fidelity.
- Compose smoke tests live under `app/src/androidTest`; cover the Today journey and run `./gradlew connectedDebugAndroidTest` whenever UI behaviour changes or before a release build.

### Visual Regression & Snapshots
- Add Paparazzi/Roborazzi snapshots for every new screen or component; regenerate on intentional UI updates with `./gradlew recordPaparazziDebug`.

### Bash Testing (Pre-commit Hook)
- Bash tests for the pre-commit hook live in `app/src/test/bash/` using the bats-core framework.
- Install bats-core with `bash app/src/test/bash/install-bats.sh` or manually via npm/apt (see `app/src/test/bash/README.md`).
- Run bash tests with `bats app/src/test/bash/` before modifying the pre-commit hook.
- Use test helpers in `test_helper.bash` for git mocking and common assertions.
- Bash tests are not part of the Gradle build; run them manually when working on hook logic.

## Definition of Done (pre-PR)
- Work on a feature branch (never `main`) with specs drafted for non-trivial work.
- New or updated tests cover behaviour changes; refresh snapshots and Room schemas when touched.
- Local gates are green: `./gradlew check`, `./gradlew assembleDebug`, and `./gradlew connectedDebugAndroidTest` when UI/platform behaviour changes.
- Docs and `CHANGELOG.md` are updated as needed, with a PR/test plan ready before pushing.

## Branching, Commits, and PRs
- **Direct pushes to `main` are prohibited**; all changes must go through a feature branch and PR. This ensures CI validates every change before it lands.
- Branch names follow `feature/<TASK-ID>-short-description`; keep changes scoped (<=300 LOC). No `WIP` commits; squash/fixup locally.
- Use Conventional Commits with rationale plus the task token, e.g., `feat(schedule): add plyo exposure cap -- TASK-CORE-012`.
- Docs-only commits (`docs/**`, `**/*.md` changes only) omit the task token, e.g., `docs(roadmap): clarify M6 dependencies`. Mixed changes (code + docs/`CHANGELOG.md`) require the token, e.g., `feat(gates): add deload -- TASK-GATE-006`.
- Update `CHANGELOG.md` ("Unreleased") and any affected docs alongside code changes.
- PRs require the `TASK-[A-Z]+-[0-9]+` token in the title or body (docs-only PRs are exempt), a concise summary, a test plan, and screenshots for UI updates. Push only after lint, detekt, tests, coverage, and `assembleDebug` pass.
- Run `scripts/sync-roadmap.mjs` manually when you need to reconcile `docs/DEVELOPMENT_ROADMAP.md` with merged or closed TASK IDs.

## Database (Room) Conventions
- Use explicit table names; stable primary keys; dates as `epochDay` (UTC) for logs.
- DAO methods are `suspend`, and streams are `Flow` for observation; specify ordering and limits.
- No destructive migrations in production; bump `version`, export schema, and add explicit `Migration` objects. Add migration tests on version change.

## CI Expectations
- CI runs ktlint, detekt, unit tests (including Robolectric as configured), Paparazzi, the coverage gate (domain >=70%), and `connectedDebugAndroidTest` on an emulator for nightly builds and for PRs that touch Android app or CI-relevant files. Fail fast on violations and never merge on red.

## Architecture Decision Records (ADRs)
- Document significant architectural decisions in `docs/adr/NNNN-title.md` using the [MADR format](https://adr.github.io/madr/).
- Write an ADR when guidelines conflict, introducing new module boundaries, choosing between competing domain approaches, making migration/data model changes with long-term implications, or selecting technologies with lock-in risk.
- See `docs/adr/0001-adr-process.md` for the template and workflow.

## Security & Operational Hygiene
- Never commit secrets, credentials, or personal data; use `local.properties` locally, GitHub Actions Secrets in CI, and keep keystores/signing configs out of VCS. Scrub fixtures before publishing.
- Favor minimal permissions, document how data flows through new features, and pause for an ADR if a guideline conflicts.
- Avoid interactive git commands and leave repository configuration untouched; rely on non-interactive Gradle/CLI workflows.
- Prefer semantic search (`rg`/IDE index) when triaging code to avoid missing references during refactors.
- Escalate permissions whenever a command needs elevated access to run successfully.
- GitHub returns 404 for private run logs without auth; export a read-only `GITHUB_API_TOKEN` and run `scripts/fetch-github-actions-log.sh --url <run-or-job-url>` to pull logs locally. Never check the token into source control.

## Cursor Cloud specific instructions

### Environment

- **JDK 17** is installed at `/usr/lib/jvm/java-17-openjdk-amd64`. The VM also has JDK 21 but the project requires 17.
- **Android SDK** is installed at `/opt/android-sdk` with Platform 34 and Build Tools 34.0.0.
- Environment variables (`JAVA_HOME`, `ANDROID_HOME`, `ANDROID_SDK_ROOT`, `PATH`) are set in `~/.bashrc`. They are sourced automatically in interactive shells but may need explicit `export` in non-login shell invocations.
- `local.properties` (with `sdk.dir`) is gitignored and auto-created by the update script if missing.

### Services

This is a fully self-contained Android app with no external services (no backend, no Docker, no databases). All data uses Room (SQLite in-process) and DataStore. The only build dependency is the standard Android toolchain.

### Running checks

All commands from the "Build, Test, and Development Commands" table in this file work as documented. Key commands:

- `./gradlew ktlintCheck` — lint
- `./gradlew detekt` — static analysis
- `./gradlew testDebugUnitTest` — JVM/Robolectric unit tests
- `./gradlew jacocoTestCoverageVerification` — domain coverage gate (>=70%)
- `./gradlew assembleDebug` — produces debug APK at `app/build/outputs/apk/debug/app-debug.apk`

### Gotchas

- The Gradle daemon is disabled (`org.gradle.daemon=false` in `gradle.properties`), so each invocation forks a single-use process. First invocations are slow (~2-5 min for compilation).
- `connectedDebugAndroidTest` requires an Android emulator or connected device, which is not available in this cloud environment. Skip this task in cloud; CI handles it.
- Paparazzi snapshot verification (`verifyPaparazziDebug`) is part of `./gradlew check`. If you only need lint + tests + coverage, run the individual tasks from the harness timeout fallback list instead.
- JDK 21 is also installed on the VM; always ensure `JAVA_HOME` points to JDK 17 before running Gradle.
