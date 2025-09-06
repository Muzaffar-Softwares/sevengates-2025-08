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

## Milestone 7 — Health data & BLE stubs
- [ ] TASK-HEALTH-001: HealthConnectAdapter + stub
  - [ ] Tests assert stubbed RHR & sleep
- [ ] TASK-HEALTH-002: BLE HR stub
  - [ ] Tests for stream averaging

## Milestone 8 — Cloud sync & auth (dev mock)
- [ ] TASK-SYNC-001: Mock sync server (Ktor or Express)
  - [ ] API contract tests (signup 200)
- [ ] TASK-SYNC-002: Android SyncManager + AuthManager skeleton
  - [ ] MockWebServer tests for 200/500; marks items synced on 200

## Milestone 9 — Docs, policies, and project hygiene
- [ ] TASK-DOCS-001: Docs skeleton + CONTRIBUTING + PR template
  - [ ] Link from README
- [ ] TASK-DOCS-002: CHANGELOG + release process
  - [ ] Maintain Unreleased; add release checklist
- [ ] Update module READMEs (`db`, `gates`, `sync`, `health`)
- [ ] Document data retention & deletion path

## Milestone 10 — 0.1.0 readiness
- [ ] All unit tests green; coverage ≥ 70% domain
- [ ] ktlint & detekt clean
- [ ] Basic smoke on device/emulator (launch, TodayScreen, schedule snack)
- [ ] Update `versionCode`/`versionName` to 0.1.0
- [ ] Tag release and attach artifacts

---

Tips:
- Keep tasks atomic; if a PR touches multiple modules, split into follow-ups.
- Prefer fixture-driven tests for gates and recommendations to stay deterministic.
- Enforce green CI before review; attach test logs/screenshots in PRs.