# UX Content Catalog (Edge & Recovery Variants)

Microcopy entries keyed by `content_id`. Each row provides persona-tailored wording aligned with tone guidance from Milestone 13/14 briefs. Unless noted, text appears in English and should respect accessibility guidelines (plain language, 11+ readability).

## Offline States

| Content ID | Placement | Persona Variant | Copy | Tone Notes |
| --- | --- | --- | --- | --- |
| `offline.banner.global` | Sticky banner on Today + Session screens | Performance Seeker | `Offline mode: we’re logging your work and will sync as soon as you reconnect.` | Confident, efficiency-first reassurance |
|  |  | Active Older Adult | `You’re offline right now. We’re safely saving today’s plan and will sync when you’re back online.` | Calm reassurance, safety emphasis |
|  |  | Longevity Enthusiast | `Offline mode engaged—experiments stay queued and will post once you’re connected again.` | Autonomy + experimentation |
| `offline.coach_note.toast` | Coach Note confirmation toast | Performance Seeker | `Saved locally—Coach Note will sync automatically.` | Highlights reliability |
|  |  | Active Older Adult | `We saved your note. It’ll send when you’re back online.` | Plain, caring |
|  |  | Longevity Enthusiast | `Note queued. We’ll ship it once your signal returns.` | Light technical nod |
| `offline.toast.resume` | Success toast after flush | All personas | `Back online—everything from the offline queue just synced.` | Shared triumphant tone |
| `offline.dialog.conflict.header` | Conflict dialog header | All personas | `We noticed a difference between your device copy and the server. Choose which one to keep.` | Transparent, neutral |
| `offline.dialog.conflict.cta` | Conflict dialog primary CTA | All personas | `Keep my device update` | Empowering |

## Permission Declines

| Content ID | Placement | Persona Variant | Copy | Tone Notes |
| --- | --- | --- | --- | --- |
| `perm.notifications.banner` | Today + Settings banner | Performance Seeker | `Reminders are off. Enable notifications to stay on schedule.` | Drive performance cadence |
|  |  | Active Older Adult | `Reminders are paused. Turn on notifications so we can guide you safely.` | Safety reassurance |
|  |  | Longevity Enthusiast | `Notifications are off. Flip them on to track experiments in real time.` | Experiment framing |
| `perm.notifications.modal` | Value modal prior to deep link | Performance Seeker | `Stay competition-ready with punctual reminders. You can change this anytime in settings.` | High-achiever framing |
|  |  | Active Older Adult | `We’ll gently nudge you when it’s time to move. You stay in control of every reminder.` | Gentle, agency |
|  |  | Longevity Enthusiast | `Real-time nudges help capture data from every experiment. You decide the cadence.` | Data ownership |
| `perm.health_connect.badge` | Readiness pill badge | All personas | `Manual mode` | Concise label |
| `perm.health_connect.sheet` | Persona-specific sheet | Performance Seeker | `Health Connect is off, so readiness uses manual inputs. Re-enable sync for richer recovery insights.` | Highlights value |
|  |  | Active Older Adult | `Automatic health syncing is paused. Add today’s sleep or steps manually, or turn sync back on anytime.` | Supportive instruction |
|  |  | Longevity Enthusiast | `Data sync is paused. Manual entries keep experiments consistent—switch sync back on when you’re ready.` | Experiment lens |

## Safety Flags & Recovery

| Content ID | Placement | Persona Variant | Copy | Tone Notes |
| --- | --- | --- | --- | --- |
| `safety.yellow.ribbon` | Today card ribbon | Performance Seeker | `Trimmed for recovery—recommended load updated.` | Direct, performance credible |
|  |  | Active Older Adult | `We lightened today’s plan so your joints stay happy.` | Warm reassurance |
|  |  | Longevity Enthusiast | `Recovery trim applied—log the tweak so your experiment stays valid.` | Keep experimentation lens |
| `safety.swap.copy` | Swap modal guidance | Performance Seeker | `Choose the low-impact swap that keeps you progressing while we reset load.` | Progress focus |
|  |  | Active Older Adult | `We swapped in a gentle option to protect tendons. Pick the session that feels right today.` | Empower + safety |
|  |  | Longevity Enthusiast | `We queued controlled alternatives. Select the swap that fits your recovery experiment.` | Controlled experimentation |
| `safety.red.modal.title` | Blocking modal title | All personas | `Safety first: recovery session required` | Firm, empathetic |
| `safety.red.modal.cta` | Modal primary CTA | All personas | `Start recovery session` | Actionable |
| `safety.override.warning` | Inline warning when override considered | All personas | `Overrides are logged for review. Proceed only if a coach cleared this.` | Accountability |

## Escalations

| Content ID | Placement | Persona Variant | Copy | Tone Notes |
| --- | --- | --- | --- | --- |
| `escalation.banner.red` | Today banner after repeated Reds | Performance Seeker | `Three red days—let’s prioritise recovery. Tap for support.` | Urgent yet supportive |
|  |  | Active Older Adult | `We’ve seen a few tough days. Let’s slow down and connect you with support.` | Caring, calm |
|  |  | Longevity Enthusiast | `Red streak detected. Pause the experiment and check in with support.` | Experimental accountability |
| `escalation.summary.copy` | Weekly summary block | Performance Seeker | `We locked intensity until recovery stabilises. A coach will review your streak.` | Transparency |
|  |  | Active Older Adult | `We’re keeping sessions gentle while support checks in. Focus on how you feel today.` | Comforting |
|  |  | Longevity Enthusiast | `We paused high-load work. Support will review your data and follow up.` | Data-driven reassurance |
| `escalation.modal.injury` | Injury escalation modal | All personas | `We’re shifting you to a recovery track and alerting support. Expect a follow-up shortly.` | Clear plan |
| `escalation.modal.cta` | Modal primary CTA | All personas | `Contact support` | Direct CTA |

> **Implementation note:** Copies should remain configurable via resource keys once localisation begins. These IDs will map to string resources or CMS entries in production.

