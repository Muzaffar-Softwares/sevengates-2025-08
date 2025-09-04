### Personalization framework for all users (concise)

- **Core inputs (fast onboarding)**
  - Age band, sex-at-birth (optional), height, weight
  - Training age (novice/intermediate/advanced), days/week, equipment, surfaces
  - Goal priority (Strength/Power/Z2/VO2/Max Speed/SE)
  - Injury flags (knee/Achilles/hamstring/back) + pain now/24h (0–10)
  - Consent for camera tests (optional)

- **Progressive profiling (week 1)**
  - 3-min field test (pace), 10-s ankle pogos (contacts/quality), balance 30 s, single-leg calf raises
  - Optional: flying 10–20 m exposure; morning RHR via phone camera

- **Derived segments (lightweight)**
  - Age bands: 18–35, 35–55, 55+
  - Training age: novice/intermediate/advanced
  - Body mass bands: <70 kg / 70–90 kg / >90 kg
  - Injury modifiers: per-flag tendon/back/HS
  - Environment: equipment/surface availability

- **Multiplier model (simple, explainable)**
  - Start from a base per prescription, then apply multiplicative factors:
    - Training age: novice 0.7, intermediate 1.0, advanced 1.2
    - Age: 18–35 ×1.2, 35–55 ×1.0, 55+ ×0.7
    - Body mass: <70 kg ×1.1, 70–90 kg ×1.0, >90 kg ×0.8
    - Injury flag present: ×0.7 for impacted tissues
  - Round to nearest 5 and split across ≥2 days when impacts apply.

- **Personalized prescriptions (no HR required)**
  - Plyo weekly contacts/leg (base): L2=200, L3=80, L4=40, L5=25 → apply multipliers; cap +10–15%/week; deload −30–40% every 4–6 weeks.
  - Max-speed volume (near-max): base 120 m/week (1–2 exposures, full recovery) → apply multipliers, hard cap 180 m.
  - Speed endurance (optional): base 5×120–150 m @ RPE 7–8 → apply injury and age multipliers.
  - VO2 hard time: base 15 min/week (e.g., 4×3’ @ RPE 8–9; pace seeded from 3-min test), Z2: base 2×30–40 min @ talk test.
  - Strength: 8–12 sets/pattern/week @ RIR 2–3; novices start at 8, advanced 12; prefer joint-friendly exercises.
  - Tendon work: isometrics 2–3×/wk (4–5×45–60 s), HSR 2×/wk when flagged.

- **Adaptive gates (automatic adjustments)**
  - Tendon pain >3/10 during or >2/10 at 48 h → drop one plyo level for 7 days, keep isometrics/HSR.
  - Pogo quality drop >10% week-to-week → −30% L3+ contacts next week, add isometrics.
  - sRPE×time weekly load jump >15% → trim next week’s impacts and eccentrics.
  - Sprint mechanics degrade or asymmetry >10% → end set/session, increase rest.
  - Never stack L4–L5 plyos with near-max sprints same day.

- **Cold-start defaults**
  - If tests are skipped, use conservative “intermediate 35–55, 70–90 kg, no injury” bases and widen nudges to collect data later.

- **UX**
  - “Plyo Contact Budget” and “Bone Dose” cards (live tally vs safe range).
  - “Tendon Check” (0–10 now/24h/48h) that auto-adjusts next session.
  - Plain-English reasons when multipliers change a prescription.

- **Optional upgrade path**
  - Works great without HR; if user adds a chest strap, tighten VO2/Z2 targets and add drift-based readiness—no change to plyo/sprint safety logic.