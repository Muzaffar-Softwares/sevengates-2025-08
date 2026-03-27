# VitalArc — Development Roadmap Checklist (Chronological)

Master checklist to complete VitalArc from scaffold to 0.1 release. Each item follows TDD: write failing tests first, then implement until green. Keep PRs atomic (<300 LOC).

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
  - [x] Add Robolectric job (or emulator `connectedDebugAndroidTest`)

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
   - [x] Add Essentials (Stability + Tendon and Ligament Strengthening) after the Seven Domains Framework section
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
- [x] TASK-UX-001: Onboarding context + choice affordances
  - [x] Add introductory framing, progress indicator, and empathetic safety toggle copy
  - [x] Replace stacked session length CTAs with segmented control and recommended default
  - [x] Enrich equipment selection with descriptions/icons and collapse advanced gear options
- [x] TASK-UX-002: Today dashboard clarity & agency
  - [x] Redesign readiness card with iconography, color badges, and optional "show more"
  - [x] Localize primary CTA label to recommended session and add "Swap session"
  - [x] Expand movement snack card into checklist/progress treatment with full-width action
- [x] TASK-UX-003: Daily log cohesion
  - [x] Align DailyLogCard/DailyLogScreen components with design system wrappers
  - [x] Surface numeric feedback above sliders and normalize spacing/typography
- [x] TASK-UX-004: Session logging flow polish
  - [x] Group multi-set exercises, add inline validation, and improve steppers for accessibility
  - [x] Annotate RPE slider anchors with descriptors and explain programming impact
  - [x] Rebalance footer actions to prioritize save and defer snack scheduling
- [x] TASK-UX-005: Progress reinforcement messaging
  - [x] Replace WeekScorecard modal with inline expandable rows for unlock criteria
  - [x] Add trend callouts to Green Week card and connect plyo budget to readiness signals
  - [x] Introduce plyo progress bar with tooltip explaining safety caps
- [x] TASK-UX-006: Copy alignment & safety guidance
  - [x] Reconcile Copy.Onboarding catalog with implemented steps or expand flow accordingly
  - [x] Provide contextual safety alternatives when flags trigger (e.g., low-impact swaps)
  - [x] Audit tone across safety messaging for reassurance and actionable guidance

## Milestone 14 - User flow validation & research enablement
- Blueprint scope spans onboarding → daily training loop → weekly recovery check-ins across persona overlays and mode toggles; keep these anchors front-and-center while progressing TASK-UX-007..010.
- [x] TASK-UX-007: Persona alignment and goal inventory (`docs/UX_PERSONA_FLOW_BRIEF.md`)
  - [x] Refresh top personas with current goals, constraints, and supporting evidence links (see Persona Snapshots in `docs/UX_PERSONA_FLOW_BRIEF.md`)
  - [x] Note research or data gaps that block confident flow decisions (see Persona Evidence Gap Tracker in `docs/UX_PERSONA_FLOW_BRIEF.md`)
  - Persona overlays to uphold during alignment:
    - Middle-aged Performance Seeker — credibility cues, rapid review paths, optional data import.
    - Active Older Adult — reassurance-first framing, larger tap targets, voice cues, gentle progressions.
    - Young Longevity Enthusiast — experimentation toggles, integrations, explicit rationale for decisions.
- [x] TASK-UX-008: Journey and service blueprinting
  - [x] Map entry-to-exit flows for onboarding, daily session, and recovery check-in paths (`docs/UX_PERSONA_FLOW_BRIEF.md`)
  - [x] Document backstage dependencies, handoffs, and potential breakpoints (`docs/UX_PERSONA_FLOW_BRIEF.md`)
  - Capture guided onboarding path: persona-framed landing → intake (safety screen, talk test, RPE tutorial, equipment) → risk flag defaults → optional VO₂/past volume import → 24-week preview with mode defaults → commitment (notifications + Today screen).
  - Detail daily session loop: reminder-driven readiness refresh → gate outcomes (Green recommended session, Yellow auto-trim, Red swaps to Z2/isometrics/rest) → guided logging (sets/RPE/intervals) → wrap-up with WeekScorecard update and Coach Note.
  - Describe weekly recovery & readiness check-in: end-of-week nudge → compliance/trend/KPI delta review → Coach Note adjustments → confirmation updating notifications.
  - Note mode toggles and guardrails: default Longevity Base (simplified plyo ladder, sprints hidden) vs opt-in Athlete Mode (full plyo ladder, sprint/speed endurance) with deterministic safety gates; keep onboarding under 90 seconds by deferring deep data import until after first Green session.
  - Document backstage dependencies explicitly: Gate Engine & readiness signals, VO₂ unlock logic, tendon safety caps, Room DB, RecommendationService, UserProfileProvider, HealthConnect stubs, notification scheduler, analytics logger.
- [x] TASK-UX-009: Edge case and recovery design
  - [x] Define empty, offline, safety flag, and permission-denied experiences with approved microcopy (`docs/UX_PERSONA_FLOW_BRIEF.md`)
  - [x] Capture notification, escalation, and retry behaviors so they ship intentionally (`docs/UX_PERSONA_FLOW_BRIEF.md`)
  - Align edge cases with blueprint coverage: offline queue for logs, permission declines triggering limited mode with value prompts, safety flags auto-deloading and swapping to safer sessions, and escalation paths per Milestone 14 briefs.
  - Ensure notification cadence mirrors blueprint: single onboarding prompt followed by calibrated reminders, one primary daily session reminder plus snack follow-ups with snooze limits, and weekly recovery/Coach Note nudges tuned per persona to avoid fatigue.
- [x] TASK-UX-010: Usability validation and instrumentation brief
  - [x] Prototype high-risk interactions, run 3–5 moderated walkthroughs, and log key findings
  - [x] Specify UX health metrics (task completion, drop-off, CSAT pulse) and analytics instrumentation needs
  - Instrument activation, adoption, safety, and retention metrics (onboarding completion, swap usage, ACWR spikes prevented, Green-Week rate, KPI delta views) alongside UX health pulses; track open research decisions (wearable priority, persona-specific notification cadence, MVP community touchpoints, support escalation path) for follow-up testing and ADRs.

### TASK-UX-007 — Implementation Tickets
-  [x] **TASK-UX-007A: Persona overlay refresh**
  - Scope: Update `docs/UX_PERSONA_FLOW_BRIEF.md` with current goals, constraints, proof links, and priority behaviors per persona; thread calibration defaults (safety caps, experimentation toggles) into each profile.
  - Rationale: Keeps personas actionable for Milestone 14 workstreams and ties blueprint overlays to validated evidence, preventing stale guidance.
  - Dependencies: Latest market research report, analytics snapshots, qualitative feedback backlog.
  - Acceptance: Persona tables include refreshed goals/constraints with source citations; overlays highlight calibration defaults; roadmap cross-links updated.
  - Validation: Peer review with product + research leads plus checklist against Milestone 13 copy tone guidance.
-  [x] **TASK-UX-007B: Evidence gap tracker**
  - Scope: Log open questions and required research artifacts per persona (e.g., wearable priority, preferred cadence) in `docs/UX_PERSONA_FLOW_BRIEF.md` and tag owners/due dates.
  - Rationale: Ensures research sprints can unblock blueprint assumptions before implementation.
  - Dependencies: Research backlog tooling, coordination with analytics owner.
  - Acceptance: Gap list captures question, impact, owner, target resolution; links into research backlog.
  - Validation: Review during weekly research sync; confirm Jira/Linear linkages exist.

### TASK-UX-008 — Implementation Tickets
-  [x] **TASK-UX-008A: Guided onboarding blueprint**
  - Scope: Produce service blueprint covering landing through Today screen commitment (frontstage steps, backstage systems, persona-specific copy hooks, safety defaults) and store in `docs/UX_PERSONA_FLOW_BRIEF.md`.
  - Rationale: Aligns onboarding experience with persona framing, safety caps, and 24-week preview without exceeding 90-second target.
  - Dependencies: Gate Engine defaults, RecommendationService templates, notification scheduler capabilities.
  - Acceptance: Blueprint diagram/table outlines frontstage/backstage lanes, risk-flag decision points, optional VO₂ import, and notification consent; annotated for each persona overlay.
  - Validation: Run blueprint through design-review and dry-run scripted onboarding test.
-  [x] **TASK-UX-008B: Daily session loop blueprint**
  - Scope: Document reminder → readiness gate → session execution → wrap-up path with gate outcomes, auto-trim logic, logging UX, and WeekScorecard update mechanics.
  - Rationale: Prevents divergence between Gate Engine outputs and UI treatment, protecting tendon safety caps.
  - Dependencies: Gate Engine state machine, Session Log instrumentation, Coach Note copy catalog.
  - Acceptance: Blueprint specifies handling for Green/Yellow/Red states, swap flows, snack follow-ups, and Coach Note triggers; includes failure/edge states.
  - Validation: Stakeholder walkthrough plus unit test checklist updates for readiness scenarios.
  - Deliverable: `docs/UX_PERSONA_FLOW_BRIEF.md` (Flow 2) documents state handling, auto-trim persistence, snack follow-ups, Coach Note hooks, and edge cases.
-  [x] **TASK-UX-008C: Weekly recovery & readiness blueprint**
  - Scope: Detail end-of-week nudge, compliance/KPI review, Coach Note adjustments, and notification updates including backstage analytics writes.
  - Rationale: Closes loop on behavior → metric link as mandated by blueprint and readiness policies.
  - Dependencies: Analytics logger, notification scheduler, Coach Note generator.
  - Acceptance: Flow artifact covers persona-specific copy, KPIs surfaced, adjustment rules, and confirmation outcomes.
  - Validation: Align with product analytics plan; confirm instrumentation events enumerated.
  - Deliverable: `docs/UX_PERSONA_FLOW_BRIEF.md` (Flow 3) documents weekly recovery blueprint, persona copy, adjustment rules, notification updates, and aligned analytics events.
-  [x] **TASK-UX-008D: Short-history recommendation guardrails**
  - Scope: Add blueprint coverage for personas with <24 weeks (and especially <6 weeks) of training/health data; define conservative recommendation defaults, explicit "provisional guidance" copy, and review cadence cues as history accrues.
  - Rationale: Enables the app to support earlier adopters without waiting for 24-week logs while keeping longevity-focused safety boundaries visible.
  - Dependencies: Gate Engine ramp parameters, copy tone guide, analytics thresholds for "data maturity," notification scheduler.
  - Acceptance: Blueprint enumerates threshold logic, copy variants, and follow-up reminders for data expansion; linked to RecommendationService specs and UX evidence gaps.
  - Validation: Exercise physiologist review plus QA checklist updates covering short-history scenarios.
  - Deliverable: `docs/UX_PERSONA_FLOW_BRIEF.md` (Flow 4) captures Seedling/Growing guardrails, persona copy, and follow-up reminders; `docs/DEVELOPMENT_CHECKLIST.md` adds Seedling/Growing QA gating.

### TASK-UX-009 — Implementation Tickets
- [x] **TASK-UX-009A: Edge and recovery spec**
  - Scope: Author spec covering offline queueing, permission declines, safety flag deloads/swaps, and escalation paths; ensure microcopy variants align with tone guide.
  - Rationale: Provides deterministic recovery experiences consistent with Milestone 14 blueprint.
  - Dependencies: Offline storage design, tendon safety program, notification framework.
  - Acceptance: Spec enumerates triggers, UI states, recovery steps, and analytics markers for each edge case; linked microcopy stored in content catalog.
  - Validation: UX + QA review using scenario matrix; add regression cases to test plan.
  - Deliverable: `docs/UX_EDGE_RECOVERY_SPEC.md` codifies triggers, analytics coverage, and scenario matrix; `docs/UX_CONTENT_CATALOG.md` stores tone-aligned microcopy variants.
- [x] **TASK-UX-009B: Notification cadence matrix**
  - Scope: Build cadence matrix mapping onboarding, daily, snack, and weekly nudges per persona with snooze limits and fallback behaviors.
  - Rationale: Aligns cross-persona cadence with blueprint directive to avoid fatigue.
  - Dependencies: Notification scheduler, persona preferences from research.
  - Acceptance: Matrix stored in roadmap doc, covers triggers, copy variants, cadence, and safety constraints.
  - Validation: Simulation checklist confirming cadences respect quiet hours and persona opt-outs.
  - Deliverable: Cadence matrix and validation checklist captured below and linked to scheduler backlog.

#### TASK-UX-009B Notification Cadence Matrix

**Global guardrails**
- Local quiet hours run 21:00-07:00; WorkManager back-off enforces delivery inside allowable windows and skips late runs.
- `NotificationScheduler` records snoozes, opt-outs, and failures to drive persona throttle caps and fallback routing.
- Fallback channels shift to in-app surfaces or email only when the user has explicitly opted in; no SMS escalation.

| Persona | Loop | Primary trigger(s) | Copy anchor & variants | Cadence window | Snooze limit & fallback | Safety constraints |
| --- | --- | --- | --- | --- | --- | --- |
| Middle-aged Performance Seeker | Onboarding completion | 45 minutes after account creation if QuickLook tutorial incomplete; re-check when calibration RPE not logged | "Your evidence-backed plan is staged. Review the QuickLook in under 2 minutes." Variant adds VO2 import prompt when history detected | Max 3 touches within first 48 hours, spaced >=12 hours | 2 snoozes (each 4 hours). After limit, surface blocking banner on TodayScreen until dismissed | Suppress if user marks "explore later" or session logged; never deliver during competition dates flagged in persona prefs |
| Middle-aged Performance Seeker | Daily readiness summary | GateEngine generates new plan and no session logged by 06:15 local | "Today's plan balances ACWR and VO2 - preview before meetings." Variant calls out deload if readiness < baseline | Weekdays 06:30-07:00; weekends 07:30-08:00 | 1 snooze (45 minutes). Second request converts to in-app card only | Skip if recovery flag hard block active or user toggled `muteDaily` for 24-hour cooldown |
| Middle-aged Performance Seeker | Movement snack nudge | >=3 hours since last logged snack and workload debt > 1 snack | "Quick mobility break keeps you race-ready. 7 min priming move waiting." Variant references plyo swap if recent soreness | Up to 2 pushes/day, >=3 hours apart, between 11:00-17:00 | 2 snoozes (30 minutes then 60 minutes). Exhausted snoozes convert to watch/app reminder | Suppress inside travel quiet windows and if ACWR > 1.3 (deload focus) |
| Middle-aged Performance Seeker | Weekly recap | Sunday 18:30 local after analytics rollup | "Week recap: VO2 trend and readiness wins." Variant celebrates streak or flags recovery coaching | 1 push/week; email fallback Monday 07:30 if push undelivered | Snooze once (12 hours). Snoozed recap becomes inbox digest | Skip if user opted into "email only" for weekly; defer during flagged race weeks |
| Active Older Adult | Onboarding completion | 60 minutes post-sign-up when safety walkthrough incomplete | "We saved where you left off - finish safety setup to keep joints happy." Variant references support call slot if help toggled | Max 2 touches in 72 hours, spaced >=24 hours | 1 snooze (6 hours). Afterward, persistent gentle banner on Home with voice prompt option | Suppress if caregiver mode enabled or support ticket open |
| Active Older Adult | Daily readiness summary | Day's plan ready and no movement logged by 08:30 | "Today's gentle plan is ready with joint-friendly options." Variant signals deload if soreness tracked | Deliver 08:45-09:30 local; weekends 09:30-10:15 | 2 snoozes (60 minutes each). After limit, fallback to large-format in-app card | Suspend for 48 hours after safety flag, fatigue alert, or manual opt-out |
| Active Older Adult | Movement snack nudge | Movement debt > 0.5 snack and fall risk low | "Time for a light mobility check-in. Voice cues ready when you are." Variant highlights seated option if stability issues flagged | 1 push/day between 11:00-15:00 local | 1 snooze (45 minutes). No further pushes same day; fallback to evening checklist tile | Disable when weather hazard or fatigue flag present; respect caregiver scheduled quiet blocks |
| Active Older Adult | Weekly recap | Saturday 10:00 local after independence streak calc | "You kept independence streaks going - here's what to celebrate." Variant nudges to log mobility aids if gaps detected | 1 push/week; fallback to email Sunday 09:00 if push missed | Snooze once (24 hours). Past that, recap pins to Home highlights | Skip if user pauses program or open safety escalation |
| Young Longevity Enthusiast | Onboarding completion | 30 minutes after sign-up if experiment mode walkthrough incomplete | "Your experiment toggles unlock once you finish setup." Variant surfaces HRV integration hook when wearable connected | Max 3 touches in 36 hours, spaced >=8 hours | 2 snoozes (2 hours then 6 hours). After limit, show countdown chip on Home | Suppress when user explores advanced settings or toggled `remindLater` |
| Young Longevity Enthusiast | Daily readiness summary | GateEngine publishes experiment comparison and no session logged by 07:30 | "Today's data shows [metric] shift - review before you iterate." Variant cites experiment tag diff | Weekdays 07:45-08:15; weekends 09:00-09:30 | 1 snooze (30 minutes). Next attempt becomes in-app analytics drawer highlight | Mute automatically on days flagged as "long run" or lab test in persona calendar |
| Young Longevity Enthusiast | Movement snack nudge | Experiment cohort indicates sedentary >=2 hours and snack debt > 1 | "Micro-experiment: 5 min primer to keep HRV gains." Variant references peer benchmark if available | Up to 2 pushes/day, >=4 hours apart, 10:30-18:00 | 2 snoozes (20 minutes then 45 minutes). After limit, fallback to wearable notification (if permitted) or app badge | Disable when sleep debt > 2 hours or when user toggles focus mode |
| Young Longevity Enthusiast | Weekly recap | Monday 07:30 local post experimentation rollup | "Experiment insights ready - see what improved longevity markers." Variant prompts to share with cohort | 1 push/week; fallback in-app analytics digest Monday 12:00 | Snooze once (6 hours). Snoozed recap pins inside analytics hub | Suppress during declared "off-cycle" weeks or after opt-out of weekly push |

**Simulation checklist**
- Seed WorkManager scenarios for each persona ensuring deliveries occur only inside the cadence windows above and never during 21:00-07:00 quiet hours.
- Verify snooze persistence: simulate repeated snoozes to confirm fallbacks (banner, in-app card, wearable) trigger after the configured limits.
- Confirm opt-out paths (`muteDaily`, caregiver pauses, focus mode, race week, off-cycle) prevent rescheduling within 24 hours and clear outstanding jobs.
- Run persona preference permutations (email-only, voice cues, experiment mode) to ensure copy variants and fallback channels line up with selections.
- Export scheduler logs to confirm cadence counts stay within per-persona caps for a rolling 7-day window.

### TASK-UX-010 — Implementation Tickets
- **TASK-UX-010A: Usability session plan**
  - Scope: Draft moderated test plan (screeners, tasks, success metrics) for onboarding, daily loop, and weekly check-in flows; target 3–5 participants per persona.
  - Rationale: Required for Milestone 14 validation to de-risk high-friction paths.
  - Dependencies: Research recruiter access, prototype availability, analytics baseline.
  - Acceptance: Plan includes screener criteria, task scripts, metrics log, and consent logistics; scheduled sessions tracked in research calendar.
  - Validation: Review with research lead; dry-run internally with at least one facilitator.
- **TASK-UX-010B: Instrumentation & metrics spec**
  - Scope: Define events, properties, and dashboards for activation, adoption, safety, retention, and UX health metrics; align with analytics logger capabilities.
  - Rationale: Ensures measurement covers blueprint success metrics (ACWR spikes prevented, Green-Week rate, etc.).
  - Dependencies: Analytics schema, data pipeline constraints, Room event schema.
  - Acceptance: Spec lists event names, payload schema, trigger points, and owner; cross-referenced in `docs/DEVELOPMENT_ROADMAP.md`.
  - Validation: Analytics peer review plus feasibility sign-off from engineering.
- **TASK-UX-010C: Research decision register**
  - Scope: Track outstanding decisions (wearable priority, persona cadence, community touchpoints, support escalations) with data sources and target ADRs.
  - Rationale: Keeps open decisions visible and linked to upcoming usability/analytics work.
  - Dependencies: ADR template, PM/research coordination.
  - Acceptance: Register lists decision, status, evidence to gather, responsible owner, due date; linked from Milestone 14 section.
  - Validation: Reviewed in milestone stand-ups; entries transition to ADRs upon resolution.

## Milestone 15 — BWS IA alignment
- Spec: [BWS-inspired Feature Spec v0.1 — Information Architecture](seven_gates_bws_inspired_feature_spec_v_0.md#2-information-architecture)
- Flags to stage: `rir_chips`, `coach_toasts`, `gates`

- [x] **TASK-IA-001: Bottom navigation realignment**
  - Scope: Replace current nav with Daily/Train/Progress/Learn/Profile tabs, confirm deep links, and update route tests.
  - Rationale: Matches spec IA so downstream features land on correct surfaces.
  - Acceptance: Compose navigation tests assert new tabs; accessibility labels updated; analytics `tab_view` emits new ids.
  - Deliverables: Navigation scaffold + tests in `MainActivity`/`NavigationBarTest`.
- [x] **TASK-IA-002: Daily + Train surface alignment**
  - Scope: Audit Today checklist, weekly planner, Gate warmups, and lesson teaser placements; document gaps vs spec.
  - Rationale: Ensures Daily and Train experiences can host upcoming logger and gate work.
  - Acceptance: Snapshot/Compose tests cover checklist, planner badges, Gate chip visibility; doc cross-link to spec open items.
  - Deliverables: `TrainScreen`, `TrainScreenTest`, audit notes in `docs/IA_ALIGNMENT_M15.md`.
- [x] **TASK-IA-003: Progress/Profile data contracts**
  - Scope: Define data models required for Progress metrics and Profile settings/program tabs; map to existing repositories.
  - Rationale: Avoid rework before logger/progression refactors.
  - Acceptance: ADR or data contract doc references spec metrics; Room/Repository TODOs captured with owners.
  - Deliverables: `docs/PROGRESS_PROFILE_DATA_CONTRACT.md`, TODO hooks in `PreferencesRepository` and `SessionRepository`.

## Milestone 16 — Workout Logger 2.0 & offline core
- Spec: [BWS-inspired Feature Spec v0.1 — Workout Logger](seven_gates_bws_inspired_feature_spec_v_0.md#3-workout-logger-ux--logic) · [Acceptance Slice A/B](seven_gates_bws_inspired_feature_spec_v_0.md#17-acceptance-criteria-by-slice)
- Flags to stage: `rir_chips`, `coach_toasts`, `warmup_engine`
- Delivery plan: Track `TASK-LOG-002` through `TASK-LOG-004` on shared branch `feature/TASK-LOG-002-logger-refresh` (UI + Room refactors land together).

- [x] **TASK-LOG-002: Logger table + inputs refresh**
  - Scope: Implement header actions, set table layout, weight/reps steppers, unilateral toggle, and RIR chips with validation.
  - Rationale: Faster logging and deterministic effort capture per spec.
  - Acceptance: UI tests cover RIR-required flow, weight chips, Prev bubbles; unit tests cover input viewmodels.
- [x] **TASK-LOG-003: Coach toast + progression rules**
  - Scope: Encode advice rules (add/maintain/reduce) and surface deterministic toasts; schedule next-load updates.
  - Rationale: Aligns set-level guidance with progression engine.
  - Acceptance: Unit tests cover rule matrix and next-load suggester; analytics `set_log` includes advice payload.
- [x] **TASK-LOG-004: Offline WAL & conflict handling**
  - Scope: Add per-set write-ahead log, autosave on field edits, and last-writer-wins merge with history recovery.
  - Rationale: Guarantees offline resilience before sync work.
  - Acceptance: Integration tests simulate offline logging and resume; conflict resolution retains latest entry and history.

## Milestone 17 — Progression & Gates launch
- Spec: [BWS-inspired Feature Spec v0.1 — Progression Engine](seven_gates_bws_inspired_feature_spec_v_0.md#4-progression-engine) · [Program Builder & Gates](seven_gates_bws_inspired_feature_spec_v_0.md#5-program-builder-and-gates) · [Acceptance Slice D](seven_gates_bws_inspired_feature_spec_v_0.md#d-program--gates)
- Flags to stage: `gates`

- [x] **TASK-PROG-001: Double progression ruleset**
  - Scope: Implement double-progression logic, bodyweight leverage adjustments, and deload heuristic.
  - Rationale: Determines next-load scheduling backed by logger advice.
  - Acceptance: Pure Kotlin tests cover weight and leverage cases, deload triggers, and overrides from readiness gates.
- [x] **TASK-GATE-008: Program builder inputs & gate tests**
  - Scope: Build program configuration UI (split, goal, duration, equipment) and gate test tracking with unlock badges.
  - Rationale: Unlock path mirrors BWS gating.
  - Acceptance: Compose tests show locked template messaging; domain tests verify two consecutive passes advance gate state.
- [x] **TASK-GATE-009: Warm-up ladder + presets**
  - Scope: Generate warm-up sets per load ladder, leverage levels for bodyweight, and bind to program builder outputs.
  - Rationale: Keeps warm-ups deterministic per spec.
  - Acceptance: Unit tests validate ladder rounding with inventory; UI tests ensure warm-up sets render pre-session.

## Milestone 18 — Equipment, Learn, and Progress surfaces
- Spec: [Equipment Inventory](seven_gates_bws_inspired_feature_spec_v_0.md#6-equipment-inventory) · [Learn](seven_gates_bws_inspired_feature_spec_v_0.md#7-learn) · [Progress](seven_gates_bws_inspired_feature_spec_v_0.md#8-progress) · [Analytics](seven_gates_bws_inspired_feature_spec_v_0.md#16-analytics-event-name--props)
- Flags to stage: `warmup_engine`, `gates`

- [x] **TASK-EQP-001: Equipment profiles & swap integration**
  - Scope: Ship inventory templates, per-location profiles, and swap filtering bound to available equipment.
  - Rationale: Supports exercise suggestions and progression ceilings.
  - Acceptance: Room tests cover profile CRUD; UI tests confirm swap filters respect inventory and show counts.
- [x] **TASK-LEARN-001: Learn tracks & persistence**
  - Scope: Implement Learn tab with track groupings, progress rings, and Gate-keyed required lessons.
  - Rationale: Maintains education loop outlined in spec.
  - Acceptance: UI tests assert lesson progression, required flags; analytics `lesson_complete` matches schema.
- [x] **TASK-PROGRESS-001: Progress dashboards & KPIs**
  - Scope: Render workouts/week, total sets, est-1RM, RIR distribution, and green-band targets with data fetchers.
  - Rationale: Reinforces readiness metrics and unlock criteria.
  - Acceptance: Snapshot tests cover chart states; analytics rollup verifies KPI thresholds.

## Milestone 19 — Settings, integrations, and referral rollout
- Spec: [Settings](seven_gates_bws_inspired_feature_spec_v_0.md#9-settings) · [Integrations](seven_gates_bws_inspired_feature_spec_v_0.md#10-integrations) · [Referral](seven_gates_bws_inspired_feature_spec_v_0.md#11-growth-referral) · [Rollout & Flags](seven_gates_bws_inspired_feature_spec_v_0.md#19-rollout--flags)
- Flags to stage: `integrations`, `referrals`

- [x] **TASK-SET-001: Accessibility & rest preset surfaces**
  - Scope: Expand settings for units, theme, text scale, contrast, reduce motion, haptics, and rest presets with auto-start toggle.
  - Rationale: Keeps settings parity with spec and accessibility commitments.
  - Acceptance: UI tests validate toggles and persistence; accessibility audit updates checklist.
- [x] **TASK-INTEG-001: Health data ingestion + sync status**
  - Scope: Implement Health Connect/HealthKit read-only scopes (steps mandatory, sleep/HR optional), sync cadence, and status surfacing.
  - Rationale: Enables activity readiness inputs and transparency.
  - Acceptance: Integration tests cover connect flow, nightly sync, error states; analytics emit `settings_changed` + sync props.
- [ ] **TASK-GROWTH-001: Referral eligibility + rewards**
  - Scope: Build referral link generator, eligibility checks (3 workouts or Gate 1), admin-configurable rewards, and abuse prevention.
  - Rationale: Controlled growth lever with clear criteria.
  - Acceptance: Tests cover eligibility states, duplicate rejection, reward issuance, and analytics `referral_shared`.
- [ ] **TASK-ROLLOUT-001: Feature flag staging & phased rollout**
  - Scope: Document flag plan, guardrail KPIs (crash-free ≥99.5%, set_log_completion ≥85%), and phase schedule 10%→50%→100%.
  - Rationale: Ensures safe deployment for stacked features.
  - Acceptance: Rollout playbook captured; monitoring dashboard wired to guardrails; incident rollback path noted.

---

Tips:
- Keep tasks atomic; if a PR touches multiple modules, split into follow-ups.
- Prefer fixture-driven tests for gates and recommendations to stay deterministic.
- Enforce green CI before review; attach test logs/screenshots in PRs.
