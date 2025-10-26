```mermaid
classDiagram
    class ProgressKpiSummary {
      +Float workoutsPerWeek
      +Boolean workoutsTargetMet
      +Float totalSetsPerWeek
      +Boolean totalSetsTargetMet
      +Float meanRir
      +Boolean meanRirTargetMet
    }
    class OneRmEstimate {
      +String exercise
      +Float estimateKg
    }
    class ProgressDashboardData {
      +Float workoutsPerWeek
      +Float workoutsTarget
      +Boolean workoutsTargetMet
      +Float totalSetsPerWeek
      +FloatRange totalSetsTargetRange
      +Boolean totalSetsTargetMet
      +Float meanRir
      +FloatRange meanRirTargetRange
      +Boolean meanRirTargetMet
      +Map(String, Int) rirBuckets
      +List(OneRmEstimate) oneRmEstimates
      +ProgressKpiSummary kpiSummary
    }
    ProgressDashboardData --> ProgressKpiSummary
    ProgressDashboardData --> OneRmEstimate : oneRmEstimates *

    class HealthDataScopes { +Boolean steps; +Boolean sleep; +Boolean restingHeartRate }
    class HealthSyncStatus { +HealthSyncState state; +Long lastSyncEpochMillis; +String errorMessage }
    class HealthIntegrationState { +HealthDataProvider provider; +Boolean connected; +HealthDataScopes scopes; +HealthSyncStatus syncStatus }
    class HealthSnapshot { +LocalDate date; +Int steps; +Int sleepMinutes; +Int restingHeartRateBpm; +Long syncedAtEpochMillis }
    class HealthSyncSummary { +List(LocalDate) syncedDates; +Map(LocalDate, Throwable) failures }
    HealthIntegrationState --> HealthDataScopes
    HealthIntegrationState --> HealthSyncStatus

    class EquipmentTemplate { +String id; +String name; +Set(EquipmentTag) items; +Float dumbbellMaxKg; +List(Float) platesKg }
    class EquipmentProfile { +Long id; +String name; +String location; +Set(EquipmentTag) items; +Float dumbbellMaxKg; +List(Float) platesKg; +Long createdAtEpochMillis; +Long updatedAtEpochMillis }

    class Lesson { +String id; +String title; +String description; +LessonTrack track; +Int durationMinutes; +Int requiredGate }
    class LessonWithProgress { +Lesson lesson; +Boolean completed; +Long completedAtEpochMillis }
    LessonWithProgress --> Lesson

    class RecommendationContext { +List(Double) acwrWindow28 }
    class EquipmentConfig { +Boolean hasBarbell; +Boolean hasDumbbells; +Boolean hasPulldownOrPullup }
    class Recommendation {
      +RecSessionKind kind
      +List(String) gates
      +List(String) exercises
      +Budgets budgets
      +Set(String) safetyFlags
    }
```
