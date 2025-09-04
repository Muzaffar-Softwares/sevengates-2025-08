# AI Agents Guide

This document defines how AI coding assistants (“agents”) work in this repository. It codifies workflow, guardrails, and expectations so changes remain reliable, traceable, and easy to review.

## Scope
- Audience: contributors and maintainers using AI agents to implement code, tests, docs, or automation.
- Impact: applies to all non-docs changes; docs-only changes are exempt from CI tests and PR task token rules.

## Sources of Truth (precedence)
- `.cursor/rules/*` — workspace rules and standards (authoritative for agents, if present)
- `docs/` — plans, ADRs, UX, curriculum, developer journal, checklist
- Agent guides (if present) — `CLAUDE.md`, `GEMINI.md` (agent-specific tips)

If documents conflict, prefer the most recent ADR in `docs/adr/` (if present). If no ADR exists, pause and escalate with a proposed resolution and open an ADR/docs follow-up.

## Golden Rules
- Test-Driven Development (TDD) is mandatory for production changes.
  - Write failing tests first; confirm they fail for the right reason.
  - Implement the minimal code to go green.
  - Refactor with tests green.
- Keep changes small and atomic (≤ ~300 LOC changed where practical).
- Never commit secrets, tokens, or proprietary data.
- Never modify git configuration or run interactive commands.
- Prefer non-interactive, deterministic build/test commands; avoid long-lived processes.

## Local quality gates (must pass before PR)
Toolchain: JDK 17, Gradle 8.9, Android SDK Platform 34, Build Tools 34.0.0.

Run these locally before opening or updating a PR (non-docs):
```bash
./gradlew ktlintCheck
./gradlew detekt
./gradlew testDebugUnitTest
./gradlew jacocoTestCoverageVerification
./gradlew assembleDebug
```

## Branching, commits, and PRs
- Branch names: `feature/<TASK-ID>-short-description` (avoid "wip").
- Conventional Commits. Focus messages on the “why”.
- PRs to `main` must include a `TASK-[A-Z]+-[0-9]+` token in the title or body (docs-only PRs are exempt).
- Pushes to `feature/**` may auto-create/update a PR with labels `auto-pr`, `needs-review`.
- After merges to `main` or weekly (Mon 06:00 UTC), `scripts/sync-roadmap.mjs` should be run to sync the roadmap.

## TDD workflow (for agents and humans)
1) Discovery (read-only): locate relevant code via semantic search; scan tests and implementations.
2) Define behavior: add failing tests under `app/src/test/java/...` (JUnit 5). For DB schema/migrations, add appropriate migration tests.
3) Run tests: confirm they fail for the intended reason.
4) Implement minimal production code to make tests pass.
5) Iterate red → green until behavior is covered; then refactor with tests green.
6) Run the local quality gates.
7) Commit with a clear Conventional Commit message explaining the reason for the change.
8) Open/refresh PR with the `TASK-...` token and a brief test plan.

## Project specifics
- Language: Kotlin; UI: Jetpack Compose; Tests: JUnit 5.
- Minimum SDK 24; Target SDK 34.
- Primary unit test task: `testDebugUnitTest`.
- Follow `docs/CODING_CONVENTIONS.md` and `docs/DEVELOPMENT_CHECKLIST.md`.

## Database changes
- For Room/DB schema updates, add migrations and tests validating both forward migration and data integrity.
- Keep schema files updated under `app/schemas/...` as required by Room.

## Code search and edits (agent etiquette)
- Prefer semantic search first; add targeted exact searches as needed.
- Batch read-only lookups in parallel to reduce latency.
- Use ripgrep (`rg`) or dedicated search tooling; avoid `grep` in shells.
- Use non-interactive commands; always quote paths containing spaces.
- Do not run long-lived dev servers in CI runs.
- Keep edits minimal and focused; avoid reformatting unrelated code.

## Status updates (for agents)
- Provide brief progress notes (1–3 sentences) before tool batches and before ending a turn.
- Maintain a short TODO plan for medium/large tasks. Mark items completed as soon as they’re done and set the next item in progress.
- Do not pause for approvals unless blocked by missing information.

## Git operations (guardrails)
- Stage only relevant changes; avoid accidental commits of unrelated files.
- Never use interactive git commands (e.g., `git add -i`, `rebase -i`).
- Do not change git config.
- If pre-commit hooks modify files, amend the commit to include them.
- Do not push to remotes unless requested or part of the PR flow.

## Pull requests
- Include a concise summary focusing on the “why,” not just the “what.”
- Include a test plan: which tests were added/modified and how to validate locally.
- Docs-only PRs are exempt from CI and the `TASK-...` token requirement.
- Keep PRs small and focused; split changes if needed.

Example PR body:
```md
## Summary
- Briefly explain the problem and the solution (why it matters)

## Test plan
- Commands run locally
- New/updated tests and coverage notes

## Notes
- Risks, follow-ups, or rollout considerations
```

## Security and privacy
- Never include tokens, credentials, or PII in code, logs, or PRs.
- Scrub or mock sensitive data in tests.

## Docs-only changes
- CI ignores changes under `docs/**` and `**/*.md`.
- PR task token not required for docs-only PRs.

## Quick checklist
- [ ] Failing test exists and fails for the right reason
- [ ] Minimal code added to pass the test
- [ ] All local checks green (lint, detekt, unit tests, coverage, assemble)
- [ ] Refactor with tests green
- [ ] Conventional Commit, small PR, clear summary/test plan

---
If anything in this guide becomes outdated, open a docs PR to update `AGENTS.md` and reference the relevant files (e.g., `docs/CODING_CONVENTIONS.md`, `docs/DEVELOPMENT_CHECKLIST.md`).