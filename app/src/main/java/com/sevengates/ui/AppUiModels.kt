package com.sevengates.ui

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID

data class UserProfile(
    val sessionMinutes: Int,
    val caution: Boolean,
    val equipment: EquipmentOption,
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
)

data class TodayUiState(
    val readiness: ReadinessSummary,
    val sessionPreview: SessionPlanPreview,
    val snackDueCount: Int,
    val dailyLog: DailyLogEntry,
)

data class SetLogDraft(
    val id: String = UUID.randomUUID().toString(),
    val exercise: String,
    val setNumber: Int,
    val targetReps: Int,
    val targetWeightKg: Float,
    val completedReps: Int,
    val weightKg: Float,
)

data class SessionLogDraft(
    val sets: List<SetLogDraft>,
    val durationMinutes: Int,
    val perceivedExertion: Int,
)

data class SessionSummaryUi(
    val sessionId: Long,
    val durationMinutes: Int,
    val accomplishments: List<String>,
)

sealed interface AppRoute {
    object Loading : AppRoute

    object Onboarding : AppRoute

    object Today : AppRoute

    object LogSession : AppRoute

    object SessionSummary : AppRoute
}

data class AppUiState(
    val route: AppRoute = AppRoute.Loading,
    val profile: UserProfile? = null,
    val today: TodayUiState? = null,
    val sessionDraft: SessionLogDraft? = null,
    val summary: SessionSummaryUi? = null,
)

@Parcelize
data class OnboardingUiState(
    val sessionMinutes: Int = 30,
    val caution: Boolean = false,
    val equipment: EquipmentOption = EquipmentOption.BODYWEIGHT,
    val equipmentConfirmed: Boolean = false,
    val cautionAcknowledged: Boolean = false,
    val showAdvancedEquipment: Boolean = false,
) : Parcelable
