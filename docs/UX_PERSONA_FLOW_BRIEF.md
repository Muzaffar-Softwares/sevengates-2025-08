# SevenGates Persona Flow Brief

## Purpose
- Align product and UX decisions with current target personas ahead of Milestone 14.
- Translate market research findings into concrete user flow requirements and validation metrics.
- Surface evidence gaps so research and analytics can close them before implementation.

## Source Artifacts
- `docs/SevenGates Market Research Report.md` (personas, competitive scan).
- `docs/DEVELOPMENT_ROADMAP.md` (Milestones 13-14 task backlog).
- App analytics dashboards (pending Milestone 10 instrumentation).
- Support insights and qualitative feedback (append as collected).

## Persona Snapshots
| Persona | Primary Goals | Key Constraints | Priority Behaviors to Reinforce | Calibration Defaults | Evidence |
| --- | --- | --- | --- | --- | --- |
| Middle-aged Performance Seeker (35-55) | Extend healthspan while staying competitive and informed; maintain measurable performance gains; trust science-backed planning | Compressed schedules; expects credible data; cautious about injury risk; relies on wearables already in use | Complete credibility-driven onboarding; review QuickLook session summaries; log sessions with annotations; respond to weekly recovery prompts | Talk-test seeded Zone 2 target; QuickLook mode enabled by default; optional VO2 and training history import; readiness and ACWR rationale surfaced inline | [1][2][4] |
| Active Older Adult (60+) | Preserve independence and mobility; sustain confidence in safe movement; stay connected with family and community activities | Joint sensitivity; mixed tech confidence; needs reassurance and clear audio or visual cues; values human support signals | Follow gentle onboarding path; accept safety toggles and pacing choices; maintain movement streaks; engage with recovery nudges | Safety-first copy with risk flag defaults; large touch targets and haptic or voice cues; low-impact alternatives prioritized; automatic deloads when readiness drops | [1][3][4] |
| Young Longevity Enthusiast (25-35) | Invest early in longevity; run controlled experiments; share measurable insights with peers | Skeptical of generic messaging; expects transparent rationale and integrations; churn risk if experimentation is blocked | Enable experimentation toggles; review Gate Engine rationale drawer; log biometrics diligently; compare program variants over time | Experiment mode surfaced during onboarding; rationale drawer pins Gate Engine decisions; HRV or Zone 2 integrations gated by readiness; guardrails prevent unsafe stacking | [2][4] |

## Flow Requirements by Persona

### Middle-aged Performance Seeker

**Goal inventory**
- Primary: Keep competitive while extending healthspan with measurable improvements in VO2, strength, and recovery ([1], [2], [4]).
- Secondary: Avoid injury setbacks and ensure every recommendation feels evidence-backed.

**Constraints and signals**
- Compressed work and family schedules require credibility proof and payoff inside the first minute of onboarding ([4]).
- Prefers data-backed decisions and expects integrations with existing wearables to validate progress ([2], [4]).

**Flow commitments**
- Onboarding: Lead with science credentials, deliver talk-test and RPE calibration immediately, and surface optional VO2 or past volume import without blocking sign-up.
- Daily session loop: QuickLook summary emphasizes time-to-benefit, highlights rationale for adjustments, and keeps advanced toggles one tap away.
- Weekly recovery and reinforcement: Tie weekly behavior to metrics (VO2 trend, ACWR status) and present next actions ready to schedule.
- Safety support: Flag high-impact stacking risks and present safe swaps that still feel performance oriented.

**Calibration defaults upheld**
- Talk-test seeded Zone 2 target and Gate Engine readiness gating stay enabled.
- QuickLook mode starts enabled with a rationale drawer for deeper detail.
- Optional training history import prompts before commitment but can be skipped instantly.

**Evidence gaps blocking decisions**
- Confirm top three wearable integrations and metrics to import for credibility (see Persona Evidence Gap Tracker).

### Active Older Adult

**Goal inventory**
- Primary: Preserve independence and mobility so daily activities remain possible without assistance ([1], [3], [4]).
- Secondary: Build confidence that every session is safe and adaptive to joint or energy fluctuations.

**Constraints and signals**
- Joint sensitivity and mixed tech confidence demand plain-language instructions, larger tap targets, and gentle pacing choices ([1], [3]).
- Seeks human support signals such as voice cues or clear escalation paths to feel comfortable committing ([4]).

**Flow commitments**
- Onboarding: Start with reassurance-first copy, highlight safety toggles, offer pacing modes, and surface a support path.
- Daily session loop: Default to low-impact alternatives, provide audio or haptic cues, and keep adjustments accessible without nested menus.
- Weekly recovery and reinforcement: Celebrate streaks and independence milestones and explain safety-driven deloads in plain language.
- Safety support: Automatic deload and mobility-first swaps when readiness flags trigger, with clear explanation of why.

**Calibration defaults upheld**
- Safety-first onboarding copy and risk flag defaults remain pinned to this persona tag.
- Large components, 48 dp targets, and voice or haptic confirmations stay enabled by default.
- Low-impact alternatives and mobility primers load first when the Gate Engine marks yellow or red.

**Evidence gaps blocking decisions**
- Validate preferred support channel (live chat versus call back) and voice cue script effectiveness (see Persona Evidence Gap Tracker).

### Young Longevity Enthusiast

**Goal inventory**
- Primary: Invest early in longevity by running structured experiments and tracking measurable trends ([2], [4]).
- Secondary: Share insights with peers and maintain trust that safety guardrails do not block progress.

**Constraints and signals**
- High expectation for transparency means Gate Engine decisions must be explained and toggles exposed without overwhelming the interface ([4]).
- Seeks integrations such as HRV, sleep, and strength metrics with rapid iteration cycles; churn risk rises if experimentation feels throttled ([2]).

**Flow commitments**
- Onboarding: Offer experiment lanes, baseline testing, and clear explanation of how toggles affect programming.
- Daily session loop: Provide rationale drawer with Gate Engine logic, highlight experiment comparisons, and surface integrations once safe.
- Weekly recovery and reinforcement: Chart longitudinal progress and allow comparison of experiment cohorts (20 versus 30 minute sessions, etc.).
- Safety support: Keep guardrails visible so experimentation feels empowered but safe, with quick access to swap to safer sessions when flagged.

**Calibration defaults upheld**
- Experiment mode surfaced during onboarding but off by default until readiness is green.
- Rationale drawer and context badges remain available across Today, Session, and WeekScorecard surfaces.
- HRV and advanced metrics integrations staged behind explicit consent and safety gating.

**Evidence gaps blocking decisions**
- Determine MVP experiment toggles and cadence expectations for post-onboarding weeks (see Persona Evidence Gap Tracker).

## Cross-Person Flow Considerations
- **Accessibility:** Maintain 48 dp targets, WCAG AA contrast, voice-over parity, and adjustable text size; required for Active Older Adult but beneficial to all.
- **Calibration defaults:** Keep talk-test seeded Zone 2 targets, low-impact fallbacks, and experiment guardrails aligned with persona tags; update documentation whenever Gate Engine tuning changes.
- **Edge cases:** Offline mode, safety flag triggers, empty schedules, and permission declines need coherent messaging and recovery flows (ties to TASK-UX-009).
- **Emotional tone:** Balance scientific credibility with empathetic coaching; avoid fear-based messaging especially around injury prevention.
- **Microcopy needs:** Prepare variants for success, warning, and recovery states; reuse tone guides established in Milestone 13.

## Validation & Metrics Checklist
- Run moderated usability sessions (3-5 per persona) covering onboarding, the daily session loop, and weekly recovery review; capture task success, hesitations, and quotes.
- Instrument analytics for persona overlays: onboarding drop-off points, QuickLook engagement, session completion, and recovery follow-up actions.
- Log persona tags or inferred segments (without PII) to enable cohort analysis post-launch.
- Verify instrumentation for QuickLook, safety toggles, experiment mode, and notification cadence before the Milestone 14 gate review.

## Journey & Service Blueprint Drafts

### Guided Onboarding Blueprint - Landing to Today Commitment (TASK-UX-008A)
| Stage | Target Time (sec) | Frontstage Steps | Backstage Systems | Persona Copy Hooks | Safety Defaults & Decision Points |
| --- | --- | --- | --- | --- | --- |
| Landing & Value Lock | 0-15 | Hero screen pairs a 24-week preview with immediate reassurance CTA; progress indicator sets expectation for sub-90s onboarding | Content service selects persona-targeted hero asset; analytics log dwell and CTA taps; RecommendationService prefetches baseline plan | **Performance Seeker:** "Science-backed gains without injury setbacks."<br>**Active Older Adult:** "Move confidently with coach-verified safety cues."<br>**Longevity Enthusiast:** "Experiment-ready path grounded in data." | No personal data captured; safety disclaimer visible above fold; talk-test primer card pinned so safety framing leads the flow |
| Persona Orientation Cards | 15-25 | User taps motivation cards that mirror personas; inline copy confirms the chosen overlay and shows next step | PersonaClassifier tags overlay and seeds copy variants; Gate Engine loads calibration defaults aligned to selected persona | **Performance Seeker:** References PR tracking and credibility.<br>**Active Older Adult:** Reinforces joint-friendly pacing.<br>**Longevity Enthusiast:** Highlights toggle access and data transparency. | Selecting safety-forward options auto-enables low-impact defaults; help CTA always visible; branch metrics capture persona confirmation |
| Account & Safety Baseline | 25-45 | Single screen handles email/SSO plus quick health disclosures (injury, hypertension, clearance); confirmation banner reinforces privacy | Auth service completes sign-in; SafetyRules service evaluates flags; Gate Engine stores baseline risk; support queue stubbed for escalations | **Performance Seeker:** "We'll sync your data once you're in."<br>**Active Older Adult:** "We prioritize safe ranges first."<br>**Longevity Enthusiast:** "You control data inputs and experiments." | **Risk flag decision point:** Red flag pauses commitment, surfaces "Coach will follow up" handoff; yellow flag auto-limits intensity and bookmarks recovery agenda; compliance copy acknowledges HIPAA scope |
| Calibration & Risk Review | 45-65 | Guided talk test audio, RPE slider, and optional mobility check populate readiness summary with color-coded badge and first session preview | Calibration module calculates Zone 2 target and rep ranges; RecommendationService updates Day 1 template; analytics log completion timestamps | **Performance Seeker:** "Your plan starts with targeted Zone 2 and progressive overload."<br>**Active Older Adult:** "We'll keep tempo gentle and joints supported."<br>**Longevity Enthusiast:** "Experiment mode unlocks once readiness is green." | If talk test fails or mobility flagged, Gate Engine locks low-impact template and surfaces rationale; red flags trigger support escalation; yellow flags pin safety badge on Today screen |
| Optional VO2 & History Import | 55-70 (parallel) | Modal offers VO2 max import, training history sync, or manual entry; skip link framed as "Continue safely without data" | Integration orchestrator checks RecommendationService templates, wearable connectors, and data normalization; privacy log records consent | **Performance Seeker:** "Pull in Garmin/TrainingPeaks to match current load."<br>**Active Older Adult:** "Skip for now - safe pacing is already enabled."<br>**Longevity Enthusiast:** "Import metrics to compare experiments faster." | Import is skippable; Gate Engine defers advanced metrics until readiness green; failed imports default to manual calibration and surface toast with reassurance |
| Notification Consent & Cadence | 70-80 | Consent card shows cadence preview (daily Today check, recovery nudge, optional experiment recap) with toggles for push, email, SMS | Notification scheduler writes WorkManager jobs; Consent service records preferences; template engine selects persona-specific tone | **Performance Seeker:** "Daily Today ping keeps you on track."<br>**Active Older Adult:** "Choose gentle reminders during your preferred quiet hours."<br>**Longevity Enthusiast:** "Experiment summaries only when you opt in." | Default cadence is one morning push plus recovery fallback; decline path honored with confirmation; quiet hours auto-enabled for older adult persona; consent stored for audits |
| Today Preview & Commitment | 80-90 | User reviews Today screen preview, 24-week milestone markers, safety badge, and taps "Commit & Continue" | RecommendationService finalizes starter block; Gate Engine confirms readiness state; analytics log commitment event; notification scheduler revalidates cadence | **Performance Seeker:** "First session ready - expect measurable gains in two weeks."<br>**Active Older Adult:** "We start with confidence-building mobility and coach check-ins."<br>**Longevity Enthusiast:** "Track experiments from day one with safe guardrails." | If risk status remains red, commit action routes to "Talk to a coach" queue; yellow flags show caution banner but allow entry with mobility-first swaps; safety defaults (low-impact mode, deload cadence) persisted to profile |

**Blueprint Notes**
- Gate Engine defaults, RecommendationService templates, and Notification scheduler must stay synchronized so persona overlays retain promised pacing and guardrails.
- PersonaClassifier outputs feed both microcopy variants and safety toggles; update copy library when research refreshes persona language.
- Risk-flag handoffs require staffed support queue plus scripted reassurance for Active Older Adult persona.
- Validation: schedule design review walkthrough and dry-run scripted onboarding test to confirm 90-second target and consent logging paths.

### Flow 1 - Guided Onboarding (all personas; emphasis on reassurance versus credibility)
| Stage | Front-Stage (User Experience) | Back-Stage (System/Team) | Pain Points and Risks | Related Tasks |
| --- | --- | --- | --- | --- |
| Awareness and Landing | Sees landing screen or referral link; decides whether to start | Content surfaces persona-specific value props; attribution captured | Messaging may feel generic; unclear proof of credibility | TASK-UX-007 (goal inventory), TASK-UX-008 (journey blueprint) |
| Intake Assessment | Completes safety checks, talk test, equipment survey | Gate engine seeds defaults; data validation; copy variants triggered | Abandonment if questions feel invasive or lengthy; accessibility for older adults | TASK-UX-008, TASK-UX-009 (edge design) |
| Personalization Preview | Receives tailored program overview with reassurance on safety and science | Compose modules assemble preview; analytics logs drop-offs; experiment flags set | Preview may overpromise; uncertainty about effort required | TASK-UX-010 (usability and instrumentation) |
| Commitment and Setup | Sets reminders, chooses notification preferences, finalizes account | Scheduler configures WorkManager jobs; legal and compliance checks | Reminder overload or unclear value of notifications | TASK-UX-009, TASK-SYNC-101 (notification consistency) |

### Flow 2 - Daily Session Loop (focus: Middle-aged Performance Seeker and Young Longevity Enthusiast)
| Stage | Front-Stage (User Experience) | Back-Stage (System/Team) | Pain Points and Risks | Related Tasks |
| --- | --- | --- | --- | --- |
| Reminder and Entry | Receives timed reminder or opens Today screen; sees readiness pill (Green/Yellow/Red) and ETA to next snack | Notification scheduler fetches latest readiness snapshot; Gate Engine state machine recalculates if >15 min old; offline fallback shows last synced stamp | Over-notification, mismatched readiness status after manual sync, stale data when offline | TASK-UX-009, TASK-SNACK-003, TASK-GATE-007 |
| Readiness Gate Review | Taps readiness card; modal surfaces rationale, safety caps, and suggested trims per state; Yellow/Red highlight affected drills | Gate Engine exposes state details, trims, and safety notes; persistence layer stores rationale for audit; analytics log state + rationale | Confusing rationale copy, missing safety context, failure to degrade gracefully when data incomplete | TASK-GATE-005, TASK-GATE-007, TASK-UX-008 |
| Swap Flow & Session Brief | Chooses recommended session or swaps; UI previews auto-trimmed sets, duration, and snack tie-ins; warns if swap reintroduces trimmed work | RecommendationService filters swaps by state + tendon caps; auto-trim engine recalculates loads/duration; Coach Note planner tags selected path | Choice overload, swap reinstating unsafe volume, unclear why accessories trimmed | TASK-UI-005, TASK-REC-005, TASK-SAFE-001 |
| Active Guidance & Logging | Executes session with inline cues; sees badges when trims applied; logging enforces readiness-adjusted ranges and quick snack scheduling | Logging engine stores trimmed vs completed volume; Room transaction includes auto-trim flags; offline queue retains logs with readiness stamp | Logging desync on reconnect, inability to capture substitutions, mid-session crash recovery gaps | TASK-UX-004, TASK-LOG-001, TASK-UX-009 |
| Wrap-up & WeekScorecard Update | Summary displays effort, readiness outcome, and progress deltas; prompts snack follow-up, swaps, or Coach Note preview | WeekScorecard updater recalculates deltas; analytics emit completion + readiness state; notification cadence adjusted (skip if late session) | Users unsure how trims affected progress, double reminders after late sessions, scorecard delay | TASK-UX-005, TASK-UI-006, TASK-REC-001 |
| Snack Follow-ups & Coach Note Seeds | Sees snack follow-up CTA if readiness <Green or session flagged; Coach Note microcopy seeded based on state + completion quality | Snack scheduler writes follow-up job with snooze guard; Coach Note generator stores talking points; support queue alerted on repeated Reds | Snack fatigue if follow-ups stack, Coach Note feels generic, missing escalation for persistent Reds | TASK-SNACK-004, TASK-UX-010, TASK-UI-012 |

**State Handling**
- `Green`: Surface confidence copy, reinforce gains, enable full template unless user trims manually; Coach Note seeds celebrate streaks and tendon compliance.
- `Yellow`: Highlight causes (sleep debt, tendon alert, ACWR spike), badge auto-trimmed drills, default swap to lower-impact template, require confirmation when user re-expands trimmed volume.
- `Red`: Lock high-impact drills, enforce mandatory swap to recovery or isometric session, block snack scheduling until recovery complete, and trigger escalation banner with support link for third consecutive Red.

**Swap & Auto-Trim Logic**
- Auto-trim engine reorders accessory work then reduces plyo/impact volume before touching primary sets; trims persist through swaps unless readiness improves mid-day.
- Swapping recalculates total duration and tendon exposure; UI surfaces delta chips (time/impact) so users see trade-offs.
- Manual overrides capture reason codes (e.g., "override for event"); Gate Engine logs overrides to inform weekly readiness recalibration.

**Snack Follow-ups**
- When readiness <= Yellow or session aborted, enqueue movement snack follow-up in 45 minutes with single snooze; suppress if bedtime window begins within 90 minutes.
- Successful completion auto-cancels pending follow-ups; repeated dismissals route to cadence matrix for persona-specific tapering.

**Coach Note & WeekScorecard Hooks**
- Completion writes readiness outcome, trims applied, swap choice, and perceived effort into Coach Note seed table for end-of-week synthesis.
- WeekScorecard updates readiness streaks, tendon cap adherence, and snack compliance; copy differentiates "trimmed but on plan" versus "skipped critical work."

**Failure / Edge States**
- Offline entry: show last readiness stamp with warning, restrict swaps to cached templates, and queue re-sync toast once connectivity returns.
- Incomplete logs: flag session as "abandoned," keep Coach Note focused on recovery guidance, and schedule gentle reminder next morning.
- Data mismatch (e.g., wearable latency): allow manual refresh; if mismatch persists, degrade to conservative Yellow with trimmed session and log telemetry for QA.
- Crash or app force-close: on reopen, resume at logging step with state persisted; send optional apology notification if data loss detected.

**Validation**
- Stakeholder walkthrough covers the three readiness states, swap confirmation, snack follow-up cadence, and Coach Note preview, using persona scripts for Middle-aged Performance Seeker and Young Longevity Enthusiast.
- Update readiness unit test checklist (see `docs/DEVELOPMENT_CHECKLIST.md`) to include Gate Engine state transitions, auto-trim persistence, swap safety checks, and WeekScorecard update assertions.

### Flow 3 - Weekly Recovery and Readiness Check-in (all personas; older adults require reassurance)
| Stage | Front-Stage (User Experience) | Back-Stage (System/Team) | Pain Points and Risks | Related Tasks |
| --- | --- | --- | --- | --- |
| Prompt and Context | End-of-week notification references persona goal: Performance seekers see “Ready to see how your VO₂ and compliance stacked up?”; Older adults get “Let’s lock in this week’s recovery wins”; Longevity enthusiasts see experiment framing with readiness deltas. Quiet-hour aware banner mirrors the nudge if user opens the app instead. | Notification scheduler selects persona variant, enforces quiet hours, and checks cadence matrix before enqueue. Analytics logger emits `weekly_checkin_nudge_sent` with persona, readiness state, and compliance band. Opening the deep link fires `weekly_checkin_nudge_opened`. | Copy may feel like punishment if compliance low; missed nudge when device offline; over-notifying high adherence users. | TASK-UX-008C, TASK-UX-009B, TASK-METRIC-001 |
| Review Metrics | Flow surfaces KPI trio: compliance %, readiness streak (Green/Yellow/Red runs), and persona-specific KPI (VO₂ delta, tendon comfort score, experiment insight). Cards include plain-language CTA (“Tap to understand your VO₂ trend”) and accessibility summaries for screen readers. | Weekly aggregator compiles session logs, scaffolded by readiness stamps and snack compliance. Analytics logger fires `weekly_checkin_metric_viewed` once per KPI card with `metric_id`, `persona`, and `readiness_state`. Charts pull color tokens validated in TASK-UX-015. | Metrics overload; accessibility regression for low-vision users; stale data after offline week. | TASK-UX-005, TASK-UX-015, TASK-METRIC-002 |
| Action Planning | User selects suggested adjustments from persona bundle: Performance seeker chooses between “Hold load” or “Scale up accessory volume”; Older adult toggles “Reduce joint load next week” preset; Longevity enthusiast reviews experiment variation impact before committing. Inline Coach Note preview reflects pending choice. | Gate Engine recomputes upcoming plan with adjustment flag; notification scheduler updates cadence; Coach Note generator tags note with chosen adjustment; analytics log `weekly_checkin_adjustment_selected` including `adjustment_id`, `manual_override`, and `coach_note_seeded`. | Users unsure impact of choices; manual override without rationale; conflicting notifications after adjustments. | TASK-UX-006, TASK-GATE-007, TASK-UX-010 |
| Exit and Follow-up | Confirmation screen mirrors persona tone: “You locked recovery momentum—Coach Note updated” (Performance), “We’ll keep things gentle and steady” (Older adult), “Experiment logged—look for trend next week” (Longevity). Provides CTA for support escalation after two consecutive Red weeks and summary of notification changes. | Writes `weekly_checkin_outcome` record with compliance tier, readiness trend, selected adjustment, and escalations. Coach Note stored for upcoming week; support queue pinged if escalation triggered. Analytics events: `weekly_checkin_confirmed`, optional `weekly_checkin_support_requested`. | Lack of clarity on what changed; missed escalation for persistent Reds; confirmation dismissed before analytics captures. | TASK-UX-007, TASK-UX-009, TASK-METRIC-001 |

**Persona Copy & KPI Surfacing**
- Middle-aged Performance Seeker: Lead with performance gains (VO₂ delta, ACWR trend) and compliance badge. Copy reinforces credibility (“Gate Engine held back plyo volume until recovery improved”). Provide link to deeper analytics drawer.
- Active Older Adult: Emphasize independence indicators (mobility streak, tendon comfort score) and rest-supportive copy (“You honored joint recovery—next week keeps low-impact focus”). Voiceover summary available and the CTA highlights gentle progression.
- Young Longevity Enthusiast: Highlight experiment delta (e.g., Zone 2 session variant vs control) and readiness streak, with copy inviting reflection (“Experiment A lifted readiness +1.2—keep, revert, or pivot?”). Provide quick toggle to schedule follow-up experiment.

**Adjustment Rules & Confirmation Outcomes**
- Compliance ≥ 85% and readiness streak includes ≥2 Greens: default recommendation “Maintain load” with optional progression; confirmation banner reads “Recovery on target—Coach Note celebrates adherence.”
- Compliance 60–84% or readiness volatility (Yellow in last two logs): surface recovery-focused preset (reduced intensity, extra sleep cues). Confirmation summarises trimmed drills and schedules bedtime reminder if user opts in.
- Compliance < 60% or two consecutive Red states: enforce recovery block (mobility-focused plan), queue support escalation, and require explicit acknowledgement. Confirmation highlights support path (“We’ll check in tomorrow—support link ready”).
- Manual overrides capture reason codes and require user to choose between “Temporary exception” or “Override for event.” Overrides log into Coach Note and readiness recalibration job.

**Notification & Coach Note Updates**
- Notification cadence auto-adjusts: high compliance users skip next reminder batch; recovery-focused adjustments add quiet follow-up the next morning with “gentle check-in” copy. Scheduler references cadence matrix to avoid fatigue.
- Coach Note generator composes weekly summary from compliance tier, readiness trend, and manual override reason. Persona-specific tone overlays ensure reassurance for older adults and experiment framing for enthusiasts.

**Instrumentation (aligned with Product Analytics Plan)**
| Event | Trigger | Required Properties | Destination |
| --- | --- | --- | --- |
| `weekly_checkin_nudge_sent` | Scheduler posts end-of-week notification/banner | `persona`, `compliance_band`, `readiness_state`, `quiet_hours_applied` | Local analytics log (TASK-METRIC-001) → retention dashboards (TASK-METRIC-002) |
| `weekly_checkin_nudge_opened` | User taps nudge or banner | `persona`, `delivery_channel`, `time_since_send` | Same as above |
| `weekly_checkin_metric_viewed` | KPI card focused for >1.5s or explicit tap | `metric_id`, `persona`, `readiness_state`, `is_screen_reader` | Analytics logger + accessibility QA sample |
| `weekly_checkin_adjustment_selected` | Adjustment confirmed (preset or manual) | `adjustment_id`, `persona`, `manual_override`, `coach_note_seeded` | Analytics logger + Coach Note pipeline |
| `weekly_checkin_confirmed` | User completes flow | `persona`, `compliance_band`, `readiness_trend`, `escalation_triggered` | Analytics logger + support dashboard |
| `weekly_checkin_support_requested` | Support CTA tapped | `persona`, `reason_code`, `previous_red_count` | Support queue + analytics |

Events inherit device ID and session timestamp from Milestone 10 analytics wiring to guarantee parity with product analytics plan. QA checklist includes verifying event payloads for each persona and compliance tier.

**Failure / Edge States**
- Offline or partial data: display cached metrics with "Awaiting sync" badge, limit adjustments to conservative recovery preset, and delay analytics events until connectivity restored (flagged with `queued=true`).
- KPI gaps (e.g., missing VO₂ data): degrade to readiness streak emphasis and prompt user to log missed sessions; analytics event includes `metric_missing=true`.
- Notification suppression: if user opted out mid-week, show in-app banner only and log suppressed push with `delivery_channel=none`.
- Coach Note write failure: show inline retry toast, keep pending adjustments in local queue, and reschedule write job with exponential backoff.

### Flow 4 - Short-History Recommendation Guardrails (TASK-UX-008D)
| Stage | Front-Stage (User Experience) | Back-Stage (System/Team) | Pain Points and Risks | Related Tasks |
| --- | --- | --- | --- | --- |
| History Status Check | Today screen surfaces a "Data maturity" pill whenever combined training and health history is under 24 weeks. Seedling (0-5 weeks) copy reads "We are starting with provisional guidance while we learn your training story," with CTA to add past sessions or connect a wearable. | `RecommendationService` reads `historyWeeks` and `sessionsLogged` via `TrainingHistorySnapshot`, maps to `dataMaturityBand`, and clamps ramp multipliers (0.55 for Seedling, 0.75 for Growing). Gate Engine locks plyo ladder above level 1 for Seedling and level 2 for Growing. Analytics logger emits `history_band_exposed` with persona and data band metadata. | Users may feel penalized or confused by the provisional state; accessibility must keep pill and CTA screen-reader friendly; missing history import path risks stalling adoption. | TASK-REC-001, TASK-GATE-006, TASK-UX-008D |
| Provisional Recommendation Delivery | Session preview and Coach Note banner prepend "Provisional guidance" tag with persona-specific reassurance. Seedling users see "We are biasing toward safety until we log 14 days together"; Growing users see "We will expand plyo and experiment options after your week 6 review." | `app/src/main/java/com/sevengates/recommendation/RecommendationService.kt` publishes `Recommendation.Provisional` objects with scaled volume caps, ACWR limit of 0.9 (Seedling) or 1.0 (Growing), and tendon exposure restricted to isometrics plus low-impact plyo. Notification scheduler records next review checkpoint on the member profile. | Copy drift could misrepresent plan limits; performance seekers may abandon if ramp feels slow; older adults may miss that plan will expand automatically. | TASK-REC-003, TASK-UX-007A, TASK-UX-008D |
| Early Session Loop | Logging flow surfaces progress chips ("Tempo capped for safety," "Accessory work staged in") and prompts users to leave RPE notes to accelerate personalization. Overrides require reason selection ("Event week," "Plan felt too easy") before saving. | Gate Engine persists provisional trims and writes `provisional_reason=limited_history`. Analytics capture override frequency per persona to inform readiness recalibration. QA fixtures cover Seedling and Growing histories to enforce deterministic outputs. | Users overriding too often may compromise safety; without telemetry we cannot tune ramps; lack of clarity on when trims will lift can erode trust. | TASK-UX-008B, TASK-REC-005, TASK-METRIC-001 |
| History Expansion Prompts & Transition | Weekly digest nudges users to import wearable data or backfill sessions ("Add last season to unlock full precision"). Crossing 6 or 24 weeks triggers celebratory banner that outlines what unlocks next (additional plyo tiers, experiment comparisons, athlete mode toggle). | Notification scheduler issues `history_expansion_reminder` at day 7, 14, and 28 unless history growth meets band targets. Transition worker flips `dataMaturityBand`, clears provisional copy, re-runs `RecommendationService`, and emits `history_band_upgraded`. Coach Note stores follow-up reminder for physiologist review queue. | Reminder fatigue if user is already diligent; missed transition leaves user in conservative mode; unlock copy must match actual feature availability. | TASK-UX-009B, TASK-REC-003, TASK-OPS-003 |

**Threshold Logic Summary**
- Seedling (<6 weeks logged sessions or wearable imports): ramp multiplier 0.55 across strength and cardio volumes, plyo capped at level 1, deload every third week mandated, ACWR ceiling 0.9, and review checkpoint after 14 logged days.
- Growing (6-23 weeks of history): ramp multiplier 0.75, plyo unlocks through level 2, ACWR ceiling 1.0, experiment toggles hidden until readiness streak includes three consecutive green weeks, and first expanded review at week 6.
- Mature (24+ weeks): inherits full RecommendationService plan, plyo ladder follows persona defaults, ACWR follows Gate Engine policy (1.15 cap), and provisional copy is removed.
- History weeks combine backfilled manual logs, wearable imports, and on-platform sessions; missing segments older than 12 weeks decay by 50% when computing the band.

**Persona Copy Variants**
- Middle-aged Performance Seeker: Seedling banner "Building your base—expect conservative loads while we verify ACWR." Growing banner "Green week review scheduled; plyo unlocks if recovery stays steady."
- Active Older Adult: Seedling banner "We are keeping joints happy with gentle starts; add past mobility work to unlock more variety." Growing banner "Steady progress—coach review in six weeks before we add impact."
- Young Longevity Enthusiast: Seedling banner "Experiment mode unlocks once we have 14 days of trend data—log RPEs to speed it up." Growing banner "Comparisons go live after week 6; bring in past seasons to widen experiments."

**Follow-up Reminders**
- Day 7: in-app checklist linking to history import, scheduled only for Seedling band.
- Day 14: push notification confirming physiologist review queue and inviting users to share notes or wearable exports.
- Week 6: digest email or in-app modal summarising readiness trend, outlining upcoming unlocks, and offering scheduling for optional coach consult.
- Band upgrades automatically cancel pending reminders and replace them with next maturity checkpoint tasks.

**Validation Hooks**
- Reference `app/src/main/java/com/sevengates/recommendation/RecommendationService.kt` and associated tests under `app/src/test/java/com/sevengates/recommendation/` to keep blueprint logic matched with domain implementation.
- QA checklist (`docs/DEVELOPMENT_CHECKLIST.md`) now includes Seedling and Growing fixtures covering ACWR clamps, plyo caps, and override telemetry to confirm provisional logic cannot regress silently.
- Exercise physiologist review ensures thresholds align with conservative return-to-training guidelines and approves copy before release.

**Evidence Gap Link**
- See Persona Evidence Gap Tracker row "Cross-person (Early history data)" to capture research needed to confirm maturity thresholds and guardrail release timing.

## Persona Evidence Gap Tracker
| Persona | Question or Evidence Gap | Impact on Flow | Artifact Needed | Owner | Target Resolution | Linked Work |
| --- | --- | --- | --- | --- | --- | --- |
| Middle-aged Performance Seeker | Which wearables and metrics must be supported at onboarding to maintain credibility promises? | Determines optional import path, QuickLook metrics, and supporting copy | Competitive scan plus API feasibility brief for top three devices | Product Analytics | 2025-01-10 | TASK-UX-007B, TASK-EXP-001 |
| Active Older Adult | What reassurance signals (voice prompts, live chat) convert trials into active use? | Shapes onboarding copy, support cues, and recovery escalation path | Rapid prototype test (5 participants) with script iteration notes | UX Research | 2025-01-17 | TASK-UX-009, TASK-AUTH-001 |
| Young Longevity Enthusiast | Which experimentation toggles and metrics must ship in MVP versus follow-up? | Guides experiment mode scope and instrumentation backlog | Diary study plus analytics baseline on experiment interests | Research and Growth | 2025-01-24 | TASK-UX-008, TASK-EXP-002 |
| Cross-person | How should notification cadences vary per persona without causing fatigue? | Informs scheduler defaults and cadence matrix | Cadence matrix backed by retention modeling | Growth | 2025-02-07 | TASK-UX-009B, TASK-EXP-002 |
| Cross-person (Early history data) | What data volume and signal stability justify lifting provisional guardrails? | Determines when RecommendationService can promote from Seedling/Growing to Mature and how assertive copy can be | Retrospective analysis of early adopters plus physiologist sign-off summary | Exercise Physiology + Analytics | 2025-02-14 | TASK-UX-008D, TASK-REC-003 |
| Cross-person | What support escalation path is required when safety flags trigger? | Affects weekly recovery exit and operations staffing | Support runbook with contact routing plan | Operations | 2025-01-31 | TASK-UX-009, TASK-AUTH-001 |

## Outstanding Research Actions
- Create research backlog tickets for each Persona Evidence Gap Tracker row and confirm owners align on target dates.
- Schedule interviews, prototype walkthroughs, and diary studies noted in the tracker to unblock Milestone 14 scope.
- Gather support ticket themes once customer channels open; feed insights into reassurance copy and escalation paths.
- Monitor competitor updates quarterly and revisit persona overlays, calibrations, and notification cadences.

## Next Steps
1. Share this brief with PM and engineering partners to align on Milestone 14 scope decisions.
2. Spin up issues for the identified evidence gaps and attach deliverables or research artifacts as they are collected.
3. Link these journey and service blueprint drafts inside `docs/DEVELOPMENT_ROADMAP.md` under TASK-UX-008 and TASK-UX-009 descriptions.
4. Update roadmap checklist items (TASK-UX-007 through TASK-UX-010) with links to deliverables as they complete.

[1]: https://www.health.harvard.edu/staying-healthy/exercise-and-aging-can-you-walk-away-from-father-time
[2]: https://www.howardluksmd.com/zone-2-hr-training-live-longer-less-injury
[3]: https://www.washingtonpost.com/wellness/2023/08/06/children-grandparents-play-health-benefits
[4]: docs/SevenGates Market Research Report.md
