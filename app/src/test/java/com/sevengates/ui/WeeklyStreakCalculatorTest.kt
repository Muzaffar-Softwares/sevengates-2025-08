package com.sevengates.ui

import com.sevengates.data.microdose.MicrodoseRulesLoader
import com.sevengates.db.DayLog
import com.sevengates.db.DayLogDao
import com.sevengates.fixtures.FixtureLoader
import io.mockk.every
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
import java.time.LocalDate
import java.time.ZoneId

@DisplayName("Weekly Streak Calculator")
class WeeklyStreakCalculatorTest {
    private lateinit var viewModel: AppViewModel
    private lateinit var dayLogDao: DayLogDao
    private val testClock = Clock.fixed(Instant.parse("2025-11-05T12:00:00Z"), ZoneId.of("UTC"))

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        dayLogDao = mockk(relaxed = true)
        viewModel =
            AppViewModel(
                preferencesRepository = mockk(relaxed = true),
                sessionRepository = mockk(relaxed = true),
                dayLogDao = dayLogDao,
                movementSnackDao = mockk(relaxed = true),
                eventLogger = mockk(relaxed = true),
                equipmentRepository = mockk(relaxed = true),
                lessonRepository = mockk(relaxed = true),
                progressRepository = mockk(relaxed = true),
                healthIntegrationRepository = mockk(relaxed = true),
                balanceLogDao = mockk(relaxed = true),
                carryLogDao = mockk(relaxed = true),
                sessionDao = mockk(relaxed = true),
                microdoseReadinessDao = mockk(relaxed = true),
                microdoseRecommendationDao = mockk(relaxed = true),
                zone5SessionLogDao = mockk(relaxed = true),
                microdoseRulesConfig =
                    MicrodoseRulesLoader().parse(
                        FixtureLoader().loadText("microdose/mvp_rules_v2.json"),
                    ),
                clock = testClock,
            )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("Returns 0 when no logs exist")
    fun `returns zero streak when no logs`() {
        every { dayLogDao.getLastNDays(any()) } returns emptyList()

        val result = viewModel.testCalculateWeeklyStreak()

        assertEquals(0, result)
    }

    @Test
    @DisplayName("Returns 1 for today only")
    fun `returns 1 for single day log`() {
        val today = LocalDate.now(testClock).toEpochDay()
        every { dayLogDao.getLastNDays(any()) } returns
            listOf(
                DayLog(dateEpochDay = today, workload = 100.0, proteinMet = true),
            )

        val result = viewModel.testCalculateWeeklyStreak()

        assertEquals(1, result)
    }

    @Test
    @DisplayName("Returns consecutive streak")
    fun `returns consecutive streak count`() {
        val today = LocalDate.now(testClock)
        val logs =
            listOf(
                DayLog(dateEpochDay = today.toEpochDay(), workload = 100.0, proteinMet = true),
                DayLog(dateEpochDay = today.minusDays(1).toEpochDay(), workload = 100.0, proteinMet = true),
                DayLog(dateEpochDay = today.minusDays(2).toEpochDay(), workload = 100.0, proteinMet = true),
            )
        every { dayLogDao.getLastNDays(any()) } returns logs

        val result = viewModel.testCalculateWeeklyStreak()

        assertEquals(3, result)
    }

    @Test
    @DisplayName("Stops at first gap")
    fun `stops counting at first gap in logs`() {
        val today = LocalDate.now(testClock)
        val logs =
            listOf(
                DayLog(dateEpochDay = today.toEpochDay(), workload = 100.0, proteinMet = true),
                DayLog(dateEpochDay = today.minusDays(1).toEpochDay(), workload = 100.0, proteinMet = true),
                // Gap on day 3
                DayLog(dateEpochDay = today.minusDays(3).toEpochDay(), workload = 100.0, proteinMet = true),
            )
        every { dayLogDao.getLastNDays(any()) } returns logs

        val result = viewModel.testCalculateWeeklyStreak()

        assertEquals(2, result)
    }

    @Test
    @DisplayName("Caps at 7 days")
    fun `caps streak at 7 days`() {
        val today = LocalDate.now(testClock)
        val logs =
            (0..9).map { offset ->
                DayLog(
                    dateEpochDay = today.minusDays(offset.toLong()).toEpochDay(),
                    workload = 100.0,
                    proteinMet = true,
                )
            }
        every { dayLogDao.getLastNDays(any()) } returns logs

        val result = viewModel.testCalculateWeeklyStreak()

        assertEquals(7, result)
    }
}

private fun AppViewModel.testCalculateWeeklyStreak(): Int {
    val method =
        AppViewModel::class.java.getDeclaredMethod(
            "calculateWeeklyStreak",
        )
    method.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    return method.invoke(this) as Int
}
