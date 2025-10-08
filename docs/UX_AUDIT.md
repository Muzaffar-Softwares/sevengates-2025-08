# SevenGates UX Analysis

## Executive Summary
- The current Compose UI exposes key training primitives but lacks context-setting and progressive guidance for first-time users.
- Interaction patterns differ between custom components (SevenButton, SevenCard) and stock Material elements, creating visual and behavioral inconsistency that weakens trust.
- Several flows (onboarding, today dashboard, session logging) can be streamlined with clearer hierarchies, adaptive copy, and richer feedback loops to reinforce longevity outcomes.

## Onboarding
- **Context & Motivation**: The flow jumps straight into configuration cards without framing the value proposition or time investment beyond the section title. Introduce a short "here's what happens next" paragraph and progress indicator so users understand what they unlock and how many steps remain. The current implementation only lists cards in `OnboardingScreen` with no contextual text above them.【F:app/src/main/java/com/sevengates/ui/OnboardingScreen.kt†L29-L57】
- **Session Length Selection**: Three CTAs are stacked with identical primary button styling (`SevenButton`) even though only one option can be active.【F:app/src/main/java/com/sevengates/ui/OnboardingScreen.kt†L61-L90】 Consider using toggle chips or segmented controls to reflect mutual exclusivity, and prefill a recommendation based on stated goals (e.g., 30 min default) with microcopy explaining tradeoffs.
- **Equipment Card Density**: All equipment options render as the same call-to-action regardless of state.【F:app/src/main/java/com/sevengates/ui/OnboardingScreen.kt†L92-L127】 Add supporting descriptions or icons per option and surface the consequences (e.g., "We'll prioritize unilateral work") so users can make informed decisions. Collapsing advanced options behind "More gear" would also shorten first exposure.
- **Safety Toggle Language**: The caution switch is terse and does not explain how toggling affects programming.【F:app/src/main/java/com/sevengates/ui/OnboardingScreen.kt†L129-L160】 Expand the copy to reassure users ("We'll dial back plyos for 48 hours") and make the toggle label more empathetic ("Feeling any hot spots today?"). Pair with inline help or tooltip to reduce uncertainty.

## Today Dashboard
- **Readiness Card Feedback**: The readiness card iterates through `state.readiness.details` without emphasis or structured grouping.【F:app/src/main/java/com/sevengates/ui/TodayScreen.kt†L64-L84】 Introduce iconography and color-coded badges (e.g., sleep, soreness, ACWR) to help users parse which factors drive adjustments. Consider "Show more" affordance for >3 items.
- **Session CTA Labeling**: The start button copy is hard-coded to "Start strength session" regardless of the recommended gate.【F:app/src/main/java/com/sevengates/ui/TodayScreen.kt†L96-L133】 Dynamically reflect the actual session ("Start Zone 2 ride") and surface a secondary action like "Swap session" for autonomy when readiness is low.
- **Movement Snacks Visibility**: The snacks card uses a compact icon button without supporting detail.【F:app/src/main/java/com/sevengates/ui/TodayScreen.kt†L166-L191】 Expand this into a progress ring or checklist that visualizes completed vs. due snacks, and promote the action to a full-width button so it competes fairly with the session CTA.
- **Daily Log Consistency**: `DailyLogCard` delegates to `DailyLogScreen`, which mixes raw Material components with fixed padding, diverging from the Seven design system.【F:app/src/main/java/com/sevengates/ui/TodayScreen.kt†L136-L161】【F:app/src/main/java/com/sevengates/ui/DailyLogScreen.kt†L17-L74】 Align typography, spacing, and controls (e.g., replace `Card` and `Slider` with `SevenCard` and a labeled slider variant) to reinforce cohesion. Display sleep hours numerically above the slider for immediate feedback.

## Session Logging
- **Set Editor Density**: Each set renders as a separate `SevenCard` with nested steppers.【F:app/src/main/java/com/sevengates/ui/LogSessionScreen.kt†L28-L105】 Combine multi-set exercises into an accordion to reduce scroll fatigue for longer sessions. Introduce inline validation (e.g., highlight deviations >2 reps from target) to provide coaching as people log.
- **Stepper Accessibility**: The increment/decrement buttons rely solely on icons with compact touch targets despite wrapping in `minimumInteractiveComponentSize`.【F:app/src/main/java/com/sevengates/ui/LogSessionScreen.kt†L107-L150】 Add content descriptions and optional long-press acceleration; consider numeric input for users who prefer direct entry.
- **RPE Slider Guidance**: The slider lacks anchor labels beyond the numeric output.【F:app/src/main/java/com/sevengates/ui/LogSessionScreen.kt†L46-L71】 Annotate 1, 5, 10 with descriptors ("Very easy", "Hard", "Max effort") and show how the value impacts future prescription to close the feedback loop.
- **Action Bar Hierarchy**: "Schedule movement snack" and "Save session" share equal weight in the footer.【F:app/src/main/java/com/sevengates/ui/LogSessionScreen.kt†L73-L104】 Prioritize the primary action by using tonal hierarchy (filled vs. outlined button) and move snack scheduling to a post-save suggestion or floating chip to avoid accidental diversion before logging is complete.

## Progress & Reinforcement
- **Week Scorecard Dialog**: Unlock criteria currently open in a modal with plain text.【F:app/src/main/java/com/sevengates/ui/WeekScorecard.kt†L19-L71】 Replace with inline expandable rows that show "What you did" vs. "What's next" to make progression transparent without interrupting flow.
- **Green Week Card Copy**: Success messaging simply lists accomplishments without reinforcing longevity framing.【F:app/src/main/java/com/sevengates/ui/WeekScorecard.kt†L73-L104】 Add trend indicators (e.g., "VO₂ max work up 10% vs. last week") and recommended next focus to sustain engagement.
- **Plyo Budget Education**: The plyo card displays tally text but no visual meter or context on consequences.【F:app/src/main/java/com/sevengates/ui/WeekScorecard.kt†L118-L144】 Introduce a progress bar and "Why it matters" tooltip to help users internalize safety caps. Tie this to readiness signals when caps are exceeded.

## Content & Tone
- **Copy Catalog Alignment**: `Copy.Onboarding` lists future steps (e.g., age band, camera consent) that are not present in the actual UI yet.【F:app/src/main/java/com/sevengates/ui/Copy.kt†L7-L38】 Either hide unused strings until implemented or use them to scaffold the onboarding flow so expectations match reality.
- **Safety Messaging**: Safety copy such as `Copy.Cards.Safety.noStack` appears without context when the flag is set.【F:app/src/main/java/com/sevengates/ui/WeekScorecard.kt†L31-L38】【F:app/src/main/java/com/sevengates/ui/Copy.kt†L49-L55】 Surround warnings with recommended alternatives ("Swap to low-impact plyos today") to avoid dead ends.

## Future Experiments
- Instrument drop-off analytics around onboarding choices to see where users hesitate (e.g., caution toggle) and iterate on microcopy.
- Test adaptive dashboards that foreground the gate most at risk (e.g., Zone 2 deficit) while compressing fully complete domains to reduce cognitive load.
- Explore companion surfaces (wearables, lock-screen widgets) for movement snack nudges to reinforce the longevity habit outside the app.

