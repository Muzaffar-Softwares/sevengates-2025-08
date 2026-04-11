# SevenGates MVP PRD Gap Checklist

This checklist maps the MVP PRD to current implementation status with direct file references.

## Foundation

- [x] Local storage schema for user profile, readiness logs, sessions, exercise logs
  - `app/src/main/java/com/sevengates/data/PreferencesRepository.kt`
  - `app/src/main/java/com/sevengates/db/AppDatabase.kt`
  - `app/src/main/java/com/sevengates/db/Session.kt`
  - `app/src/main/java/com/sevengates/db/StrengthSet.kt`
  - `app/src/main/java/com/sevengates/db/MicrodoseReadinessCheckEntity.kt`
  - `app/src/main/java/com/sevengates/db/MicrodoseDailyRecommendationEntity.kt`
  - `app/src/main/java/com/sevengates/db/Zone5SessionLogEntity.kt`
- [x] Config loader for rules JSON
  - `app/src/main/java/com/sevengates/data/microdose/MicrodoseRulesLoader.kt`
  - `app/src/main/assets/rules/mvp_rules_v2.json`
- [~] Deterministic engine: readiness -> session selection -> explanation
  - Implemented core decisioning in `app/src/main/java/com/sevengates/domain/microdose/MicrodoseEngine.kt`
  - Config fields not fully enforced end-to-end yet (spacing/window parity gaps)
- [~] Deterministic engine: strength progression update per exercise
  - Session-level coaching advice exists in `app/src/main/java/com/sevengates/domain/logger/SetAdviceCalculator.kt`
  - Full PRD progression inputs/outputs and locks not fully wired
- [~] Safety system: pain locks, deload triggers/actions, caps enforcement
  - Partial support in microdose and zone5 handling in `app/src/main/java/com/sevengates/ui/AppViewModel.kt`
  - Full PRD lock/deload behavior not complete

## UI

- [x] Onboarding screens + plan generation output
  - `app/src/main/java/com/sevengates/ui/OnboardingScreen.kt`
- [x] Home (Today) with readiness prompt + Today card + rolling targets
  - `app/src/main/java/com/sevengates/ui/TodayScreen.kt`
- [ ] Week/Targets view (rolling 7)
- [~] Strength session screen (planned + modified)
  - Current strength logging exists in `app/src/main/java/com/sevengates/ui/LogSessionScreen.kt`
  - Distinct modified flow not yet separated
- [~] Per-exercise logging (reps, load, effort bucket, pain)
  - Reps/load/RIR exists in `app/src/main/java/com/sevengates/ui/LogSessionSetComponents.kt`
  - Effort bucket + pain logging for strength still missing
- [ ] Power Primer screen (plyos) + quality logging
- [ ] Zone2 session screen
- [x] Zone5 interval session screen + timer
  - `app/src/main/java/com/sevengates/ui/Zone5SessionScreen.kt`
- [ ] Mobility/Recovery session screen
- [~] Post-session summary (reason strings + safety notes)
  - Summary screen exists in `app/src/main/java/com/sevengates/ui/SessionSummaryScreen.kt`
  - Reason/safety note detail is incomplete
- [ ] History list + session detail view
- [~] Settings (equipment/constraints/logging toggles)
  - General settings in `app/src/main/java/com/sevengates/ui/ProfileScreen.kt`
  - PRD-specific settings controls are incomplete

## Engine completeness

- [~] No schedule debt confirmed (no overdue logic)
  - Rolling counts used; no overdue scheduler found in current session engine
  - Needs explicit policy-level confirmation in weekly selection flow
- [x] Explainability strings shown where recommendation is made
  - `app/src/main/java/com/sevengates/domain/microdose/MicrodoseEngine.kt`
  - `app/src/main/java/com/sevengates/ui/TodayScreen.kt`
- [~] Plyo and Zone5 gating, caps, spacing, stacking blocks enforced
  - Zone5 core gating implemented in `app/src/main/java/com/sevengates/domain/microdose/MicrodoseEngine.kt`
  - Plyo logging/stacking path still missing end-to-end
