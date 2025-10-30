package com.sevengates.ui

import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DayLogDao
import com.sevengates.db.MovementSnackDao
import com.sevengates.metrics.EventLogger
import com.sevengates.progress.ProgressRepository
import com.sevengates.repository.EquipmentRepository
import com.sevengates.repository.HealthIntegrationRepository
import com.sevengates.repository.LessonRepository
import com.sevengates.repository.SessionRepository
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@DisplayName("Hero State Calculator")
class HeroStateCalculatorTest {
    private lateinit var viewModel: AppViewModel
    private val fixedClock = Clock.fixed(Instant.parse("2025-10-28T12:00:00Z"), ZoneId.of("UTC"))
    private val testDispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel =
            AppViewModel(
                preferencesRepository = mockk(relaxed = true),
                sessionRepository = mockk(relaxed = true),
                dayLogDao = mockk(relaxed = true),
                movementSnackDao = mockk(relaxed = true),
                eventLogger = mockk(relaxed = true),
                equipmentRepository = mockk(relaxed = true),
                lessonRepository = mockk(relaxed = true),
                progressRepository = mockk(relaxed = true),
                healthIntegrationRepository = mockk(relaxed = true),
                clock = fixedClock,
                ioDispatcher = testDispatcher,
            )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("GREEN_DAY when all signals optimal")
    fun `returns GREEN_DAY when all signals optimal`() {
        val readiness = ReadinessSummary(headline = "Ready for strength", details = listOf("Sleep good"))
        val log = DailyLogEntry(proteinMet = true, creatineTaken = true, sleepHours = 8.0f)
        val profile = UserProfile(sessionMinutes = 30, caution = false, equipment = EquipmentOption.BODYWEIGHT)

        val result = viewModel.testCalculateHeroFocus(readiness, log, profile)

        assertEquals(FocusType.GREEN_DAY, result.type)
        assertEquals("You're primed for training", result.headline)
        assertEquals("💪", result.icon)
        assertEquals("Start Session", result.primaryCtaLabel)
    }

    @Test
    @DisplayName("RECOVERY_FOCUS when caution mode enabled")
    fun `returns RECOVERY_FOCUS when caution mode enabled`() {
        val readiness = ReadinessSummary(headline = "Safety mode", details = emptyList())
        val log = DailyLogEntry(sleepHours = 7.0f)
        val profile = UserProfile(sessionMinutes = 30, caution = true, equipment = EquipmentOption.BODYWEIGHT)

        val result = viewModel.testCalculateHeroFocus(readiness, log, profile)

        assertEquals(FocusType.RECOVERY_FOCUS, result.type)
        assertEquals("Your body needs recovery today", result.headline)
        assertEquals("🛡️", result.icon)
        assertEquals("View Plan", result.primaryCtaLabel)
    }

    @Test
    @DisplayName("RECOVERY_FOCUS when sleep below 6 hours")
    fun `returns RECOVERY_FOCUS when sleep below 6 hours`() {
        val readiness = ReadinessSummary(headline = "Advisory", details = emptyList())
        val log = DailyLogEntry(sleepHours = 5.5f)
        val profile = UserProfile(sessionMinutes = 30, caution = false, equipment = EquipmentOption.BODYWEIGHT)

        val result = viewModel.testCalculateHeroFocus(readiness, log, profile)

        assertEquals(FocusType.RECOVERY_FOCUS, result.type)
        assertEquals("Your body needs recovery today", result.headline)
    }

    @Test
    @DisplayName("HABIT_REMINDER when no recent logs")
    fun `returns HABIT_REMINDER when no recent logs`() {
        val readiness = ReadinessSummary(headline = "Ready", details = emptyList())
        val log = DailyLogEntry(proteinMet = false, creatineTaken = false, sleepHours = 7.0f)
        val profile = UserProfile(sessionMinutes = 30, caution = false, equipment = EquipmentOption.BODYWEIGHT)

        val result = viewModel.testCalculateHeroFocus(readiness, log, profile)

        assertEquals(FocusType.HABIT_REMINDER, result.type)
        assertEquals("Log your sleep and nutrition", result.headline)
        assertEquals("✅", result.icon)
        assertEquals("Quick Log", result.primaryCtaLabel)
    }

    @Test
    @DisplayName("WEEKLY_WIN on weekend")
    fun `returns WEEKLY_WIN on weekend`() {
        val saturdayClock = Clock.fixed(Instant.parse("2025-11-01T12:00:00Z"), ZoneId.of("UTC"))
        val weekendViewModel =
            AppViewModel(
                preferencesRepository = mockk(relaxed = true),
                sessionRepository = mockk(relaxed = true),
                dayLogDao = mockk(relaxed = true),
                movementSnackDao = mockk(relaxed = true),
                eventLogger = mockk(relaxed = true),
                equipmentRepository = mockk(relaxed = true),
                lessonRepository = mockk(relaxed = true),
                progressRepository = mockk(relaxed = true),
                healthIntegrationRepository = mockk(relaxed = true),
                clock = saturdayClock,
            )

        val readiness = ReadinessSummary(headline = "Ready", details = emptyList())
        val log = DailyLogEntry(proteinMet = true, creatineTaken = true, sleepHours = 8.0f)
        val profile = UserProfile(sessionMinutes = 30, caution = false, equipment = EquipmentOption.BODYWEIGHT)

        val result = weekendViewModel.testCalculateHeroFocus(readiness, log, profile)

        assertEquals(FocusType.WEEKLY_WIN, result.type)
        assertEquals("Keep the momentum going", result.headline)
        assertEquals("🎉", result.icon)
    }
}

private fun AppViewModel.testCalculateHeroFocus(
    readiness: ReadinessSummary,
    log: DailyLogEntry,
    profile: UserProfile,
): DailyFocusCard {
    val method =
        AppViewModel::class.java.getDeclaredMethod(
            "calculateHeroFocus",
            ReadinessSummary::class.java,
            DailyLogEntry::class.java,
            UserProfile::class.java,
        )
    method.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    return method.invoke(this, readiness, log, profile) as DailyFocusCard
}
