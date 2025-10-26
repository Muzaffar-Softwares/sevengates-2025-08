```mermaid
classDiagram
    class AppUiState {
      +AppRoute route
      +AppTab currentTab
      +UserProfile profile
      +ProfileUiState profileUi
      +TodayUiState today
      +TrainUiState train
      +ProgressUiState progress
      +LearnUiState learn
      +SessionLogDraft sessionDraft
      +SessionSummaryUi summary
      +Map(String, String) featureFlags
    }
    AppUiState --> AppRoute
    AppUiState --> AppTab
    AppUiState --> UserProfile
    AppUiState --> ProfileUiState
    AppUiState --> TodayUiState
    AppUiState --> TrainUiState
    AppUiState --> ProgressUiState
    AppUiState --> LearnUiState
    AppUiState --> SessionLogDraft
    AppUiState --> SessionSummaryUi

    class UserProfile { +Int sessionMinutes; +Boolean caution; +EquipmentOption equipment }
    class ProfileUiState { +SettingsUiState settings }
    class SettingsUiState {
      +UnitSystem unitSystem
      +ThemePreference theme
      +TextScalePreference textScale
      +List(UnitSystem) unitOptions
      +List(ThemePreference) themeOptions
      +List(TextScalePreference) textScaleOptions
      +Boolean reduceMotion
      +Boolean highContrast
      +Boolean hapticsEnabled
      +List(RestPresetOption) restPresetOptions
      +String selectedRestPresetId
      +Boolean autoStartRest
      +HealthIntegrationUi healthIntegration
    }
    class HealthIntegrationUi { +String providerLabel; +Boolean connected; +Boolean sleepGranted; +Boolean restingHeartRateGranted; +HealthSyncStatusUi syncStatus; +Boolean manualSyncEnabled }
    class HealthSyncStatusUi { +String label; +String detail; +Boolean isError; +Boolean isSyncing }
    ProfileUiState --> SettingsUiState
    SettingsUiState --> HealthIntegrationUi
    HealthIntegrationUi --> HealthSyncStatusUi

    class TodayUiState { +ReadinessSummary readiness; +SessionPlanPreview sessionPreview; +Int snackDueCount; +DailyLogEntry dailyLog }
    class ReadinessSummary { +String headline; +List(String) details }
    class SessionPlanPreview { +String headline; +List(String) bulletPoints; +String primaryActionLabel; +String secondaryActionLabel; +List(SwapFilterUi) swapFilters }
    class SwapFilterUi { +String id; +String label; +Int count }
    class DailyLogEntry { +Boolean proteinMet; +Boolean creatineTaken; +Float sleepHours }
    TodayUiState --> ReadinessSummary
    TodayUiState --> SessionPlanPreview
    TodayUiState --> DailyLogEntry
    SessionPlanPreview --> SwapFilterUi

    class TrainUiState { +List(PlannerDayUi) planner; +List(GateTileState) gateStates; +Set(String) safetyFlags; +PlyoBudgetUi plyoBudget; +LessonTeaserUi lessonTeaser; +ProgramBuilderUiState programBuilder }
    class PlannerDayUi { +String dayLabel; +PlannerDayStatus status; +List(String) gateBadges }
    class GateTileState
    class PlyoBudgetUi
    class LessonTeaserUi { +String title; +String description; +String actionLabel }
    class ProgramBuilderUiState {
      +List(ProgramSplit) splitOptions
      +ProgramSplit selectedSplit
      +List(ProgramGoal) goalOptions
      +ProgramGoal selectedGoal
      +List(Int) durationMinutesOptions
      +Int selectedDurationMinutes
      +List(EquipmentOption) equipmentOptions
      +EquipmentOption selectedEquipment
      +List(GateProgressUi) gateProgress
      +String lockedTemplatesMessage
      +List(WarmupSetUi) warmupSets
    }
    class GateProgressUi { +String gateId; +Boolean unlocked; +Int consecutivePasses; +String badgeLabel; +String lockedMessage }
    class WarmupSetUi { +String title; +String subtitle }
    TrainUiState --> PlannerDayUi
    TrainUiState --> GateTileState
    TrainUiState --> PlyoBudgetUi
    TrainUiState --> LessonTeaserUi
    TrainUiState --> ProgramBuilderUiState
    ProgramBuilderUiState --> GateProgressUi
    ProgramBuilderUiState --> WarmupSetUi

    class LearnUiState { +List(LessonTrackUi) tracks }
    class LessonTrackUi { +String title; +Float progressFraction; +List(LessonUi) lessons }
    class LessonUi { +String id; +String title; +String description; +String durationLabel; +Boolean isRequired; +String requiredGateLabel; +Boolean completed }
    LearnUiState --> LessonTrackUi
    LessonTrackUi --> LessonUi

    class ProgressUiState { +ProgressMetricUi workouts; +ProgressMetricUi totalSets; +ProgressMetricUi meanRir; +List(RirBucketUi) rirBuckets; +List(OneRmEstimateUi) oneRmEstimates }
    class ProgressMetricUi { +String label; +String value; +String targetLabel; +Boolean onTrack }
    class RirBucketUi { +String label; +Int count }
    class OneRmEstimateUi { +String exercise; +String estimateLabel }
    ProgressUiState --> ProgressMetricUi
    ProgressUiState --> RirBucketUi
    ProgressUiState --> OneRmEstimateUi

    class SessionLogDraft { +String draftId; +List(SetLogDraft) sets; +Int durationMinutes; +Int perceivedExertion; +CoachToastUi activeToast; +Set(String) missingRirSetIds }
    class SetLogDraft {
      +String id
      +String exercise
      +Int setNumber
      +Int targetRepsLow
      +Int targetRepsHigh
      +Float targetWeightKg
      +Int completedReps
      +Float weightKg
      +Int rir
      +Boolean rirRequired
      +UnilateralSide unilateralSide
      +Int previousReps
      +Float previousWeightKg
      +SetAdvice advice
      +Long updatedAtEpochMillis
      +List(SetLogHistoryEntry) history
      +Boolean isTimed
      +Int targetSeconds
      +Int completedSeconds
    }
    class CoachToastUi { +String setId; +SetAdvice advice; +String headline; +String detail }
    class SessionSummaryUi { +Long sessionId; +Int durationMinutes; +List(String) accomplishments }
    SessionLogDraft --> SetLogDraft
    SessionLogDraft --> CoachToastUi
```
