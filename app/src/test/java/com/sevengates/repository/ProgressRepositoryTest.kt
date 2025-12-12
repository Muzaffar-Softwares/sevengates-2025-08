package com.sevengates.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.Session
import com.sevengates.db.SessionType
import com.sevengates.db.StrengthSet
import com.sevengates.progress.ProgressDashboardData
import com.sevengates.progress.ProgressKpiSummary
import com.sevengates.progress.ProgressRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
class ProgressRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: ProgressRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        val clock = Clock.fixed(Instant.parse("2025-02-01T00:00:00Z"), ZoneOffset.UTC)
        repository = ProgressRepository(db.sessionDao(), db.strengthSetDao(), clock)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun dashboard_summarisesKpisWithGreenBands() {
        seedFourWeekProgram(baseDate = LocalDate.of(2025, 1, 31))
        val dashboard = repository.loadDashboard()

        assertWorkoutsMetric(dashboard)
        assertTotalSetsMetric(dashboard)
        assertMeanRirMetric(dashboard)
        assertRirDistribution(dashboard)
        assertOneRmEstimates(dashboard)
        assertSummaryTargets(dashboard.kpiSummary)
    }

    private fun seedFourWeekProgram(baseDate: LocalDate) {
        val sessionDao = db.sessionDao()
        val strengthSetDao = db.strengthSetDao()
        repeat(4) { weekOffset ->
            listOf(0L, 2L, 4L).forEach { dayOffset ->
                val sessionDate = baseDate.minusWeeks(weekOffset.toLong()).minusDays(dayOffset)
                val sessionId =
                    sessionDao.insert(
                        Session(
                            date = sessionDate,
                            type = SessionType.STRENGTH,
                            durationMinutes = 45,
                            perceivedExertion = 7,
                        ),
                    )
                strengthSetDao.insertAll(buildStrengthSets(sessionId))
            }
        }
    }

    private fun buildStrengthSets(sessionId: Long): List<StrengthSet> {
        return buildList {
            repeat(2) {
                add(
                    StrengthSet(
                        sessionId = sessionId,
                        exercise = "Trap-bar Deadlift",
                        reps = 5,
                        weightKg = 120f,
                        rir = 1,
                    ),
                )
            }
            repeat(4) {
                add(
                    StrengthSet(
                        sessionId = sessionId,
                        exercise = "Split Squat",
                        reps = 8,
                        weightKg = 24f,
                        rir = 2,
                    ),
                )
            }
        }
    }

    private fun assertWorkoutsMetric(dashboard: ProgressDashboardData) {
        assertEquals(3f, dashboard.workoutsPerWeek, 0.001f)
        assertTrue(dashboard.workoutsTargetMet)
    }

    private fun assertTotalSetsMetric(dashboard: ProgressDashboardData) {
        assertEquals(18f, dashboard.totalSetsPerWeek, 0.001f)
        assertTrue(dashboard.totalSetsTargetMet)
    }

    private fun assertMeanRirMetric(dashboard: ProgressDashboardData) {
        assertEquals(1.7f, dashboard.meanRir)
        assertTrue(dashboard.meanRirTargetMet)
    }

    private fun assertRirDistribution(dashboard: ProgressDashboardData) {
        val buckets = dashboard.rirBuckets
        assertEquals(24, buckets["1"])
        assertEquals(48, buckets["2"])
    }

    private fun assertOneRmEstimates(dashboard: ProgressDashboardData) {
        val estimates = dashboard.oneRmEstimates
        assertTrue(estimates.isNotEmpty())
        assertEquals("Trap-bar Deadlift", estimates.first().exercise)
        assertEquals(140f, estimates.first().estimateKg, 0.5f)
    }

    private fun assertSummaryTargets(summary: ProgressKpiSummary) {
        assertTrue(summary.workoutsTargetMet)
        assertTrue(summary.totalSetsTargetMet)
        assertTrue(summary.meanRirTargetMet)
    }
}
