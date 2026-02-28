# SevenDomains – BWS‑inspired Feature Spec v0.1

Author: GPT-5 Thinking  
Scope: Translate observations from Built With Science (BWS) app into concrete, implementable features for SevenDomains.  
Audience: Mobile engineers, backend engineers, product, design, analytics.

---
## 1) Goals and Non‑Goals
**Goals**
- Faster set logging with fewer taps.
- Deterministic progression suggestions using RIR.
- Gate‑based programming that adapts to equipment and time constraints.
- Clean settings with accessibility, legal, and integrations.
- Offline‑first with robust sync.

**Non‑Goals (v0.1)**
- Meal logging and macro targets beyond step/sleep readiness inputs.
- Coach chat or community features.

---
## 2) Information Architecture
Bottom nav: **Daily**, **Train**, **Progress**, **Learn**, **Profile**.

- **Daily**: today’s checklist (Weigh‑in, Movement Snacks, Gate Warmup), “Next lesson,” bonus goal.
- **Train**: weekly planner Sun–Sat, missed/complete badges, workout cards with Gate badges.
- **Progress**: streaks, sessions/week, total sets, est‑1RM, RIR distribution.
- **Learn**: short lessons grouped by tracks; progress rings.
- **Profile**: Settings tab + My Programs tab.

---
## 3) Workout Logger (UX + logic)
### 3.1 Layout
- Header: exercise name, muscles, **Alt** button, **Form Guide**, Rest timer ribbon.
- Set table columns: **Set #**, **Weight**, **Reps**, **RIR chips (0–5)**, **Prev** bubbles.
- Action row: **Add Set**, **Complete Exercise**.

### 3.2 Inputs
- Weight steppers with quick chips **±2.5 / ±5** and long‑press repeat.
- Reps keypad. Unilateral toggle → “per side” row; “Copy to other side.”
- Timed holds: seconds input with metronome beeps.

### 3.3 Rest Timer
- Inline ribbon with **−15s / +15s** and **auto‑start on set complete** (toggleable in Settings).

### 3.4 Effort → RIR Chips
- Replace “Easy/Ideal/Max” with **RIR 0–5** selectable chips.
- Validation: cannot mark a set complete without a RIR value (configurable).

### 3.5 Coach Toasts (deterministic)
Display micro‑tips after each set. Use rep range `[lo, hi]` and RIR.

**Rules**
- If `reps ≥ hi && RIR ≥ 2` → **Add weight next set** (+2.5–5%).
- Else if `mid ≤ reps < hi && 1 ≤ RIR ≤ 2` → **Keep weight, add 1–2 reps**.
- Else if `reps < lo || RIR ≤ 0` → **Reduce weight 2.5–5%**.
- On **final set**: if `reps ≥ hi && RIR ≥ 2` → **Schedule +2.5–5% for next workout**.

**Pseudocode**
```ts
function setAdvice({reps, rir, lo, hi, isFinalSet}): Advice {
  const mid = Math.ceil((lo + hi) / 2);
  if (reps >= hi && rir >= 2) return isFinalSet ? 'schedule_up' : 'add_weight_now';
  if (reps >= mid && reps < hi && rir >= 1 && rir <= 2) return 'keep_weight_add_reps';
  if (reps < lo || rir <= 0) return 'reduce_weight';
  return 'maintain';
}
```

### 3.6 Warm‑Up Generator
For load‑based lifts create 4–5 ramp sets to target top set.
- Percent ladder: **40% / 55% / 70% / 80% / 90%** of target load; 5–6 reps light → 1–3 reps heavy.
- Target load derived from previous best or programmed top set.
For bodyweight or machine with fixed stacks:
- Use graded **leverage levels** and/or **tempo** (e.g., eccentric 3–5s). Start two levels below working.

### 3.7 Supersets and Swap
- Keep **Alt** and **Superset with…** editing.
- Swap sheet filters: **Recommended**, **All**, **Muscle Groups**, **Equipment filter** bound to user inventory.
- **Create Exercise** flow adds unilateral flag, type, progression unit, leverage level.

### 3.8 Offline and Autosave
- Local write‑ahead log per set.
- Autosave after each field change; reconcile on connectivity.
- Conflict: last‑writer‑wins by `updated_at`; keep per‑set history for recovery.

---
## 4) Progression Engine
### 4.1 Double‑Progression (default)
- Programmed range: e.g., **8–12 reps × 3 sets**.
- If **all sets** hit `hi` with `RIR ≥ 2` → **+2.5–5% next workout**.
- If **any set** below `lo` or `RIR ≤ 0` early → hold or −2.5% next.
- Else: maintain load, aim to add reps.

### 4.2 Bodyweight Progression
- Properties: `leverage_level 1..5`, `tempo_ecc`, `tempo_conc`, `hold_seconds`.
- Rule: If `reps ≥ hi && RIR ≥ 2` → increase **leverage_level** by 1 or add tempo difficulty. If capped, extend **hold_seconds** by 5–10%.

### 4.3 Deload Heuristic
Trigger a 1‑week deload when **any**:
- ≥3 sessions in 7 days where first main set has `RIR ≤ 0`.
- 10% drop in total reps vs 2‑week moving average.
- Sleep tag “poor” ≥3 days.
Action: −5–10% load and −1 set for accessories. One‑tap apply card.

---
## 5) Program Builder and Gates
- Builder inputs: **Split** (3/4/5/6 day), **Duration** (30/45/60), **Goal** (Strength, Hypertrophy, Longevity), **Equipment profile**.
- **Time‑boxed mode** trims accessories first to meet duration.
- **Gate badges** on workouts (G1–G7). Locked items display “Pass Gate X to unlock.”
- **Gate Tests** (examples): push‑up AMRAP @ RIR≥2, wall‑sit hold 60s, hinge pattern RDL for 8 reps @ bodyweight × 0.5, etc. Exact thresholds configurable per demographic.
- Passing two consecutive tests at a Gate advances the user and unlocks next templates.

---
## 6) Equipment Inventory
- Templates: Full, Limited, Home, Dumbbells Only, Bands Only, Bodyweight Only, **Custom**.
- **Profiles per location** (Home, Gym A) each with item list and metadata (dumbbell max, plate inventory).
- **Search and chips** UI; show count of selected.
- Inventory informs: Swap recommendations, exercise availability, and progression ceilings.

---
## 7) Learn
- Tracks: Foundation, Recovery, Programming. 2–4 min each. Gate‑keyed required lessons per Gate.
- Progress rings and completion persistence.

---
## 8) Progress
- Charts: workouts/week, total sets, est‑1RM (Epley), volume by muscle, **RIR distribution**.
- Green bands when targets met: main lifts 6–10 sets/muscle/week, mean RIR 1–2.

---
## 9) Settings
- **Units**: length, load.  
- **Theme**: light/dark/system.  
- **Text size**, **Reduce motion**, **High contrast**, **Color‑blind palettes**, **Haptics**.  
- **Rest presets** per lift type; **auto‑start rest** toggle.  
- **Notifications**: workouts due, streaks, deload, lessons; **quiet hours**.  
- **Integrations**: Health Connect/HealthKit (steps, optional sleep/HRV).  
- **Legal**: TOS, Privacy, **Export data**, **Delete account**.

---
## 10) Integrations
- **Scopes**: Read steps (required), read sleep and HR/HRV (optional). No write scopes.
- **Sync**: at app open and daily 02:00 local if background allowed. Show last sync time + status.

---
## 11) Growth: Referral
- Unique referral links. Reward credited when referee **logs 3 workouts** or **passes Gate 1**. Prevents instant abuse.
- Reward: month credit or in‑app perk. Admin configurable.

---
## 12) Data Model (TypeScript-ish)
```ts
type ID = string; type ISODate = string;

interface UserSettings { unitsLength: 'cm'|'in'; unitsWeight: 'kg'|'lb'; theme: 'system'|'light'|'dark';
  textScale: number; reduceMotion: boolean; highContrast: boolean; colorBlind: 'none'|'deuter'|'protan'|'tritan'; haptics: boolean;
  restMainSec: number; restAccessorySec: number; autoStartRest: boolean; quietHours?: {start: string; end: string}; }

interface EquipmentProfile { id: ID; name: string; location?: string; items: string[];
  dumbbellMaxKg?: number; platesKg?: number[]; createdAt: ISODate; updatedAt: ISODate; }

interface Program { id: ID; name: string; splitDays: 3|4|5|6; durationMin: 30|45|60; goal: 'strength'|'hypertrophy'|'longevity';
  gateRequired: number; status: 'active'|'archived'; equipmentProfileId: ID; snapshotAt?: ISODate; }

interface Workout { id: ID; programId: ID; week: number; dayIndex: number; gate: number; plannedExercises: PlannedExercise[]; }

interface Exercise { id: ID; name: string; type: 'barbell'|'dumbbell'|'machine'|'bodyweight'|'band'|'timed';
  unilateral: boolean; primary: string; secondary?: string[]; progressionUnit: 'kg'|'reps'|'seconds'|'level'; leverageLevel?: number; }

interface PlannedExercise { exerciseId: ID; order: number; isSupersetGroup?: string; repLo: number; repHi: number; rirTarget?: number; sets: number; }

interface LoggedSet { id: ID; workoutId: ID; plannedExerciseId?: ID; setIndex: number; weightKg?: number; reps?: number;
  rir?: number; seconds?: number; unilateralSide?: 'L'|'R'; tempoEcc?: number; tempoConc?: number; advice?: 'schedule_up'|'add_weight_now'|'keep_weight_add_reps'|'reduce_weight'|'maintain';
  createdAt: ISODate; updatedAt: ISODate; deviceLocalTs: ISODate; }

interface LessonProgress { lessonId: ID; status: 'complete'|'incomplete'; completedAt?: ISODate; }

interface IntegrationState { provider: 'health_connect'|'healthkit'; scopes: string[]; lastSyncAt?: ISODate; }
```

---
## 13) Local Algorithms
### 13.1 Next‑Load Suggester
```ts
function nextLoad(prevBestKg: number, rule: Advice): number {
  const step = Math.max(0.025 * prevBestKg, 2.5); // kg; clamp to available plates
  if (rule === 'add_weight_now' || rule === 'schedule_up') return prevBestKg + step;
  if (rule === 'reduce_weight') return Math.max(prevBestKg - step, 0);
  return prevBestKg;
}
```

### 13.2 Warm‑Up Ladder
```ts
function warmupLoads(targetKg: number) { return [0.4,0.55,0.7,0.8,0.9].map(p=>roundToPlates(targetKg*p)); }
```

---
## 14) API & Sync (minimal)
- `POST /sync` — accepts arrays of entities changed since `cursor` (client → server). Returns server state and new cursor.
- `GET /programs/:id` — with workouts and planned exercises.
- `POST /workouts/:id/complete` — finalize with derived stats.
- All entities include `id`, `updated_at`, `deleted` flags for CRDT‑lite last‑writer‑wins.

---
## 15) State Machines
### Workout Session
```
IDLE → STARTED → (SET_EDITING ↔ RESTING)* → EXERCISE_COMPLETE* → WORKOUT_COMPLETE
```
Persistence after each transition.

### Sync
```
DISCONNECTED ↔ CONNECTED → PUSHING → PULLING → SETTLED
```

---
## 16) Analytics (event name • props)
- `app_open` • version, source
- `workout_start` • programId, gate, locationProfile
- `set_log` • exerciseId, setIndex, weightKg, reps, rir, advice
- `rest_timer_start/stop` • duration
- `swap_open` • exerciseId, filters
- `exercise_created`
- `workout_complete` • duration, volumeKg, avgRIR
- `gate_test_passed` • gate
- `lesson_complete` • lessonId
- `referral_shared` • channel
- `settings_changed` • key
- **KPIs**: D1/D7/D30 retention, activation funnel (open→start_workout→log_first_set→finish), set_log_completion_rate, WAU/MAU.

---
## 17) Acceptance Criteria (by slice)
### A. Logger v1
- User can log a 6‑exercise workout offline. Autosave each field. No crashes resuming after force‑quit.
- RIR chips required; Prev bubbles display last session values.
- Rest timer auto‑starts on set complete if enabled; ±15s works.
- Coach toast appears after each set with rule‑consistent message.

### B. Warm‑up Engine
- Given target load, returns 4–5 loads as per ladder; clamps to available plates. Bodyweight uses leverage.

### C. Swap + Create Exercise
- Filters by equipment and muscle group. Creating an exercise immediately usable and synced.

### D. Program + Gates
- Locked programs show reason and Gate required. Gate Test record unlocks next Gate.

### E. Settings
- Units, theme, text size, reduce motion, high contrast, rest presets, notifications with quiet hours, integrations, export/delete.

### F. Integrations
- Steps sync reads last 7 days on connect, then daily diffs. Shows last sync time.

### G. Referral
- Reward fires only after 3 completed workouts or Gate 1 pass. Duplicate/self referrals rejected.

---
## 18) QA Plan
- Unit tests: advice rules, warm‑up math, next‑load steps, offline merge.
- UI tests: set logging flow, swap filters, create exercise, program lock/unlock.
- Integration tests: Health data permission and sync; referral eligibility.
- Accessibility: VoiceOver/TalkBack traversal, large text, reduce motion, contrast checks (WCAG AA).

---
## 19) Rollout & Flags
- Feature flags: `rir_chips`, `coach_toasts`, `warmup_engine`, `gates`, `integrations`, `referrals`.
- Phased rollout: 10% → 50% → 100% with KPI guardrails (crash‑free sessions ≥ 99.5%, set_log_completion_rate ≥ 85%).

---
## 20) Risks & Open Questions
- Plate/dumbbell rounding across locales and gyms.
- Exact Gate Test thresholds by age/sex.
- Sleep/HRV data variability; set conservative defaults and allow user override.
- Data export format (JSON vs CSV) and hosting cost.

---
## 21) Appendix: Strings (examples)
- Toasts: “Add weight +2.5–5% next set”, “Keep weight, add 1–2 reps”, “Reduce weight 2.5–5%”, “Scheduled +2.5–5% for next workout.”
- Locks: “Pass Gate {{n}} to unlock this template.”
- Integrations: “We read steps to compute activity. We never write to Apple/Google Health.”

---
**End of v0.1**

