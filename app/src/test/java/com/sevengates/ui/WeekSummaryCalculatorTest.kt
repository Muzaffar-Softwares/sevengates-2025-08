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
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@DisplayName("Week Summary Calculator")
class WeekSummaryCalculatorTest {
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
    @DisplayName("Returns 7 days starting from Monday")
    fun `returns 7 days starting from Monday of current week`() {
        every { dayLogDao.getLastNDays(any()) } returns emptyList()

        val result = viewModel.testCalculateWeekSummary()

        assertNotNull(result)
        assertEquals(7, result.days.size)
        assertTrue(result.days[0].dayOfWeek in listOf("Mon", "Monday"))
        assertTrue(result.days[6].dayOfWeek in listOf("Sun", "Sunday"))
    }

    @Test
    @DisplayName("Marks today correctly")
    fun `marks today with isToday flag`() {
        val today = LocalDate.now(testClock)
        every { dayLogDao.getLastNDays(any()) } returns emptyList()

        val result = viewModel.testCalculateWeekSummary()

        val todayInWeek = result.days.find { it.isToday }
        assertNotNull(todayInWeek)
        assertEquals(
            today.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() },
            todayInWeek!!.dayOfWeek,
        )
    }

    @Test
    @DisplayName("Counts training days correctly")
    fun `counts training days when logs exist`() {
        val monday = LocalDate.now(testClock).with(DayOfWeek.MONDAY)
        val logs =
            listOf(
                DayLog(dateEpochDay = monday.toEpochDay(), workload = 100.0),
                DayLog(dateEpochDay = monday.plusDays(2).toEpochDay(), workload = 100.0),
                DayLog(dateEpochDay = monday.plusDays(4).toEpochDay(), workload = 100.0),
            )
        every { dayLogDao.getLastNDays(any()) } returns logs

        val result = viewModel.testCalculateWeekSummary()

        assertEquals(3, result.trainingDaysCount)
        assertTrue(result.days[0].hasTrained)
        assertFalse(result.days[1].hasTrained)
        assertTrue(result.days[2].hasTrained)
    }

    @Test
    @DisplayName("Shows week label")
    fun `shows week label with date range`() {
        every { dayLogDao.getLastNDays(any()) } returns emptyList()

        val result = viewModel.testCalculateWeekSummary()

        assertTrue(result.weekLabel.isNotEmpty())
        assertTrue(result.weekLabel.contains("-"))
    }

    @Test
    @DisplayName("Returns zero training days when no logs")
    fun `returns zero training days when no logs exist`() {
        every { dayLogDao.getLastNDays(any()) } returns emptyList()

        val result = viewModel.testCalculateWeekSummary()

        assertEquals(0, result.trainingDaysCount)
        assertFalse(result.days.any { it.hasTrained })
    }
}

private fun AppViewModel.testCalculateWeekSummary(): WeekSummary {
    val method =
        AppViewModel::class.java.getDeclaredMethod(
            "calculateWeekSummary",
        )
    method.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    return method.invoke(this) as WeekSummary
}
