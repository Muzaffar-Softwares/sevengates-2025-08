# Development Checklist

Use this checklist for every task/PR. Keep PRs atomic (<300 LOC) and TDD-first.

Windows contributors run all commands from WSL 2 (Ubuntu 24.04) so the tooling can assume a POSIX shell.

## 0) One-time setup
- [ ] (Windows) Enable WSL 2 and install the Ubuntu 24.04 distro; execute all tooling inside that shell.
- [ ] JDK 17 installed
- [ ] Android SDK Platform 34 installed
- [ ] Generate Gradle wrapper (if missing):
```bash
gradle wrapper --gradle-version 8.9
```
- [ ] Enable local git hooks:
```bash
git config core.hooksPath .githooks
```

## 1) Before you start a task
- [ ] Create feature branch: `feature/<TASK-ID>-short-description`
- [ ] Re-read task acceptance criteria and fixtures
- [ ] Decide test type(s): unit, Robolectric, androidTest, migration
- [ ] Write failing tests first (place under `app/src/test` or `app/src/androidTest`)
- [ ] If schema changes: add migration test scaffold
- [ ] Add/verify fixtures under `app/tests/fixtures/**`

## 2) While implementing
- [ ] Implement minimal code to make tests pass (TDD)
- [ ] Keep single responsibility; split if touching many modules
- [ ] Follow coding conventions (see `README.md` §4 or `AGENTS.md`)
- [ ] Use Hilt/DI patterns where appropriate
- [ ] Use `Result` types for domain errors
- [ ] Use Timber only in debug builds

## 3) Local quality gates (must be green)
- [ ] Combined gate (ktlint, detekt, unit tests, coverage, Paparazzi):
```bash
./gradlew check
```
- [ ] Build app:
```bash
./gradlew assembleDebug
```
- [ ] Instrumentation tests (CI runs this on every PR; execute locally when behaviour depends on Android framework/device state):
```bash
./gradlew connectedDebugAndroidTest
```
- [ ] Settings accessibility audit: verify Profile settings toggles (text scale, high contrast, reduce motion, haptics, rest presets) behave and respect contrast guidance.

## 3a) Readiness gate scenario checklist (when task touches Gate Engine or session loop)
- [ ] Unit tests cover Gate Engine transitions for Green/Yellow/Red, including offline fallback to last-known readiness stamp.
- [ ] Auto-trim persistence verified when swapping sessions or resuming after a partial log.
- [ ] Safety guards tested so Yellow/Red swaps cannot reintroduce trimmed plyo/impact volume.
- [ ] WeekScorecard update tests assert trimmed vs skipped work messaging and readiness streak math.
- [ ] Snack follow-up scheduling tests confirm enqueue/cancel behaviour for Yellow/Red outcomes and bedtime suppression.

## 3b) Short-history guardrail checklist (Seedling/Growing data bands)
- [ ] RecommendationService tests cover Seedling (<6 weeks) and Growing (6-23 weeks) fixtures, asserting ramp multipliers, plyo caps, and `Recommendation.Provisional` copy tags.
- [ ] Telemetry assertions confirm `dataMaturityBand`, `provisional_reason`, and override analytics events emit as expected.
- [ ] Notification scheduler tests validate `history_expansion_reminder` creation, review checkpoints, and cancellation once the band upgrades to Mature.
- [ ] UX verification ensures "Provisional guidance" banners render for each persona with accessible alternatives (screen reader labels, contrast).

## 3c) Edge & recovery scenario checklist (see `docs/UX_EDGE_RECOVERY_SPEC.md`)
- [ ] Offline queue flows cover entry, flush, and conflict resolution states with deterministic retries; verify banners/toasts map to catalog IDs.
- [ ] Permission declines (notifications, health data) fall back to limited mode, surface correct copy, and emit `permission_declined` analytics payloads.
- [ ] Safety flag trims/swaps enforce Gate Engine rules, block unsafe overrides, and log `safety_deload_applied` / `safety_swap_enforced` events.
- [ ] Escalation triggers (repeat Reds, pain spikes, manual support request) pin banners, enqueue support payloads, and track `escalation_triggered`.

## 3d) BWS feature spec alignment (Milestones 15–19)
- [ ] Re-read relevant sections in `docs/seven_gates_bws_inspired_feature_spec_v_0.md` before implementing (IA §2, Logger §3, Progression §4–5, Equipment/Learn/Progress §6–8, Settings/Integrations/Referral §9–11, Rollout §19).
- [ ] Mirror acceptance criteria slices (A–G) with failing tests before code changes; keep linkage notes in PR description.
- [ ] Ensure analytics events (`set_log`, `lesson_complete`, `referral_shared`, etc.) include new properties defined in spec §16.
- [ ] Document feature flag usage and rollout guardrails per spec §19 in the PR checklist.

## 4) Commit
- [ ] Conventional Commit. Include a task token for code/test/config changes (e.g., `feat(db): add DayLog entity -- TASK-DB-001`). For docs-only commits (`docs/**`, `**/*.md`), no token is required and no new token should be minted.
- [ ] Pre-commit hook passes (runs ktlint, detekt, unit tests, and the coverage gate; doc-only commits skip Gradle checks)

## 5) Pull Request
- [ ] Fill `.github/PULL_REQUEST_TEMPLATE.md` sections:
  - [ ] Task ID, Summary, Test steps, Migration notes
  - [ ] Checklist: Unit tests added, CI passes, Changelog updated, Docs updated
- [ ] Update `CHANGELOG.md` (Unreleased)
- [ ] Update/ensure module README if applicable
- [ ] Attach test logs or screenshots where relevant
- [ ] Request review; CI must be green

## 6) After merge
- [ ] Close linked issues
- [ ] Move notes to docs if lessons learned

## 7) Release (high-level)
- [ ] Bump `versionCode`/`versionName` in `app/build.gradle.kts`
- [ ] Update `CHANGELOG.md` with release section
- [ ] Tag release
- [ ] Build signed artifact
- [ ] Verify DB migrations

## 8) CI expectations
- [ ] CI runs: ktlint, detekt, unit tests, coverage gate (70% domain), Paparazzi
- [ ] Emulator job executes `connectedDebugAndroidTest` on every PR

## 9) Security & privacy
- [ ] Default local-only; document data retention & deletion path
- [ ] Ensure sync (if enabled) uses encrypted transport

References: `docs/CONTRIBUTING.md`, `README.md` §4, `AGENTS.md`, `docs/seven_gates_bws_inspired_feature_spec_v_0.md`, `.github/PULL_REQUEST_TEMPLATE.md`, `.cursor/rules/`.
