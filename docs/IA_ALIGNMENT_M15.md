# Milestone 15 - Daily/Train IA Alignment Review

Context: [BWS-inspired Feature Spec Section 2](seven_gates_bws_inspired_feature_spec_v_0.md#2-information-architecture)

## Daily Surface
- Checklist, session preview, snack card, and daily log render under the new Daily tab via `TodayScreen` (app/src/main/java/com/sevengates/ui/TodayScreen.kt).
- Gate warm-up chips and the "Next lesson" teaser remain outstanding; see open items tied to Spec Section 2 anchors.
- Bonus goal banner and safety reiteration are pending; placeholders tracked in this document for future gating.

## Train Surface
- Weekly planner ships in `TrainScreen` (app/src/main/java/com/sevengates/ui/TrainScreen.kt) with status pills and Gate badges. Compose coverage lives in app/src/test/java/com/sevengates/ui/TrainScreenTest.kt.
- Gate scorecard embeds the existing `WeekScorecard`, exposing safety guidance and plyo budget chips in line with the spec.
- Lesson teaser card is staged with deterministic copy; final routing will follow once the Learn module lands (Spec Section 2 "Next lesson").

## Open Items -> Spec Cross-links
- Surface Gate warm-up quick actions on Daily + Train when copy/assets from Spec Section 2 are ready.
- Wire bonus goal banner and progress callouts (Spec Section 2 "Daily - bonus goal").
- Replace placeholder lesson CTA with actual navigation once Learn taxonomy is implemented (Spec Section 2 "Next lesson").

## Staged Feature Flags
- Flags staged for this milestone live in `FeatureToggleRegistry` (app/src/main/java/com/sevengates/experiments/FeatureToggleRegistry.kt): `rir_chips`, `coach_toasts`, `gates`.
- `AppUiState` now carries `featureFlags` so downstream surfaces can gate behaviour consistently (app/src/main/java/com/sevengates/ui/AppUiModels.kt).
