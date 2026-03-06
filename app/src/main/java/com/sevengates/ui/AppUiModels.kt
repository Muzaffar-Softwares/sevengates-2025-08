package com.sevengates.ui

import android.os.Parcelable
import com.sevengates.data.BaselineAssessment
import com.sevengates.data.EquipmentInventory
import com.sevengates.data.RestPreset
import com.sevengates.data.Sex
import com.sevengates.data.TextScalePreference
import com.sevengates.data.ThemePreference
import com.sevengates.data.UnitSystem
import com.sevengates.data.UserDecathlonGoals
import com.sevengates.domain.HeightValidator
import com.sevengates.domain.WeightValidator
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.SetLogHistoryEntry
import com.sevengates.domain.logger.UnilateralSide
import com.sevengates.domain.microdose.EffortBucket
import com.sevengates.domain.microdose.EnergyLevel
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion
import kotlinx.parcelize.Parcelize
import java.util.UUID

enum class AppTab(
    val label: String,
    val analyticsId: String,
) {
    Daily(label = "Daily", analyticsId = "daily"),
    Train(label = "Train", analyticsId = "train"),
    Progress(label = "Insights", analyticsId = "progress"),
    Learn(label = "Learn", analyticsId = "learn"),
    Profile(label = "Profile", analyticsId = "profile"),
}

data class UserProfile(
    val sessionMinutes: Int,
    val caution: Boolean,
    val equipment: EquipmentOption,
)

data class ProfileUiState(
    val settings: SettingsUiState,
)

data class SettingsUiState(
    val unitSystem: UnitSystem,
    val theme: ThemePreference,
    val textScale: TextScalePreference,
    val unitOptions: List<UnitSystem>,
    val themeOptions: List<ThemePreference>,
    val textScaleOptions: List<TextScalePreference>,
    val reduceMotion: Boolean,
    val highContrast: Boolean,
    val hapticsEnabled: Boolean,
    val restPresetOptions: List<RestPresetOption>,
    val selectedRestPresetId: String,
    val autoStartRest: Boolean,
    val healthIntegration: HealthIntegrationUi,
    val movementSnackConfig: com.sevengates.data.MovementSnackConfig,
    val selectedEquipment: EquipmentOption,
    val equipmentOptions: List<EquipmentOption>,
    val constraintRegions: Set<PainRegion>,
    val advancedLoggingEnabled: Boolean,
    val advancedModeEnabled: Boolean,
)

data class HealthIntegrationUi(
    val providerLabel: String,
    val connected: Boolean,
    val sleepGranted: Boolean,
    val restingHeartRateGranted: Boolean,
    val syncStatus: HealthSyncStatusUi,
    val manualSyncEnabled: Boolean,
)

data class HealthSyncStatusUi(
    val label: String,
    val detail: String?,
    val isError: Boolean,
    val isSyncing: Boolean,
)

data class RestPresetOption(
    val id: String,
    val label: String,
    val description: String,
    val preset: RestPreset,
)

@Parcelize
enum class EquipmentOption(val storageValue: String) : Parcelable {
    BODYWEIGHT("bodyweight"),
    DUMBBELLS("dumbbells"),
    BARBELLS("barbells"),
    FULL_GYM("full_gym"),
}

data class DailyLogEntry(
    val proteinMet: Boolean = false,
    val creatineTaken: Boolean = false,
    val sleepHours: Float = 7.0f,
    val weeklyStreak: Int = 0,
)

data class ReadinessSummary(
    val headline: String,
    val details: List<String>,
)

data class SessionPlanPreview(
    val headline: String,
    val bulletPoints: List<String>,
    val primaryActionLabel: String,
    val secondaryActionLabel: String = "Swap session",
    val swapFilters: List<SwapFilterUi> = emptyList(),
)

data class SwapFilterUi(
    val id: String,
    val label: String,
    val count: Int,
)

enum class FocusType {
    GREEN_DAY,
    RECOVERY_FOCUS,
    MILESTONE_READY,
    HABIT_REMINDER,
    WEEKLY_WIN,
}

sealed interface CtaAction {
    object StartSession : CtaAction

    object ViewSession : CtaAction

    object StartTest : CtaAction

    object ScrollToLog : CtaAction

    object ViewWeek : CtaAction
}

data class DailyFocusCard(
    val type: FocusType,
    val headline: String,
    val description: String,
    val icon: String,
    val primaryCtaLabel: String,
    val primaryCtaAction: CtaAction,
)

enum class SignalStatus {
    GREEN,
    YELLOW,
    RED,
}

data class ReadinessSignal(
    val id: String,
    val label: String,
    val value: String,
    val status: SignalStatus,
    val monogram: String,
    val explanation: String,
)

data class MicrodoseReadinessUiState(
    val painLevel: PainLevel = PainLevel.NONE,
    val painRegion: PainRegion? = null,
    val energy: EnergyLevel = EnergyLevel.OK,
    val submittedForToday: Boolean = false,
)

data class MicrodoseRecommendationUiState(
    val sessionTypeLabel: String,
    val durationMinutes: Int,
    val reasonText: String,
)

data class RollingTargetsUiState(
    val strengthDone: Int,
    val strengthTarget: Int,
    val zone2Done: Int,
    val zone2Target: Int,
    val mobilityDone: Int,
    val mobilityTarget: Int,
    val zone5Done: Int,
    val zone5Target: Int,
)

data class TodayUiState(
    val readiness: ReadinessSummary,
    val sessionPreview: SessionPlanPreview,
    val snackDueCount: Int,
    val dailyLog: DailyLogEntry,
    val focusCard: DailyFocusCard? = null,
    val readinessSignals: List<ReadinessSignal> = emptyList(),
    val weekSummary: WeekSummary? = null,
    val foundationState: FoundationUiState? = null,
    val snackTimelineItems: List<SnackTimelineItem> = emptyList(),
    val snacksCardExpanded: Boolean = false,
    val microdoseReadiness: MicrodoseReadinessUiState = MicrodoseReadinessUiState(),
    val microdoseRecommendation: MicrodoseRecommendationUiState? = null,
    val rollingTargets: RollingTargetsUiState? = null,
)

data class WeekSummary(
    val days: List<DaySummary>,
    val trainingDaysCount: Int,
    val weekLabel: String,
)

/**
 * UI state for the Foundation stability routine block.
 * Requirements: 1.1, 4.1
 */
data class FoundationUiState(
    val drills: List<com.sevengates.data.FoundationDrill>,
    val progress: com.sevengates.data.FoundationProgress,
    val tagline: String,
    val isCompleted: Boolean,
    val expandedDrillId: String? = null,
)

data class DaySummary(
    val dayOfWeek: String,
    val dayOfMonth: Int,
    val hasTrained: Boolean,
    val isToday: Boolean,
)

data class LessonTeaserUi(
    val title: String,
    val description: String,
    val actionLabel: String,
)

enum class PlannerDayStatus {
    Completed,
    Upcoming,
    Missed,
}

data class PlannerDayUi(
    val dayLabel: String,
    val status: PlannerDayStatus,
    val gateBadges: List<String>,
)

enum class ProgramSplit(val label: String) {
    THREE_DAY("3-day"),
    FOUR_DAY("4-day"),
    FIVE_DAY("5-day"),
    SIX_DAY("6-day"),
}

enum class ProgramGoal(val label: String) {
    STRENGTH("Strength"),
    HYPERTROPHY("Hypertrophy"),
    LONGEVITY("Longevity"),
}

data class GateProgressUi(
    val gateId: String,
    val unlocked: Boolean,
    val consecutivePasses: Int,
    val badgeLabel: String,
    val lockedMessage: String,
)

data class WarmupSetUi(
    val title: String,
    val subtitle: String,
)

data class ProgramBuilderUiState(
    val splitOptions: List<ProgramSplit>,
    val selectedSplit: ProgramSplit,
    val goalOptions: List<ProgramGoal>,
    val selectedGoal: ProgramGoal,
    val durationMinutesOptions: List<Int>,
    val selectedDurationMinutes: Int,
    val equipmentOptions: List<EquipmentOption>,
    val selectedEquipment: EquipmentOption,
    val gateProgress: List<GateProgressUi>,
    val lockedTemplatesMessage: String?,
    val warmupSets: List<WarmupSetUi>,
)

data class TrainUiState(
    val planner: List<PlannerDayUi>,
    val gateStates: List<GateTileState>,
    val safetyFlags: Set<String> = emptySet(),
    val plyoBudget: PlyoBudgetUi = PlyoBudgetUi(),
    val lessonTeaser: LessonTeaserUi? = null,
    val programBuilder: ProgramBuilderUiState? = null,
)

data class LearnUiState(
    val tracks: List<LessonTrackUi>,
)

data class LessonTrackUi(
    val title: String,
    val progressFraction: Float,
    val lessons: List<LessonUi>,
)

data class LessonUi(
    val id: String,
    val title: String,
    val description: String,
    val durationLabel: String,
    val isRequired: Boolean,
    val requiredGateLabel: String?,
    val completed: Boolean,
)

data class ProgressUiState(
    val workouts: ProgressMetricUi,
    val totalSets: ProgressMetricUi,
    val meanRir: ProgressMetricUi,
    val rirBuckets: List<RirBucketUi>,
    val oneRmEstimates: List<OneRmEstimateUi>,
)

data class ProgressMetricUi(
    val label: String,
    val value: String,
    val targetLabel: String,
    val onTrack: Boolean,
)

data class RirBucketUi(
    val label: String,
    val count: Int,
)

data class OneRmEstimateUi(
    val exercise: String,
    val estimateLabel: String,
)

data class SetLogDraft(
    val id: String = UUID.randomUUID().toString(),
    val exercise: String,
    val setNumber: Int,
    val targetRepsLow: Int,
    val targetRepsHigh: Int,
    val targetWeightKg: Float,
    val completedReps: Int,
    val weightKg: Float,
    val rir: Int? = null,
    val rirRequired: Boolean = true,
    val unilateralSide: UnilateralSide? = null,
    val previousReps: Int? = null,
    val previousWeightKg: Float? = null,
    val advice: SetAdvice? = null,
    val updatedAtEpochMillis: Long = 0,
    val history: List<SetLogHistoryEntry> = emptyList(),
    val isTimed: Boolean = false,
    val targetSeconds: Int? = null,
    val completedSeconds: Int? = null,
)

enum class StrengthSessionMode {
    PLANNED,
    MODIFIED,
}

data class SessionLogDraft(
    val draftId: String,
    val sets: List<SetLogDraft>,
    val durationMinutes: Int,
    val mode: StrengthSessionMode = StrengthSessionMode.PLANNED,
    val modeReason: String? = null,
    val activeToast: CoachToastUi? = null,
    val missingRirSetIds: Set<String> = emptySet(),
    val foundationState: FoundationUiState? = null,
)

data class CoachToastUi(
    val setId: String,
    val advice: SetAdvice,
    val headline: String,
    val detail: String,
)

data class SessionSummaryUi(
    val sessionId: Long,
    val durationMinutes: Int,
    val accomplishments: List<String>,
)

data class Zone5SessionUiState(
    val templateId: String,
    val hardSeconds: Int,
    val easySeconds: Int,
    val reps: Int,
    val totalDurationMinutes: Int,
    val modalityOptions: List<String>,
    val selectedModality: String,
    val effortBucket: EffortBucket? = null,
    val painLevel: PainLevel = PainLevel.NONE,
    val painRegion: PainRegion? = null,
)

data class Zone2SessionUiState(
    val targetDurationMinutes: Int,
    val cue: String,
    val optionalMinutesLogged: Int? = null,
)

data class MobilitySessionUiState(
    val targetDurationMinutes: Int,
    val recipe: String,
    val optionalMinutesLogged: Int? = null,
)

data class WeekTargetsUiState(
    val rollingTargets: RollingTargetsUiState,
    val nextBestSessionLabel: String,
    val note: String = "No overdue sessions; focus on hitting rolling targets.",
)

data class HistoryItemUi(
    val sessionId: Long,
    val dateLabel: String,
    val sessionTypeLabel: String,
    val durationLabel: String,
)

data class HistoryDetailUi(
    val sessionId: Long,
    val headline: String,
    val details: List<String>,
)

data class PowerPrimerUiState(
    val targetDurationMinutes: Int = 3,
    val completed: Boolean = true,
    val quietLandings: Boolean = true,
    val painLevel: PainLevel = PainLevel.NONE,
    val painRegion: PainRegion? = null,
)

sealed interface AppRoute {
    object Loading : AppRoute

    object Onboarding : AppRoute

    data class Tab(val tab: AppTab) : AppRoute

    object LogSession : AppRoute

    object Zone5Session : AppRoute

    object Zone2Session : AppRoute

    object MobilitySession : AppRoute

    object PowerPrimer : AppRoute

    object WeekTargets : AppRoute

    object History : AppRoute

    object HistoryDetail : AppRoute

    object SessionSummary : AppRoute
}

data class AppUiState(
    val route: AppRoute = AppRoute.Loading,
    val currentTab: AppTab = AppTab.Daily,
    val profile: UserProfile? = null,
    val profileUi: ProfileUiState? = null,
    val today: TodayUiState? = null,
    val train: TrainUiState? = null,
    val progress: ProgressUiState? = null,
    val learn: LearnUiState? = null,
    val sessionDraft: SessionLogDraft? = null,
    val zone5Session: Zone5SessionUiState? = null,
    val zone2Session: Zone2SessionUiState? = null,
    val mobilitySession: MobilitySessionUiState? = null,
    val powerPrimerSession: PowerPrimerUiState? = null,
    val weekTargets: WeekTargetsUiState? = null,
    val historyItems: List<HistoryItemUi> = emptyList(),
    val historyDetail: HistoryDetailUi? = null,
    val summary: SessionSummaryUi? = null,
    val featureFlags: Map<String, String> = emptyMap(),
)

/**
 * Represents the current step in the onboarding flow.
 * 7-step flow for comprehensive onboarding.
 */
@Parcelize
enum class OnboardingStep : Parcelable {
    /** 1. Hero screen with value proposition */
    HERO,

    /** 2. Personal details: age, sex, height, weight */
    ABOUT_YOU,

    /** 3. Centenarian Decathlon goal selection */
    DECATHLON,

    /** 4. Baseline fitness assessment (optional) */
    BASELINE,

    /** 5. Equipment inventory and default session length */
    EQUIPMENT,

    /** 6. Safety mode and movement snacks */
    SAFETY,

    /** 7. Plan preview with Decathlon gap analysis */
    PLAN_PREVIEW,
}

@Parcelize
data class OnboardingUiState(
    val currentStep: OnboardingStep = OnboardingStep.HERO,
    // Step 2: Personal details
    val age: Int? = null,
    val sex: Sex? = null,
    val heightCm: Float? = null,
    val heightUnitSystem: UnitSystem = UnitSystem.Metric,
    val weightKg: Float? = null,
    val weightUnitSystem: UnitSystem = UnitSystem.Metric,
    // Step 3: Decathlon goals
    val decathlonGoals: UserDecathlonGoals = UserDecathlonGoals(),
    // Step 4: Baseline assessment
    val baseline: BaselineAssessment = BaselineAssessment.EMPTY,
    val baselineSkipped: Boolean = false,
    // Step 5: Equipment and session length
    val defaultSessionMinutes: Int = 30,
    val equipment: EquipmentOption = EquipmentOption.BODYWEIGHT,
    val equipmentInventory: EquipmentInventory = EquipmentInventory.BODYWEIGHT_ONLY,
    // Step 6: Safety
    val caution: Boolean = false,
    val cautionAcknowledged: Boolean = false,
    val movementSnackEnabled: Boolean = true,
    // UI state
    val showAdvancedEquipment: Boolean = false,
) : Parcelable {
    val isHeightValid: Boolean
        get() = heightCm?.let { HeightValidator.isValid(it) } == true

    val isWeightValid: Boolean
        get() = weightKg?.let { WeightValidator.isValid(it) } == true

    val personalDetailsComplete: Boolean
        get() =
            age != null &&
                sex != null &&
                heightCm != null &&
                isHeightValid &&
                weightKg != null &&
                isWeightValid

    val decathlonGoalsComplete: Boolean
        get() = decathlonGoals.hasMinimumGoals

    val baselineComplete: Boolean
        get() = baseline.isComplete || baselineSkipped
}
