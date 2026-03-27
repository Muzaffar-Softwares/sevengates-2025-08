# Changelog

All notable changes to this project will be documented in this file.

The format is based on Keep a Changelog.

## Unreleased
### Changed
- TASK-BRAND-001: Rebranded public-facing product copy from SevenDomains to VitalArc
  - Updated the Android launcher label to `VitalArc`
  - Rewrote onboarding hero messaging to use the VitalArc brand and the Seven Domains Framework wording
  - Refreshed README and product-facing docs to remove old public brand references while keeping technical identifiers unchanged
- TASK-UX-018: Reframed Foundation as a lighter primer for busy adults
  - Reduced the default Foundation surface from a fixed 7-drill routine to a prioritized primer flow
  - Prioritized hip hinge, balance, and spine drills for the main surfaced experience
  - Added recovery and session-aware Foundation selection modes for Today and strength logging flows
- TASK-REC-010: Added a first longevity-focused exercise expansion to the shared catalog
  - Added Chair Sit-to-Stand, Supported Step-Up, Half-Kneeling to Stand, Tandem Walk, Suitcase Carry, and Pallof Press
  - Surfaced the new low-equipment longevity movements in recommendation templates while preserving Bird Dog coverage for no-equipment users
  - Expanded swap filter coverage so the new bodyweight, band, and dumbbell options are reflected in equipment-aware counts
- TASK-REC-009: Centralized the app's shared exercise metadata
  - Added a single exercise catalog for canonical exercise names, equipment requirements, and swap tags
  - Rewired recommendation templates, swap filter summaries, and Today preview strength recipes to consume the shared catalog
  - Added spec and regression tests to keep the exercise surfaces aligned as the catalog grows
- TASK-CI-016: Align CI workflow and contributor guidance with the current automation setup
  - Expanded CI's Android-change filter to include workflow and connected-test runner updates
  - Removed dead docs-only workflow steps and the unused JaCoCo report generation step
  - Updated AGENTS, README, and contributing docs to reflect the single CI workflow and manual roadmap sync process
- TASK-UX-017: Removed redundant Session RPE card from Log Strength Session screen
  - Removed RpeCard composable and SessionLoggerRpeCard from UI
  - Removed perceivedExertion field from Session entity and SessionLogDraft
  - Removed updateSessionRpe function from AppViewModel
  - Updated Room database schema to version 18 with destructive migration fallback
  - Updated all tests to remove RPE-related assertions and test data
  - Requirements: 1.1, 1.2, 2.1, 2.2, 2.3, 2.4, 2.5

### Added
- TASK-UX-018: Added exercise demo catalog scaffolding and authoring guidance
  - Added an asset-backed exercise demo manifest for Foundation and strength exercises
  - Added reusable demo card UI with video, poster, and metadata-only fallback states
  - Added recording and validation guidance for self-shot demo clips in `docs/EXERCISE_DEMO_GUIDELINES.md`
- TASK-REC-008: Added Bird Dog to the app's exercise catalog
  - Added Bird Dog to strength and hypertrophy recommendation templates so it appears in generated sessions
  - Added Bird Dog to the bodyweight swap library so equipment-aware filter counts reflect the new option
  - Added regression tests covering recommendation output and swap filter counts
- TASK-SEV-023: Onboarding height input now supports centimeters and feet with range validation
  - Added `HeightConverter` utility for cm/ft conversions at onboarding UI boundaries
  - Added `HeightValidator` for accepted range validation (100-250 cm / 3.3-8.2 ft)
  - Enhanced onboarding Height card with a cm/ft segmented control and imperial conversion
  - Added validation messaging on invalid height input and enforced valid-height gating for About You continue CTA
  - Added domain and UI tests for conversion, bounds validation, and onboarding behavior
- TASK-ONBOARD-002: Onboarding weight input with decimal precision and unit selection
  - Added WeightConverter utility for kg/lbs conversion with two decimal precision
  - Added WeightValidator for weight range validation (20-300 kg / 45-661 lbs)
  - Added UnitToggle component for kg/lbs selection
  - Enhanced WeightInputCard to support decimal input and unit conversion
  - Added unit preference persistence through onboarding completion
  - Added property-based tests for decimal truncation, unit conversion round-trip, range validation, and preference persistence
  - Requirements: 1.1, 1.2, 1.3, 1.4, 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 3.3, 3.4, 4.1, 4.2
- TASK-FOUND-001: Foundation drill selector and persistence layer
  - Added FoundationDrillSelector with fixed 7-category order (BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE)
  - Added BalanceLogEntity and BalanceLogDao for balance performance tracking
  - Added Foundation progress keys to PreferencesRepository for level/streak tracking
  - Added property-based tests for drill count invariant, category order, and level-matched drills
  - Room database migrated to version 15 with balance_logs table
  - Requirements: 1.1, 1.2, 1.3, 3.3, 4.1, 4.2, 6.2

### Fixed
- SEV-37: Wired onboarding equipment selection into recommendations and added a Custom setup path
  - Added a visible Custom setup option that expands the detailed equipment inventory during onboarding
  - Persisted the selected inventory at onboarding completion instead of dropping it after the UI flow
  - Derived recommendation filters and session draft exercises from saved custom equipment selections
  - Added onboarding UI and ViewModel tests covering the Custom path and equipment-aware exercise drafting

### Changed
- TASK-PROCESS-001: Adopted hybrid spec-TDD development workflow
  - Added ADR-0002 documenting the decision to combine spec-driven planning with TDD execution
  - Created feature spec template at `docs/templates/feature-spec.md`
  - Updated AGENTS.md Quick-Start Checklist, Development Workflow, and Testing Principles to incorporate spec phase for non-trivial features

### Fixed
- TASK-UX-016: Restored WeekAtAGlanceCard to TodayScreen after microdose insertion regression
  - Card was accidentally removed when MicrodoseReadinessCard and related cards were added
  - weekSummary computation was still running with no consumer (wasteful)
  - Card now displays after microdose cards and before ReadinessCard
- TASK-UX-013: InlineHelpIcon now meets accessibility requirements
  - Tap target increased from 24dp to 48dp via minimumInteractiveComponentSize()
  - Added meaningful contentDescription "Help for {term}" for TalkBack users
- TASK-UX-009: Onboarding flow now advances through all steps instead of completing immediately
  - Hero screen CTA advances to CONFIGURATION step instead of completing onboarding
  - Configuration screen CTA advances to TODAY_PREVIEW step
  - Only TODAY_PREVIEW screen "Commit & Continue" CTA completes onboarding
  - Session length, equipment, and safety choices are no longer skipped

### Added
- TASK-ONBOARD-001: Foundation stability drill catalog for onboarding
  - Added FoundationDrill library covering 7 categories across 3 levels with progress tracking scaffolding
  - Updated onboarding copy and README to reference Centenarian Decathlon goals and baseline assessment inputs
- TASK-UX-014: Final integration and accessibility verification completed
  - All non-optional UX reimagined tasks verified (Tasks 9-13)
  - Full test suite passes: ktlintCheck, detekt, testDebugUnitTest
  - assembleDebug builds successfully
  - Feature branches pushed: TASK-UX-009, TASK-UX-010, TASK-UX-011, TASK-UX-013
- TASK-UX-013: Contextual help system and Gate Engine rationale drawer
  - Added InlineHelpIcon component for technical terms with tooltip display
  - Added GateRationaleDrawer component showing Gate Engine recommendation rationale
  - Drawer shows plain-language explanations of ACWR, sleep, and tendon load impacts
  - Includes safety policy references and deload cadence information
  - Both components support dismissal on outside tap and optional "Learn more" navigation
  - Requirements: 12.1-12.5, 15.1-15.5
- TASK-UX-011/012: Verified safety messaging and RPE feedback loop implementations
  - Confirmed safety warnings maintain alternative action recommendations (Copy.Onboarding.cautionAlternatives)
  - Verified Plyo Budget exceeded shows low-impact plyometric substitutions
  - Verified safety messages use positive language from Copy.Cards.Safety
  - Confirmed RPE logging displays explanatory text about impact (RpeImpactExplanation)
  - Verified "We will tune next session volume based on this" microcopy
  - Confirmed RPE slider with anchor labels at 1, 5, 10
  - Requirements: 10.1-10.5, 13.1-13.5
- TASK-UX-010: WeekScorecard inline expansion verification
  - Added additional tests verifying gate tile inline expansion shows "What you did" and "What's next" sections
  - Verified progress indicators are maintained when tiles are expanded
  - Confirmed existing implementation meets Requirements 7.1-7.5
- TASK-UX-009: Onboarding hero screen and Today preview
  - Added hero screen with longevity value proposition, time commitment messaging, and "what happens next" explanation before configuration
  - Added Today preview screen showing personalized dashboard preview with 24-week milestone markers and safety badge
  - Introduced `OnboardingStep` enum to manage multi-step onboarding flow (HERO, CONFIGURATION, TODAY_PREVIEW)
  - Updated progress indicator to show step 0 for hero screen
  - Added Copy.Onboarding.Hero and Copy.Onboarding.TodayPreview for new screen content
  - Session length defaults to 30 minutes with recommendation tip as per Requirement 11.1
- docs(agents): Refine AGENTS.md with ADR process, Design System v1, snapshot testing, accessibility, and fixture-driven testing guidelines
  - Created `docs/adr/0001-adr-process.md` documenting MADR-based ADR workflow with template and triggers
  - Added Design System v1 wrappers (`SevenButton`, `SevenCard`, `SevenText`) and token usage to coding conventions
  - Added Paparazzi/Roborazzi snapshot testing guidance for visual regression
  - Added accessibility requirements (48dp tap targets, content descriptions, font scaling)
  - Emphasized fixture-driven testing approach for gate/recommendation scenarios
  - Clarified docs-only commit pattern with examples
- TASK-UI-001: Enable vertical scrolling in TodayScreen
  - Added `verticalScroll` modifier to TodayScreen to enable scrolling when content exceeds screen height
  - Maintained backward compatibility with existing test overloads
- TASK-SET-001: Accessibility & rest preset surfaces
  - Added Profile settings surface with units, theme, text scale, accessibility toggles, rest presets, and auto-start rest controls backed by DataStore.
  - Covered settings persistence in `AppViewModelTest` and Profile Compose interactions with new UI tests.
- TASK-EQP-001: Equipment inventory & swap filters
  - Added Room entity/DAO for equipment profiles with migration v11 and schema snapshot.
  - Seeded default templates and surfaced swap filter chips on Today screen driven by inventory-aware calculator.
- TASK-LEARN-001: Learn tracks & persistence
  - Introduced lesson progress table, repository, analytics logging, and Compose Learn tab with progress rings.
  - Added unit tests for persistence and Compose coverage for required lessons.
- TASK-PROGRESS-001: Progress dashboards & KPIs
  - Built progress repository aggregating workouts/week, sets, 1RM estimates, and RIR distribution with analytics rollup.
  - Delivered Progress screen (Compose + Paparazzi) and tests to validate metrics wiring.
- TASK-MAINT-001: Enable Parcelize for onboarding navigation state
  - Apply the Kotlin Parcelize compiler plugin in the app module build script
  - Mark onboarding UI state and equipment options as `Parcelable` so they survive process recreation
- TASK-UX-006: Copy alignment & safety guidance
  - Reorganized onboarding progress copy with dynamic step labels, safety-mode messaging, and contextual alternatives.
  - Surfaced low-impact swaps in Today and Week surfaces when safety flags trigger to reinforce actionable guidance.
- TASK-UX-009A: Edge & recovery spec
  - Added `docs/UX_EDGE_RECOVERY_SPEC.md` detailing offline queueing, permission declines, safety flag deloads/swaps, escalation triggers, analytics markers, and scenario matrix.
  - Captured persona-aligned microcopy variants in `docs/UX_CONTENT_CATALOG.md` for reuse across edge-state surfaces.
- TASK-INTEG-001: Health data ingestion + sync status
  - Added Profile integrations section with Health Connect toggle, optional sleep/resting HR scopes, manual sync action, and live status messaging.
  - Introduced Room `health_snapshots` table, synchronizer, analytics logging, and repository/tests covering connect flow, nightly refresh, and error handling.
- TASK-LOG-002/TASK-LOG-003/TASK-LOG-004: Workout logger 2.0 slice A
  - Refreshed strength logging table with weight quick chips, RIR chips, unilateral toggles, previous-set bubbles, and save gating logic.
  - Added deterministic coach toast advice wired to analytics `set_log` events and stored alongside session history.
  - Introduced per-set write-ahead log storage, offline autosave hooks, and last-writer-wins merge flow with schema migration v9.

### Fixed
- TASK-CI-015: Restore Chip and Slider Compose unit tests by importing missing `assertExists` helper.
- TASK-CI-014: Remove the PR task ID validation workflow to avoid blocking automated dependency updates and simplify CI policy.
- TASK-CI-013: Restore Tooltip unit test compilation by adding missing Compose `assertDoesNotExist` import.
- TASK-IA-002: Prevent Train surface crash by disabling nested scorecard scrolling and keeping Lesson Teaser reachable for Compose tests.
- CI: Update Robolectric test dependencies to 4.13 to resolve upstream SHA-512 mismatch failures in unit tests.
- TASK-CI-012: Move Today hero card Compose assertions to the JVM suite and remove the flaky instrumented variant so CI skips emulator runs that were failing during APK install.
- Maintenance: Resolve detekt violations in movement snack scheduling, notification actions, and Profile snack settings UI.
- Movement snacks: chain follow-up work to the show notification and skip posting when notification permission is absent to avoid duplicate or silent alerts.
- Movement snacks: prevent the follow-up worker from overwriting dismissed snacks with missed status to preserve user intent.
- Movement snacks: skip next-cycle scheduling when action work replays an already processed snack to avoid duplicate reminders.
- Movement snacks: apply the saved sound selection to notification builds so custom ringtones are respected.
- Movement snacks: preserve the stored config when updating the sound before settings have loaded so disabled snacks stay disabled.
- Movement snacks: defer scheduling far into the future when all active days are disabled so no reminders fire unexpectedly.
- Movement snacks: dispatch follow-up worker database calls to the IO dispatcher to keep WorkManager coroutines off the main thread.
- Movement snacks: offload receiver actions to WorkManager and build notifications from coroutines to avoid main-thread blocking and ANRs.
- Equipment seeding: handle empty equipment streams to prevent AppViewModel startup crash when `observeAll()` completes without emitting.
- Persona profiles: remove `runBlocking` from the v13->v14 migration and seed persona data asynchronously to avoid blocking database upgrades.

## [0.1.0] - 2025-09-30
### Added
- TASK-UI-015: Accessibility & layout assertions for Today/Week screens
  - Add Compose accessibility tests (touch targets, RTL smoke) and hygiene checks for tokens, contrast, and icon descriptions
  - Update TodayScreen and WeekScorecard to add test tags, minimum interactive sizing, and tokenized spacing
- TASK-UI-013: Establish Seven design system theme, tokens, and wrappers
  - Centralize Material 3 colors, typography, spacing, and elevation; Today and Week Scorecard now consume Seven components
- TASK-UI-014: Add Paparazzi golden snapshots for Today, WeekScorecard, and SessionCard
  - Capture light/dark variants with SevenTheme and deterministic fixtures for gating states
- TASK-EXP-001: Deterministic experiment assignment with planner flags
- TASK-EXP-002: Per-variant retention metrics aggregation
- TASK-OPS-000: Initial project scaffold
- TASK-OPS-001: Add comprehensive Cursor rules and wire into README/docs
  - TDD, Commit Message, Changelog
  - Kotlin/Android, Testing, Room, Compose
  - Architecture, CI & Quality Gates, Branching & PRs
  - Security & Secrets, Cursor Agent Ops
- TASK-SAFE-003: Tendon exposure scheduling gates inside `GateEngine`
  - Plans 2–3 exposures/week with ≥48h spacing, progression/regression tied to pain/readiness
  - Integrates ACWR > 1.3 trims, deload weeks, and profile defaults (menopause/layoff bias to 2 exposures)
- TASK-SAFE-004: Tendon exposure metadata library
  - JSON-backed catalog for isometrics, slow eccentrics, low-impact plyos with serialization helpers
  - Profile defaults expose weekly caps for UI/domain consumers; tests verify overrides and fixtures
- TASK-UI-016: Tendon plan & logging surfaces (Compose + Paparazzi)
  - Weekly plan card shows exposures, readiness status, gating chips, and log CTA
  - Logging card limits pain slider to ≤3, captures notes, and surfaces next exposure suggestion
- TASK-SAFE-001: Tendon Health Program (domain)
   - Forbid stacking L4/L5 plyos with near-max sprints (safety flag)
   - Sprint Bank cap by profile; capped at 180m
   - ACWR > 1.15 trims impacts/eccentrics 15%
   - Reduced bone dose requires splitting L3+ across ≥2 days
- TASK-UI-005: Sharpness mini-battery (balance + reaction)
   - Add Room entities/DAO and migration to v6
   - Compose inputs with saved confirmations
   - WeekScorecard shows weekly trend tag
- TASK-LOG-001: Daily Log (nutrition + sleep)
   - Add DayLog fields for protein, creatine, sleep (v7 migration)
   - Readiness reads optional sleepHours soft modifier
   - DailyLogScreen UI with tests and tags
- TASK-TEST-002: Field tests scheduler + monthly re-tests
   - Add deterministic monthly rollover with injected clock
   - Add UI copy tips for field tests

- TASK-UI-007: Onboarding calibration (talk-test Z2; risk defaults)
  - Add pure Kotlin `OnboardingCalibrationService` and minimal `CalibrationStore`
  - Calibrate Z2 HR surrogate from talk-test; risky answers apply safer defaults
- TASK-REC-005: No‑Gear Mode deterministic recommendations
  - Map Z2 to talk‑test durations (30–45 min)
  - RPE-based VO₂ (12–18 min/wk), bodyweight strength, L1–L2 plyo bias
- TASK-GATE-005: Readiness Gate v2
  - Reduce questions when sRPE×time, impact dose, tendon pain agree
  - Prompt more when signals disagree; deterministic thresholds

- TASK-UI-010: Weekly compliance summary + KPI deltas
   - Add pure Kotlin `WeeklyComplianceService` returning weekly summary and KPI notes
   - Deterministic Z2 minutes and 30s sit‑to‑stand deltas; unit tests included

- TASK-UI-011: Mode toggle and copy framing (Base vs Athlete)
   - Add `UserMode` toggle; Base hides Max Speed/Speed Endurance, Athlete reveals
   - Visible gates centralized in `ModeGates`; unit tests included (`ModeToggleTest`)

- TASK-REC-006: Plyo ladder mapping by UserMode
   - Base uses 3-level ladder (L1–L3); Athlete uses full ladder (L1–L5)
   - Deterministic weekly plan; unit tests included (`PlyoMappingByModeTest`)

- TASK-REC-007: Gate athlete-only sprints behind toggle
  - Base substitutes gentle power/isometrics; Athlete exposes max speed/speed endurance
  - Added `speedBlocksFor(UserMode)`; unit tests included (`AthleteOnlyGatesTest`)

- TASK-UI-012: Weekly Coach Note (copy varies by KPI deltas)
   - Add pure Kotlin `WeeklyCoachNoteService` producing baseline note or delta-driven encouragement
   - Deterministic copy for Z2 minutes and sit-to-stand reps; unit tests included

- TASK-HEALTH-003: Weekly steps ingestion and trend card (domain)
   - Extend `HealthConnectAdapter` stub with `steps(date)` fixture input
   - Add pure Kotlin `StepsTrendCalculator` with UP/DOWN/FLAT based on last week vs prior 3-week average
   - Unit test `StepsTrendCalculatorTest` validates weekly totals and trend thresholds

- TASK-HEALTH-004: Resting HR trend and win/flag logic (domain)
   - Add pure Kotlin `RestingHrTrendCalculator` consuming stubbed RHR series
   - Computes 7-day moving average vs prior 3-week baseline; sets `win` (≤ −5%) or `flag` (≥ +5%)
   - Unit test `RestingHrTrendTest` validates moving averages and flags

- TASK-METRIC-001: Device analytics logging
  - Persist stable device IDs and post core events into Room-backed store
  - Expose `RoomEventLogger` with activation/session/GreenWeek helpers
  - Migration v8 and tests cover new analytics_events table lifecycle

- TASK-METRIC-002: Retention dashboards
  - Add pure Kotlin `RetentionAggregator` computing D1/D7/D28 metrics
  - Deterministic fixtures ensure Green Week rate derived from session cadence
### Documentation
- TASK-DOCS-001: Establish documentation index and expand contributing guidance.
- TASK-DOCS-003: Add visual acceptance checklist to the PR template.
- TASK-DOCS-002: Document release process and Keep a Changelog workflow.
