# Progress & Profile Data Contract (Milestone 15)

Reference: [Spec Section 2 - Information Architecture](seven_gates_bws_inspired_feature_spec_v_0.md#2-information-architecture)

## Progress Tab Metrics
| Metric | Required Signals | Source Repository / DAO | Storage Notes |
| --- | --- | --- | --- |
| Green Week streak | Weekly compliance summary, readiness flags | `WeeklyComplianceService` (app/src/main/java/com/sevengates/compliance/WeeklyComplianceService.kt) | Persist streak counters per week; expose query for Progress tab. |
| Sessions per week | `Session` rows + filter by week | `SessionRepository` / `SessionDao` | Aggregate counts by ISO week; reuse for streak logic. |
| Total sets & volume | `StrengthSet` rows joined with `Session` | `SessionRepository` | Compute per-week totals; expose trend DTO. |
| Est. 1RM | Most recent top sets with RIR, weight | `StrengthSetDao` (new query) | Follow Brzycki formula; require staged `rir_chips` flag. |
| RIR distribution | Logged sets + staged flag | `StrengthSetDao` + `FeatureToggleRegistry` | Bucket counts per RIR 0..5 for charting. |

## Profile Tab Data
| Surface | Key Fields | Source | Notes |
| --- | --- | --- | --- |
| Settings | Notification cadence, caution toggle, equipment inventory | `PreferencesRepository` | Persist additional boolean/int toggles for notifications, experiment opt-ins. |
| Programs | Active template, progression mode, Athlete Mode toggle | `PreferencesRepository` + `RecommendationService` | Store selected program id + start week; align with `UserProfile`. |
| Integrations | Health Connect, wearable, referral status | new provider (TBD) | Stub placeholders until integration toggles unlock. |

## Implementation TODOs
- `SessionRepository` -> expose aggregation API for Progress metrics (`// TODO(satria): expose Progress metrics aggregations`, see app/src/main/java/com/sevengates/repository/SessionRepository.kt).
- `PreferencesRepository` -> persist program + notification settings for Profile tab (`// TODO(satria): persist notification/program settings`, see app/src/main/java/com/sevengates/data/PreferencesRepository.kt).
- Wire staged flags from `FeatureToggleRegistry` into Progress computations once metrics ship.
