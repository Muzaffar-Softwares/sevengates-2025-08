# Edge & Recovery Experience Spec (TASK-UX-009A)

This spec defines deterministic behaviour for SevenGates when unexpected, safety-sensitive, or degraded states occur. It expands the Milestone 14 blueprint with explicit triggers, UI states, recovery steps, analytics markers, and microcopy references (see `docs/UX_CONTENT_CATALOG.md`).

## Objectives
- Preserve user trust by keeping experiences stable across offline usage, permission declines, and safety escalations.
- Ensure safety flags enforce tendon protection policies while communicating rationale and next steps.
- Provide deterministic logging and analytics so product, QA, and support teams can diagnose issues quickly.

## Scope
1. Offline queueing for session logs, snacks, and analytics events.
2. Permission declines for notifications and health data integrations.
3. Safety flag deloads and swaps driven by Gate Engine and tendon program.
4. Escalation paths for persistent risk signals and recovery setbacks.

## Dependencies
- `docs/modules/sync.md`: Outbox architecture for offline writes and retries.
- `docs/modules/gates.md`, `docs/modules/health.md`: Safety flag sources and tendon program stages.
- `docs/UX_PERSONA_FLOW_BRIEF.md`: Frontstage/backstage flows, persona tone cues, readiness state definitions.
- `docs/UX_CONTENT_CATALOG.md`: Microcopy variants referenced by the IDs below.
- Analytics infrastructure described in `docs/DEVELOPMENT_ROADMAP.md` (TASK-METRIC-001, TASK-UX-010B).

## Scenario Matrix

| Scenario ID | Trigger | Frontstage Treatment | Backstage Behaviour | Analytics Marker | Content IDs |
| --- | --- | --- | --- | --- | --- |
| `offline.queue.start` | Network loss detected on Today/session entry | Sticky offline banner + action chip to review queue; logging surfaces “Offline” chip and optimistic logging state | Outbox records `offline_session_start`; scheduler pauses remote writes, stores timestamp & readiness snapshot | `offline_queue_entered` (`trigger`, `persona`, `readiness_state`) | `offline.banner.global`, `offline.coach_note.toast` |
| `offline.queue.flush` | Connectivity restored after queued items | Toast summarises synced entries; Today card badge cleared | `SyncScheduler` flushes FIFO, marks items as synced, reconciles conflicts with last-write wins | `offline_queue_flushed` (`count`, `personas_impacted`, `conflict_resolution`) | `offline.toast.resume` |
| `offline.queue.conflict` | Server rejects replay (duplicate, stale) | Dialog prompts to review conflict with CTA “Keep device copy” | Outbox replays conflict payload, marks resolution chosen | `offline_queue_conflict` (`payload_type`, `resolution_action`) | `offline.dialog.conflict.header`, `offline.dialog.conflict.cta` |
| `permission.notifications` | User declines POST_NOTIFICATIONS during onboarding/daily reminder prompt | Limited-mode banner explains impact, offers “Enable reminders” CTA linking to settings | Notification scheduler suppresses reminders, logs limit state | `permission_declined` (`type=notification`, `source_screen`) | `perm.notifications.banner`, `perm.notifications.modal` |
| `permission.health_connect` | Health data permission rejected or revoked | Today readiness pill shows limited badge; profile sheet explains manual entry option | Health adapters swap to manual entry stubs; Gate Engine degrades readiness accuracy | `permission_declined` (`type=health_connect`, `fallback_used`) | `perm.health_connect.badge`, `perm.health_connect.sheet` |
| `safety.deload.yellow` | Gate Engine emits Yellow readiness or tendon warning | Today card shows “Trimmed for recovery” ribbon; swap modal defaults to low-impact variant | RecommendationService clamps volume, records deload reason | `safety_deload_applied` (`state=yellow`, `reason`, `override_attempted`) | `safety.yellow.ribbon`, `safety.swap.copy` |
| `safety.swap.red` | Red readiness or safety flag with forbidden drill | Blocking modal enforces recovery or swap; CTA emphasises safety-first | RecommendationService replaces unsafe drills; Snack scheduler suppresses new snacks | `safety_swap_enforced` (`flag`, `replacement_id`, `persona`) | `safety.red.modal.title`, `safety.red.modal.cta` |
| `escalation.repeat_red` | Third consecutive Red readiness or pain ≥3 logged twice in 48h | Escalation banner with support CTA; weekly summary highlights recovery requirement | Support queue pinged via integration stub; WeekScorecard locks intensity toggles | `escalation_triggered` (`trigger_type`, `streak_length`) | `escalation.banner.red`, `escalation.summary.copy` |
| `escalation.injury_reported` | User selects “Pain spike” support trigger or describes injury in Coach Note | Modal explains rest plan, schedules check-in, surfaces support contact | Coach Note flagged; support dashboard receives context; movement plan swapped to isometrics | `escalation_triggered` (`trigger_type=injury`, `support_contacted`) | `escalation.modal.injury`, `escalation.modal.cta` |

## Detailed Scenario Requirements

### 1. Offline Queueing

**Triggers**
- Loss of connectivity detected via `ConnectivityMonitor` when Today screen or session logger is open.
- App opened offline while queue contains pending `Session`, `DayLog`, `AnalyticsEventEntity`, or snack completion payloads.
- Sync retry fails twice consecutively (5xx or timeout).

**UI States**
- Global banner (`content_id=offline.banner.global`) pinned to top of Today and Session screens. Shows network status and queue length badge.
- Logging surfaces show optimistic entry chips with clock icon; taps open queue drawer summarising pending items.
- Coach Note confirmation uses `offline.coach_note.toast` when offline to reassure user their input is saved locally.
- Conflict dialog surfaces only when replay fails due to server-side duplication; includes explanation copy from `offline.dialog.conflict.header`.

**Recovery Steps**
- Auto-retry timeline: exponential backoff (30s → 2m → 5m), capped at 5 attempts. After cap, escalate to `offline.dialog.conflict`.
- Manual retry button in banner triggers immediate flush.
- When queue flushes, `offline.toast.resume` surfaces success message; Today readiness pill refreshes.

**Analytics & Telemetry**
- `offline_queue_entered`: logged on first trigger; properties `trigger_source`, `persona`, `readiness_state`, `queue_size`.
- `offline_queue_item_added`: per payload type with `payload_type`, `has_media`, `retry_count`.
- `offline_queue_flushed`: includes `duration_offline_ms`, `synced_count`, `conflict_count`.
- `offline_queue_conflict`: includes `payload_type`, `resolution` (`keep_device`, `discard_device`), `retry_after_ms`.

**QA Hooks**
- Scenario matrix rows `offline.queue.start`, `offline.queue.flush`, `offline.queue.conflict` must be covered in regression pack.
- Add robolectric coverage for `SyncScheduler` when `ConnectivityMonitor` toggles offline/online.

### 2. Permission Declines

#### 2.1 Notification Permission (`POST_NOTIFICATIONS`)

**Triggers**
- User dismisses onboarding permission dialog.
- System revokes permission post-onboarding (Settings toggle).

**UI States**
- Banner (Today + Settings) referencing `perm.notifications.banner` explains implication (“No reminders until enabled”).
- Deep CTA opens OS settings. Secondary CTA opens in-app modal (`perm.notifications.modal`) summarising value proposition tailored per persona.
- Snack scheduler shows snooze guard disabled state with microcopy emphasising manual check-ins.

**Recovery Steps**
- Provide `Remind me later` soft prompt after 7 days with analytics guard to avoid fatigue.
- Once permission granted, analytics event `permission_granted` emitted with `type=notification`.

**Analytics**
- `permission_declined` event with `type=notification`, `context` (`onboarding`, `settings`), `persona`.
- `permission_prompt_resent` with timestamp difference from original request.

#### 2.2 Health Data Permission (Health Connect / Sensor integrations)

**Triggers**
- User opts out during onboarding or revokes from system settings.
- Health Connect returns auth error.

**UI States**
- Readiness pill badge `perm.health_connect.badge` informs data freshness (“Manual mode”).
- Persona-specific sheet (`perm.health_connect.sheet`) outlines manual entry instructions and benefits of re-enabling sync.
- Weekly check-in emphasises manual logging in summary block.

**Recovery Steps**
- Encourage manual entry of key metrics; log whether user opens manual entry flow.
- Provide `Re-enable data sync` action that relaunches permission request with gating to avoid spam (max once per session).

**Analytics**
- `permission_declined` event with `type=health_connect`, `reason` (`user_decline`, `error`), `fallback_used`.
- `manual_entry_started` to track adoption of fallback path.
- `health_permission_reprompt` when CTA triggered.

### 3. Safety Flag Deloads & Swaps

**Signal Sources**
- Gate Engine readiness states: `GREEN`, `YELLOW`, `RED`.
- Tendon program flags: `NO_STACK_L4_L5_MAXSPEED`, `PLYO_CAP_REACHED`, `PAIN_SPIKE`.
- ACWR and readiness deltas from health module.

**UI States**
- Yellow state: Today card uses ribbon `safety.yellow.ribbon`; swap modal defaults to `Low Impact Recovery` template with copy `safety.swap.copy`.
- Red state: Blocking modal with `safety.red.modal.title`, `safety.red.modal.cta` requiring user acknowledgement before continuing.
- When user attempts override, surface inline warning referencing `safety.override.warning`.

**Recovery Steps**
- Yellow: allow manual override once per day with reason capture; snack follow-up scheduled 45 minutes later.
- Red: enforce mandatory recovery session; suppress new snack nudges until `Green` regained.
- Tendon flag: automatically swap offending drill with isometric alternative; log reason.

**Analytics**
- `safety_deload_applied`: `state`, `flags`, `auto_trim_volume`, `persona`.
- `safety_swap_enforced`: `flag`, `replacement_id`, `override_attempted`.
- `safety_override_attempted`: `allowed` boolean, `reason_code`.
- `tendon_flag_trip`: `flag_id`, `progression_phase`.

**QA Hooks**
- Regression cases ensure UI surfaces correct copy per persona (link to content IDs) and analytics fire once per session.
- Scenario matrix rows `safety.deload.yellow` & `safety.swap.red`.

### 4. Escalation Paths

**Triggers**
- `repeat_red`: Three consecutive Red readiness days OR two Red weeks in a row.
- `pain_spike`: Pain ≥3 logged twice within 48 hours.
- Manual user escalation via support CTA from Today or weekly summary.

**UI States**
- Escalation banner (Today and Weekly summary) using `escalation.banner.red`, copy tailored per persona.
- Confirmation modal `escalation.modal.injury` summarises rest plan and support contact.
- After escalation triggered, Today card pins support CTA until case closed.

**Backstage Behaviour**
- Support integration stub receives payload: `persona`, `trigger`, `recent_sessions`, `pain_notes`.
- RecommendationService locks intensity toggles; `WeeklyCoachNote` flagged for human review.
- Analytics aggregator increments `escalation_count`.

**Analytics**
- `escalation_triggered`: `trigger_type`, `readiness_streak`, `pain_level`, `support_acknowledged`.
- `support_contact_opened`: `channel` (`email`, `chat`), `response_latency`.
- `escalation_resolved`: `resolution_type`, `days_to_recovery`.

**QA Hooks**
- Scenario matrix rows `escalation.repeat_red`, `escalation.injury_reported`.
- Regression pack must confirm support CTA respects quiet hours and accessibility (focus order, screen reader copy).

## Validation & QA Deliverables
- **Scenario Matrix Coverage:** Add rows above to QA regression doc; ensure each has automated or scripted coverage.
- **Checklist Updates:** Extend `docs/DEVELOPMENT_CHECKLIST.md` with edge-case section (see accompanying PR changes).
- **Analytics Verification:** Provide event schema to analytics owner (TASK-UX-010B) to wire instrumentation tests.
- **Support Dry Run:** Operations team to review `escalation` flows and confirm contact SLAs before Milestone 14 usability sessions.

## Open Questions
- Finalise escalation channel (in-app chat vs. email) before implementing `support_contact_opened`.
- Confirm whether offline queue should include media attachments (photos) before enabling queue size > 10.
- Determine cadence for re-prompting Health Connect permission (suggest quarterly unless user opts in sooner).

