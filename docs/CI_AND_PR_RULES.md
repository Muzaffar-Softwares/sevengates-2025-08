# Current CI and PR Rules

These rules summarize the repository's current CI workflow and PR expectations so contributors and AI agents can keep changes CI-green and PR-compliant.

## CI Requirements
- JDK 17, Gradle 8.9, Android SDK Platform 34 / Build Tools 34.0.0
- Before opening a PR to `main`, run locally:
  - `./gradlew ktlintCheck`
  - `./gradlew detekt`
  - `./gradlew testDebugUnitTest`
  - `./gradlew jacocoTestCoverageVerification` (domain ≥ 70% coverage)
  - `./gradlew assembleDebug`
  - `./gradlew connectedDebugAndroidTest` (same instrumentation suite as `connectedAndroidTest`; run locally for UI/platform changes, and CI runs it nightly plus on PRs that touch Android app or CI-relevant files)
- GitHub Actions currently has one CI workflow at `.github/workflows/ci.yml`.
- CI triggers on pull requests to `main` and on a nightly schedule.
- Docs-only PRs skip the Gradle jobs in CI.

## PR Validation
- PR title or body must contain a task token: `TASK-[A-Z]+-[0-9]+` (e.g., `TASK-REC-002`).
- Docs-only PRs are exempt from the task-token requirement.
- This is a repository policy and PR template expectation, not a separate GitHub Actions validator workflow.

## Branching
- Use `feature/<TASK-ID>-short-description` branch names.
- Avoid `wip` branch names; keep PRs small and reviewable.

## Roadmap Sync
- Run `scripts/sync-roadmap.mjs` manually when you need to reconcile `docs/DEVELOPMENT_ROADMAP.md` with merged or closed task IDs.
- There is no separate GitHub Actions workflow that opens a roadmap sync PR automatically.

## Agent Checklist
- Include a `TASK-...` token in PR title or body, except for docs-only PRs.
- Use `feature/<TASK-ID>-short-description` branches.
- Keep CI green by running the full local task set above before completion.
- Use `gh pr create --base main` when creating PRs manually.
