# CI and PR Rules (Derived from GitHub Workflows)

These rules summarize the repository's GitHub Actions workflows so contributors and AI agents can keep changes CI‑green and PR‑compliant.

## CI Requirements
- JDK 17, Gradle 8.9, Android SDK Platform 34 / Build Tools 34.0.0
- Before opening a PR to `main`, run locally:
  - `./gradlew ktlintCheck`
  - `./gradlew detekt`
  - `./gradlew testDebugUnitTest`
  - `./gradlew jacocoTestCoverageVerification` (domain ≥ 70% coverage)
  - `./gradlew assembleDebug`
  - `./gradlew connectedDebugAndroidTest` (same instrumentation suite as `connectedAndroidTest`; required on every PR)
- CI triggers on pull requests to `main` and ignores docs‑only changes.

## PR Validation
- PR title or body must contain a task token: `TASK-[A-Z]+-[0-9]+` (e.g., `TASK-REC-002`).
- Validator ignores `docs/**` and `**/*.md` changes (docs-only PRs are exempt from the token rule).

## Branching and Auto‑PRs
- Use `feature/<TASK-ID>-short-description` branch names.
- Avoid “wip” in the branch name if you want auto‑PR creation.
- Auto‑PR behavior on pushes to `feature/**`:
  - Base branch: `main`
  - Labels added: `auto-pr`, `needs-review`
  - Optional reviewers from repo var `DEFAULT_REVIEWERS`
  - Skips merge‑from‑main commits and WIP branches

## Roadmap Sync
- Scheduled weekly (Mon 06:00 UTC), on pushes to `main` (non‑docs), and when PRs are merged.
- Runs `scripts/sync-roadmap.mjs` and opens a PR if `docs/DEVELOPMENT_ROADMAP.md` changes.

## Agent Checklist
- Include a `TASK-...` token in PR title or body, except for docs-only PRs.
- Use `feature/<TASK-ID>-short-description` branches (avoid "wip" unless skipping auto‑PR).
- Keep CI green by running the full local task set above before completion.
- Use `gh pr create --base main` when creating PRs manually.
