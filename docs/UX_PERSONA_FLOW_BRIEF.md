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
| Reminder and Entry | Receives notification or opens Today screen | Notification copy pipelines; readiness data refreshed | Notification fatigue; stale readiness data if offline | TASK-UX-009, TASK-SNACK-003 |
| Session Briefing | Reviews recommended session, toggles alternatives | Gate outputs prioritized drills; UI loads token-based components | Users mistrust recommendation rationale; choice overload | TASK-UX-008, TASK-UX-005 |
| Active Guidance | Logs sets/RPE, sees coaching cues | Data persisted via Room; validation ensures safe ranges; offline queueing | Mid-session app crash or lag; difficulty adjusting load | TASK-UX-004, TASK-UX-009 |
| Wrap-up and Feedback | Receives summary, chooses follow-up actions | Analytics events fired; updates to WeekScorecard metrics | Lacking immediate insight into progress; confusing next steps | TASK-UX-005, TASK-UX-010 |

### Flow 3 - Weekly Recovery and Readiness Check-in (all personas; older adults require reassurance)
| Stage | Front-Stage (User Experience) | Back-Stage (System/Team) | Pain Points and Risks | Related Tasks |
| --- | --- | --- | --- | --- |
| Prompt and Context | Receives end-of-week nudge with purpose explained | Scheduler ensures timing; copy variants selected by persona tags | Nudge ignored if perceived as extra work; copy may not resonate | TASK-UX-009, TASK-UX-010 |
| Review Metrics | Reviews compliance, readiness, coach note | Data aggregated; visualization components render accessible charts | Metrics may feel abstract; accessibility for low-vision users | TASK-UX-005, TASK-UX-015 |
| Action Planning | Chooses adjustments, sets next week goals, acknowledges safety flags | Gate recalculations; notifications adjusted; coach note archived | Users unsure how actions affect program; fear of penalties for missed sessions | TASK-UX-006, TASK-UX-010 |
| Exit and Follow-up | Receives confirmation, optional sharing or support links | Logging of decisions; support queue primed for follow-up | No clear path for questions; lack of human support signal | TASK-UX-007, TASK-AUTH-001 (future support integration) |

## Persona Evidence Gap Tracker
| Persona | Question or Evidence Gap | Impact on Flow | Artifact Needed | Owner | Target Resolution | Linked Work |
| --- | --- | --- | --- | --- | --- | --- |
| Middle-aged Performance Seeker | Which wearables and metrics must be supported at onboarding to maintain credibility promises? | Determines optional import path, QuickLook metrics, and supporting copy | Competitive scan plus API feasibility brief for top three devices | Product Analytics | 2025-01-10 | TASK-UX-007B, TASK-EXP-001 |
| Active Older Adult | What reassurance signals (voice prompts, live chat) convert trials into active use? | Shapes onboarding copy, support cues, and recovery escalation path | Rapid prototype test (5 participants) with script iteration notes | UX Research | 2025-01-17 | TASK-UX-009, TASK-AUTH-001 |
| Young Longevity Enthusiast | Which experimentation toggles and metrics must ship in MVP versus follow-up? | Guides experiment mode scope and instrumentation backlog | Diary study plus analytics baseline on experiment interests | Research and Growth | 2025-01-24 | TASK-UX-008, TASK-EXP-002 |
| Cross-person | How should notification cadences vary per persona without causing fatigue? | Informs scheduler defaults and cadence matrix | Cadence matrix backed by retention modeling | Growth | 2025-02-07 | TASK-UX-009B, TASK-EXP-002 |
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
