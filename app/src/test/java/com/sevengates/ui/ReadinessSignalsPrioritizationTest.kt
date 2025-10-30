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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@DisplayName("Readiness Signals Prioritization")
class ReadinessSignalsPrioritizationTest {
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
    @DisplayName("Returns all three signals for basic log")
    fun `returns all three signals for basic log`() {
        val readiness = ReadinessSummary(headline = "Ready", details = emptyList())
        val log = DailyLogEntry(proteinMet = true, creatineTaken = false, sleepHours = 7.5f)

        val result = viewModel.testPrioritizeReadinessSignals(readiness, log)

        assertEquals(3, result.size)
        assertTrue(result.any { it.id == "sleep" })
        assertTrue(result.any { it.id == "protein" })
        assertTrue(result.any { it.id == "creatine" })
    }

    @Test
    @DisplayName("Sleep signal is GREEN when >= 7 hours")
    fun `sleep signal is GREEN when 7 or more hours`() {
        val readiness = ReadinessSummary(headline = "Ready", details = emptyList())
        val log = DailyLogEntry(sleepHours = 8.0f)

        val result = viewModel.testPrioritizeReadinessSignals(readiness, log)

        val sleepSignal = result.first { it.id == "sleep" }
        assertEquals(SignalStatus.GREEN, sleepSignal.status)
        assertEquals("Z", sleepSignal.monogram)
    }

    @Test
    @DisplayName("Sleep signal is YELLOW when 6-7 hours")
    fun `sleep signal is YELLOW when between 6 and 7 hours`() {
        val readiness = ReadinessSummary(headline = "Advisory", details = emptyList())
        val log = DailyLogEntry(sleepHours = 6.5f)

        val result = viewModel.testPrioritizeReadinessSignals(readiness, log)

        val sleepSignal = result.first { it.id == "sleep" }
        assertEquals(SignalStatus.YELLOW, sleepSignal.status)
    }

    @Test
    @DisplayName("Sleep signal is RED when < 6 hours")
    fun `sleep signal is RED when less than 6 hours`() {
        val readiness = ReadinessSummary(headline = "Recovery", details = emptyList())
        val log = DailyLogEntry(sleepHours = 5.5f)

        val result = viewModel.testPrioritizeReadinessSignals(readiness, log)

        val sleepSignal = result.first { it.id == "sleep" }
        assertEquals(SignalStatus.RED, sleepSignal.status)
    }

    @Test
    @DisplayName("Protein signal is GREEN when met")
    fun `protein signal is GREEN when target met`() {
        val readiness = ReadinessSummary(headline = "Ready", details = emptyList())
        val log = DailyLogEntry(proteinMet = true)

        val result = viewModel.testPrioritizeReadinessSignals(readiness, log)

        val proteinSignal = result.first { it.id == "protein" }
        assertEquals(SignalStatus.GREEN, proteinSignal.status)
        assertEquals("P", proteinSignal.monogram)
        assertTrue(proteinSignal.value.contains("Target met"))
    }

    @Test
    @DisplayName("Signals are sorted by status (RED > YELLOW > GREEN)")
    fun `signals are sorted by status priority`() {
        val readiness = ReadinessSummary(headline = "Mixed", details = emptyList())
        val log = DailyLogEntry(proteinMet = true, creatineTaken = false, sleepHours = 5.0f)

        val result = viewModel.testPrioritizeReadinessSignals(readiness, log)

        val sleepSignal = result.first { it.id == "sleep" }
        assertEquals(SignalStatus.RED, sleepSignal.status)
        
        val greenSignal = result.first { it.id == "protein" }
        assertEquals(SignalStatus.GREEN, greenSignal.status)
        
        val sleepIndex = result.indexOf(sleepSignal)
        val greenIndex = result.indexOf(greenSignal)
        assertTrue(sleepIndex < greenIndex, "RED signal should come before GREEN signal")
    }
}

private fun AppViewModel.testPrioritizeReadinessSignals(
    readiness: ReadinessSummary,
    log: DailyLogEntry,
): List<ReadinessSignal> {
    val method =
        AppViewModel::class.java.getDeclaredMethod(
            "prioritizeReadinessSignals",
            ReadinessSummary::class.java,
            DailyLogEntry::class.java,
        )
    method.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    return method.invoke(this, readiness, log) as List<ReadinessSignal>
}
