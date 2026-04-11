# Contributing

SevenDomains follows a test-first, documentation-driven workflow. Use this guide alongside the [Documentation Index](README.md) before opening or reviewing a pull request.

## Core Principles
- **TDD first:** write a failing unit/Robolectric/androidTest before touching production code.
- **Small, atomic PRs:** keep changes ≤ 300 LOC and limit scope to one task.
- **Deterministic domain:** inject clocks/randomness and keep the domain layer Android-free.
- **Quality gates are non-negotiable:** local lint, static analysis, tests, coverage, and `assembleDebug` must pass before review.
- **Security mindful:** never commit secrets or production credentials; scrub fixtures before publishing.

## Environment Setup
1. Install JDK 17 and Android SDK Platform 34 / Build Tools 34.0.0.
2. Point Gradle to the embedded wrapper (`./gradlew`).
3. Enable repo hooks so commits are blocked on lint/tests:
   ```bash
   git config core.hooksPath .githooks
   ```
4. Confirm the pre-commit hook runs `ktlintCheck`, `testDebugUnitTest`, and the Jacoco ≥ 70% gate for the domain layer.

## Working on a Task
1. Update `main` locally and branch using `feature/<TASK-ID>-short-description`.
2. Re-read acceptance criteria, fixtures, and related docs (roadmap, module READMEs).
3. Place new fixtures under `app/tests/fixtures/**` when needed.
4. Write a failing test first (unit, Robolectric, androidTest, or migration) and prove it fails.
5. Implement the minimum code required to make the new test pass.
6. Keep modules pure: database code stays in `db`, gate logic in `gates`, scheduling within `sync`, and health ingestion under `health`.

## Local Quality Gates
Run the full gate before every commit and again before requesting review:
```bash
./gradlew ktlintCheck
./gradlew detekt
./gradlew testDebugUnitTest
./gradlew jacocoTestCoverageVerification
./gradlew assembleDebug
./gradlew connectedDebugAndroidTest
```
The debug-variant instrumentation task invokes the same suite as `connectedAndroidTest` and is required for every PR.
Capture command output for the PR Test Plan.

## Commits & Branch Hygiene
- Use Conventional Commits (`type(scope): summary`).
- Append the task token for code/test/config changes: `feat(db): add DayLog entity -- TASK-DB-001`.
- Docs-only commits (`docs/**`, `**/*.md`) must omit task tokens and must not mint new ones.
- Squash/fixup locally—no WIP commits.

## Pull Requests
1. Fill `.github/PULL_REQUEST_TEMPLATE.md` completely (Task ID, Summary, Changes, Test Plan, Migration notes, Visual Acceptance).
2. Include unit/integration test evidence and attach screenshots or logs for UI changes.
3. Update `CHANGELOG.md` under **Unreleased** for any behaviour or schema change.
4. Refresh relevant docs: module README, roadmap, policies, or fixtures.
5. Ensure the PR title or body includes `TASK-[A-Z]+-[0-9]+` unless the change is docs-only.
6. Run `scripts/sync-roadmap.mjs` manually when you need to reconcile `docs/DEVELOPMENT_ROADMAP.md` with merged or closed task IDs.

## Reviews & Merges
- Provide context on trade-offs and follow-up work in the PR description.
- Address review feedback promptly; keep discussions in GitHub for auditability.
- Merge only when CI is green and the reviewer has accepted.
- After merge, close linked issues and validate that roadmap/fixtures remain accurate.

Need anything else? Start at [docs/README.md](README.md) or ask in the engineering channel before proceeding.
