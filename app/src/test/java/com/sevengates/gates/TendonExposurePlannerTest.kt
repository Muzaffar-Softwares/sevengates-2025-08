package com.sevengates.gates

import com.sevengates.fixtures.FixtureLoader
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TendonExposurePlannerTest {
    private val loader = FixtureLoader()
    private val engine = GateEngine()
    private val baseProfile =
        UserProfile(
            ageBand = AgeBand.AGE_35_55,
            trainingAge = TrainingAge.INTERMEDIATE,
            bodyMassBand = BodyMassBand.KG_70_90,
        )

    private fun loadAcwr(path: String): List<Double> {
        val json = loader.loadText(path)
        return json
            .trim()
            .removePrefix("[")
            .removeSuffix("]")
            .split(',')
            .map { it.trim().toDouble() }
    }

    @Test
    fun `baseline plan schedules three exposures with 48h spacing`() {
        val plan =
            engine.planTendonWeek(
                TendonExposureContext(
                    weekStart = LocalDate.of(2025, 1, 6),
                    profile = baseProfile,
                    acwrWindow28 = loadAcwr("gates/tendon_baseline_acwr.json"),
                    readiness = TendonReadiness.GREEN,
                    painNow = 2,
                    pain48h = 1,
                    targetDeload = false,
                    lastProgression = null,
                ),
            )

        assertEquals(3, plan.exposures.size)
        assertTrue(plan.gatingFlags.isEmpty())
        val dates = plan.exposures.map { it.date }.sorted()
        assertEquals(LocalDate.of(2025, 1, 6), dates[0])
        assertEquals(LocalDate.of(2025, 1, 9), dates[1])
        assertEquals(LocalDate.of(2025, 1, 11), dates[2])
        val spacing = dates.zipWithNext { a, b -> ChronoUnit.HOURS.between(a.atStartOfDay(), b.atStartOfDay()) }
        assertTrue(spacing.all { it >= 48 })
        assertEquals(TendonPhase.ISOMETRICS, plan.activeProgression.phase)
        assertEquals(0, plan.activeProgression.step)
    }

    @Test
    fun `safe signals advance progression to next phase`() {
        val plan =
            engine.planTendonWeek(
                TendonExposureContext(
                    weekStart = LocalDate.of(2025, 1, 13),
                    profile = baseProfile,
                    acwrWindow28 = loadAcwr("gates/tendon_baseline_acwr.json"),
                    readiness = TendonReadiness.GREEN,
                    painNow = 0,
                    pain48h = 0,
                    targetDeload = false,
                    lastProgression = TendonProgression(TendonPhase.ISOMETRICS, step = 1),
                ),
            )

        assertEquals(TendonPhase.SLOW_ECCENTRICS, plan.activeProgression.phase)
        assertEquals(0, plan.activeProgression.step)
    }

    @Test
    fun `pain above threshold regresses progression and trims exposures`() {
        val plan =
            engine.planTendonWeek(
                TendonExposureContext(
                    weekStart = LocalDate.of(2025, 1, 20),
                    profile = baseProfile,
                    acwrWindow28 = loadAcwr("gates/tendon_baseline_acwr.json"),
                    readiness = TendonReadiness.YELLOW,
                    painNow = 5,
                    pain48h = 3,
                    targetDeload = false,
                    lastProgression = TendonProgression(TendonPhase.SLOW_ECCENTRICS, step = 1),
                ),
            )

        assertEquals(2, plan.exposures.size)
        assertTrue(plan.gatingFlags.contains(TendonGateFlag.PAIN_HIGH))
        assertEquals(TendonPhase.ISOMETRICS, plan.activeProgression.phase)
        assertEquals(0, plan.activeProgression.step)
    }

    @Test
    fun `acwr overload gates plan and trims exposures`() {
        val plan =
            engine.planTendonWeek(
                TendonExposureContext(
                    weekStart = LocalDate.of(2025, 1, 27),
                    profile = baseProfile,
                    acwrWindow28 = loadAcwr("gates/tendon_acwr_overload.json"),
                    readiness = TendonReadiness.GREEN,
                    painNow = 1,
                    pain48h = 1,
                    targetDeload = false,
                    lastProgression = TendonProgression(TendonPhase.SLOW_ECCENTRICS, step = 0),
                ),
            )

        assertEquals(2, plan.exposures.size)
        assertTrue(plan.gatingFlags.contains(TendonGateFlag.ACWR_HIGH))
        val dates = plan.exposures.map { it.date }.sorted()
        val spacing = dates.zipWithNext { a, b -> ChronoUnit.HOURS.between(a.atStartOfDay(), b.atStartOfDay()) }
        assertTrue(spacing.all { it >= 48 })
    }
}
