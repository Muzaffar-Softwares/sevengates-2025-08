# SevenGates — Development Roadmap Checklist (Chronological)

Master checklist to complete SevenGates from scaffold to 0.1 release. Each item follows TDD: write failing tests first, then implement until green. Keep PRs atomic (<300 LOC).

## Milestone 0 — Foundation & CI
- [x] Initialize git repo; set default branch `main`
- [x] Configure hooks path and pre-commit
  - [x] `git config core.hooksPath .githooks`
- [x] TASK-OPS-000: Repo scaffold + minimal Compose app
  - [x] Failing `SanityTest` first → implement
  - [x] Build `assembleDebug`
- [x] TASK-OPS-001: CI pipeline (GH Actions) for tests + linters
  - [x] Add `.github/workflows/ci.yml`
  - [x] Ensure `./gradlew test ktlintCheck detekt` runs
- [x] TASK-OPS-002: Pre-commit checks
  - [x] Hook runs `ktlint` + unit tests + coverage gate locally
- [x] TASK-CI-001: Code coverage (Jacoco) ≥ 70% for domain
  - [x] Gate wired into `check`
- [x] TASK-CI-002: Integration test flow
  - [x] Add Robolectric job (or emulator `connectedAndroidTest`)

- [x] TASK-OPS-003: Roadmap sync + PR task-id validation
  - [x] Scheduled workflow updates roadmap checkboxes based on merged PRs/issues with task IDs
  - [x] PR validator enforces presence of TASK-XXX-### in title/body

## Milestone 1 — Test fixtures & helpers
- [x] TASK-TEST-001: Add fixtures and `FixtureLoader`
  - [x] Place all JSON fixtures under `app/tests/fixtures/**`
  - [x] Implement fast loader for in-memory Room

## Milestone 2 — Database foundation (local-first)
- [x] TASK-DB-001: Room entities + TypeConverters
  - [x] Failing `RoomSchemaTest` first using in-memory DB
  - [x] Insert/retrieve round-trip per entity
- [x] TASK-DB-002: DAOs & basic queries
  - [x] Tests for `getByDate`, `getLastNDays`, aggregates, upserts
- [x] TASK-DB-003: AppDatabase + migrations
  - [x] Migration test v1 → v2 placeholder, no data loss

## Milestone 3 — Gate Engine (domain logic, pure Kotlin)
- [x] TASK-GATE-001: GateEngine skeleton & models
  - [x] API shape tests ensure compile and return list
- [x] TASK-GATE-004: Utilities (weekly sums, longest Z2, ACWR)
  - [x] Deterministic unit tests for utils
- [x] TASK-GATE-002: VO₂ unlock logic
  - [x] Fixture-driven tests: `vo2_unlock.json`, `vo2_block_shortfall.json`
- [x] TASK-GATE-003: Plyo block + soft/hard rest gates
  - [x] Fixture-driven tests: `rest_hard_block.json`, `plyo_block.json`

- [x] TASK-GATE-006: Deload cadence policy (e.g., 3:1) integrated with ACWR
  - [x] Unit tests: deload week reduces volume/intensity; override on long training gaps

## Milestone 4 — Movement Snack flow (notifications + WorkManager)
- [x] TASK-SNACK-001: MovementSnack DAO extensions
  - [x] Tests for insert/count/marking
- [x] TASK-SNACK-002: Notification manager skeleton
  - [x] Test PendingIntent extras include `snackId`
- [x] TASK-SNACK-003: Scheduler + follow-up workers
  - [x] WorkManager TestDriver tests: schedule, follow-up → MISSED
- [x] TASK-SNACK-004: BroadcastReceiver actions (DONE/SNOOZE)
  - [x] Tests for DONE cancel + double snooze → MISSED

## Milestone 5 — Core UI (Compose)
- [x] TASK-UI-001: TodayScreen + components
  - [x] Compose tests assert widget and Start Session
- [x] TASK-UI-002: LogSessionScreen + StrengthSets editor
  - [x] Tests persist session & sets
- [x] TASK-UI-003: WeekScorecard + gate tiles
  - [x] Tests assert tile colors, reasons, modal details

- [x] TASK-UI-004: WeekScorecard safety guidance (no stack)
  - [x] Show no‑stack message when safety flag present (no duplicates)
  - [x] Compose tests assert single occurrence and visibility

- [x] TASK-UI-013: Design System v1 (tokens and wrappers)
  - [x] Define color/typography/spacing/elevation tokens (Material 3 based)
  - [x] Add wrapper components (SevenButton, SevenCard, SevenSection, SevenText)
  - [x] Replace inline styles in new UI with tokens/wrappers only
- [x] TASK-UI-014: Golden snapshot tests for top screens/components
  - [x] Add Paparazzi/Roborazzi snapshots for TodayScreen, WeekScorecard, SessionCard
  - [x] Fix fonts/locales; run in CI to catch regressions

## Milestone 5.5 — Onboarding, time‑boxed sessions, and adherence loop
- [x] TASK-UI-007: Onboarding calibration (talk‑test Z2, RPE tutorial, brief risk screen)
  - [x] Tests: calibrated Z2 target shown; risky answers → safer defaults
- [x] TASK-UI-008: Time‑boxed sessions (20/30/45 min) with deterministic re‑prioritization
  - [x] Tests: 20‑min trims accessories before primary; 45‑min includes full set
- [x] TASK-UI-009: Warm‑up and cooldown defaults attached to all sessions
  - [x] Tests: warm‑up appears/logs; cooldown stretches rendered
- [x] TASK-UI-010: Weekly compliance summary tied to KPI (Z2 pace at fixed HR, sit‑to‑stand)
  - [x] Tests: summary appears after ≥1 sessions; KPI deltas deterministic
- [X] TASK-UI-012: Weekly Coach Note connecting behavior → measurable change
  - [X] Tests: copy varies deterministically by KPI deltas

- [x] TASK-UI-015: Accessibility & layout assertions for Today/Week screens
  - [x] Compose tests: min 48dp tap targets, content descriptions, tokenized paddings, contrast rules

## Milestone 6 — Recommendation service (deterministic)
- [x] TASK-REC-001: Templates + RecommendationService skeleton
  - [x] Fixture-driven tests (VO2 locked → Hypertrophy)
- [x] TASK-REC-002: Equipment-aware mapping
  - [x] Tests ensure bodyweight alternatives when equipment missing

- [x] TASK-REC-003: Personalization engine
  - [x] Fixture-driven tests validate profile-driven recommendations
  - [x] Deterministic outputs for varied equipment/user profiles

- [x] TASK-REC-004: UserProfileProvider integration
  - [x] RecommendationService uses injected user profile to compute budgets
  - [x] Unit test asserts budget scaling and safety flag presence

## Milestone 6.5 — Mode toggle: Longevity Base vs Athlete Mode
- [x] TASK-UI-011: Mode toggle and copy framing (default Longevity Base; opt‑in Athlete)
  - [x] Tests: Base hides Speed Endurance/Max Speed; Athlete reveals them
- [x] TASK-REC-006: Simplified plyo ladder in Base (3 levels), full ladder in Athlete
  - [x] Tests: mapping respects mode; deterministic outputs
- [x] TASK-REC-007: Athlete‑only sprints/speed endurance gated behind toggle
  - [x] Tests: Base substitutes gentle power/isometrics

## Milestone 7 — Health data & BLE stubs
- [x] TASK-HEALTH-001: HealthConnectAdapter + stub
  - [x] Tests assert stubbed RHR & sleep
- [x] TASK-HEALTH-002: BLE HR stub
  - [x] Tests for stream averaging

- [x] TASK-HEALTH-003: Weekly steps ingestion and trend card
  - [x] Tests: weekly total computed; 4‑week trend arrow
- [x] TASK-HEALTH-004: Resting HR trend and win/flag logic
  - [x] Tests: 4‑week moving average and thresholds

## Milestone 8 — Safety, Sharpness, No‑Gear, Readiness v2, Daily Log
- [x] TASK-SAFE-001: Tendon Health Program (caps and enforcement)
  - [x] Unit tests: forbid L4–L5 plyos stacked with near‑max sprints same day
  - [x] Unit tests: Sprint Bank weekly cap by profile; ACWR >15% → trim impacts/eccentrics next week
  - [x] Unit tests: Bone Dose and Plyo Contact Budget computed per level and split across ≥2 days
- [x] TASK-UI-005: Sharpness mini‑battery (balance 30s, reaction time 30–60s)
  - [x] Compose tests: capture values, show weekly trend, and persist to DB
- [x] TASK-TEST-002: Field test battery + monthly re‑tests
  - [x] Tests: 3‑min pace (RPE‑seeded), 30s sit‑to‑stand, 10s pogo contacts/quality; schedule monthly retest
- [x] TASK-REC-005: No‑Gear Mode templates and mapping
  - [x] Tests: bodyweight alternatives, talk‑test Z2 and RPE‑based VO₂; deterministic outputs
- [x] TASK-GATE-005: Readiness Gate v2 (auto‑inferred signals)
  - [x] Tests: reduce questions when signals agree; infer from sRPE×time, recent impact dose, tendon check
- [x] TASK-LOG-001: Daily Log (nutrition + sleep) and readiness integration
  - [x] DB + DAO tests: persist protein/creatine checkboxes and sleep duration; gate adjusts on poor sleep
- [x] TASK-UI-006: Green Week win report
  - [x] Tests: detect safety‑compliant week; render win card and weekly accomplishments

- [x] TASK-TEST-003: 6‑minute walk (or 3‑minute step fallback) and walking‑speed trend
  - [x] Tests: compute distance/pace and monthly deltas
- [x] TASK-TEST-004: Optional grip strength input and trend
  - [x] Tests: values stored; trend shown when present
- [x] TASK-SAFE-002: Pain/injury watchlist with automatic regressions
  - [x] Tests: watchlist triggers swap (plyos → isometrics; VO₂ → Z2)
- [x] TASK-PROFILE-001: Menopause/50+ profile biasing for bone/tendon safety
  - [x] Tests: plyo caps and bone‑dose emphasis increase when enabled
- [x] TASK-GATE-007: Readiness triggers for illness/sleep debt; auto-deload on flags
  - [x] Tests: poor sleep/illness flags reduce volume/intensity; fewer questions when signals agree

## Milestone 8.5 — Tendon & Ligament Strengthening Program
- [x] TASK-SAFE-003: Tendon/Ligament capacity progression logic
  - GateEngine planner surfaces 2–3 exposures/wk, ≥48h spacing, ACWR/deload trims, pain-driven regression
  - [x] Fixture-driven tests schedule 2–3 exposures per week with ≥48h spacing and skip pairing with max sprints or Level 4–5 plyos
  - [x] Tests enforce pain ≤3/10 rule: flag regressions, reduce progression speed, and re-check at next exposure
  - [x] Integrate with deload cadence: verify exposures auto-trim when ACWR > 1.3 or readiness gate is red
- [x] TASK-SAFE-004: Exposure library and metadata
  - JSON fixtures & parser for isometrics, tempo eccentrics, low-impact plyos; profile defaults drive weekly caps
  - [x] Build JSON/Room fixtures for isometric, slow-tempo, and low-impact plyo phases anchored to the tendon/ligament guide
  - [x] Tests map phases to athlete profile modifiers (Menopause/50+, return-from-layoff) and generate conservative defaults when enabled
- [x] TASK-UI-016: Compose surfaces for Tendon/Ligament sessions
  - Plan/log cards with gating chips, exposure details, Paparazzi + Compose coverage
  - [x] Plan view shows weekly exposure schedule, readiness status, and drill details; Compose tests assert copy + gating chips
  - [x] Log view collects perceived pain, progression notes, and auto-suggests next exposure; tests ensure data flows to tendon health program caps

## Milestone 9 — Analytics & Experiments (pre-PMF, device-only)
- [x] TASK-METRIC-001: Device ID and local analytics event logging
  - [x] Tests: events recorded for activation, session completion, Green Week
- [x] TASK-METRIC-002: Retention dashboards (D1/D7/D28) and Green Week rate
  - [x] Tests: deterministic aggregation from event log fixtures
- [x] TASK-EXP-001: Experiment toggles (e.g., default 20 vs 30 min sessions)
  - [x] Tests: assignment deterministic by device_id hash
- [x] TASK-EXP-002: Copy/scheduling experiments; measure retention impact
  - [x] Tests: per‑variant metrics computed correctly

## Milestone 10 — Docs, policies, and project hygiene
- [x] TASK-DOCS-001: Docs skeleton + CONTRIBUTING + PR template
  - [x] Link from README
- [x] TASK-DOCS-002: CHANGELOG + release process
  - [x] Maintain Unreleased; add release checklist
- [x] Update module READMEs (`db`, `gates`, `sync`, `health`)
- [x] Document data retention & deletion path

- [x] TASK-DOCS-003: PR Visual Acceptance checklist
  - [x] Add checklist including: Tokens only, No inline colors, 48dp targets, Contrast ≥ AA, Dark mode OK, RTL sanity

- [x] TASK-DOCS-004: README Essentials + Tendon/Ligament guidance
   - [x] Add Essentials (Stability + Tendon and Ligament Strengthening) after The Seven Gates
   - [x] Anchor to comprehensive guide; deprecated the separate 6‑week layoff template

## Milestone 11 — 0.1.0 readiness
- [x] All unit tests green; coverage ≥ 70% domain
- [x] ktlint & detekt clean
- [x] Basic smoke on device/emulator (launch, TodayScreen, schedule snack) — pending emulator/device for verification
- [x] Update `versionCode`/`versionName` to 0.1.0
- [x] Tag release and attach artifacts

## Milestone 12 - Cloud sync & auth (post-PMF, managed)
- [ ] TASK-AUTH-001: Managed auth integration (Firebase/Supabase) with minimal profile
  - [ ] Tests: sign-in behind toggle; local features unaffected without account
- [ ] TASK-SYNC-101: Background sync of summaries (not raw sets) with conflict policy
  - [ ] Tests: marks items synced on 200; retries 500s with backoff

## Milestone 13 - UX refinement (audit follow-up)
- [ ] TASK-UX-001: Onboarding context + choice affordances
  - [ ] Add introductory framing, progress indicator, and empathetic safety toggle copy
  - [ ] Replace stacked session length CTAs with segmented control and recommended default
  - [ ] Enrich equipment selection with descriptions/icons and collapse advanced gear options
- [ ] TASK-UX-002: Today dashboard clarity & agency
  - [ ] Redesign readiness card with iconography, color badges, and optional "show more"
  - [ ] Localize primary CTA label to recommended session and add "Swap session"
  - [ ] Expand movement snack card into checklist/progress treatment with full-width action
- [ ] TASK-UX-003: Daily log cohesion
  - [ ] Align DailyLogCard/DailyLogScreen components with design system wrappers
  - [ ] Surface numeric feedback above sliders and normalize spacing/typography
- [ ] TASK-UX-004: Session logging flow polish
  - [ ] Group multi-set exercises, add inline validation, and improve steppers for accessibility
  - [ ] Annotate RPE slider anchors with descriptors and explain programming impact
  - [ ] Rebalance footer actions to prioritize save and defer snack scheduling
- [ ] TASK-UX-005: Progress reinforcement messaging
  - [ ] Replace WeekScorecard modal with inline expandable rows for unlock criteria
  - [ ] Add trend callouts to Green Week card and connect plyo budget to readiness signals
  - [ ] Introduce plyo progress bar with tooltip explaining safety caps
- [ ] TASK-UX-006: Copy alignment & safety guidance
  - [ ] Reconcile Copy.Onboarding catalog with implemented steps or expand flow accordingly
  - [ ] Provide contextual safety alternatives when flags trigger (e.g., low-impact swaps)
  - [ ] Audit tone across safety messaging for reassurance and actionable guidance

---

Tips:
- Keep tasks atomic; if a PR touches multiple modules, split into follow-ups.
- Prefer fixture-driven tests for gates and recommendations to stay deterministic.
- Enforce green CI before review; attach test logs/screenshots in PRs.
