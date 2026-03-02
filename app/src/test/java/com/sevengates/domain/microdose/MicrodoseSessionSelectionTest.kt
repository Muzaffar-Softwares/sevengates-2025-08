package com.sevengates.domain.microdose

import com.sevengates.data.microdose.MicrodoseRulesLoader
import com.sevengates.fixtures.FixtureLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MicrodoseSessionSelectionTest {
    private val fixtures = FixtureLoader()
    private val loader = MicrodoseRulesLoader()

    private fun engine(): MicrodoseEngine {
        val json = fixtures.loadText("microdose/mvp_rules_v2.json")
        return MicrodoseEngine(loader.parse(json))
    }

    @Suppress("LongParameterList")
    private fun baseInput(
        readiness: MicrodoseReadinessCheck,
        done: RollingDoneCounts,
        targets: RollingTargetCounts,
        lastStrengthEpochDay: Long? = null,
        lastZone5EpochDay: Long? = null,
        zone2Total: Int = 10,
        symptomFlagsAny: Boolean = false,
        zone5PausedUntilEpochDay: Long? = null,
        sameDayHasStrengthLogged: Boolean = false,
        sameDayHasPlyometricsPrimerLogged: Boolean = false,
    ): MicrodoseDecisionInput {
        return MicrodoseDecisionInput(
            dateEpochDay = 10_000L,
            readinessCheck = readiness,
            rollingDone = done,
            targets = targets,
            lastStrengthEpochDay = lastStrengthEpochDay,
            lastZone5EpochDay = lastZone5EpochDay,
            zone2SessionsCompletedTotal = zone2Total,
            symptomFlagsAny = symptomFlagsAny,
            zone5PausedUntilEpochDay = zone5PausedUntilEpochDay,
            sameDayHasStrengthLogged = sameDayHasStrengthLogged,
            sameDayHasPlyometricsPrimerLogged = sameDayHasPlyometricsPrimerLogged,
        )
    }

    @Test
    fun `GREEN + strength needed and spacing ok selects strength planned`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.OK,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 0,
                            zone2Done = 0,
                            mobilityDone = 0,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                    lastStrengthEpochDay = 9_997L,
                ),
            )

        assertEquals(MicrodoseSessionType.STRENGTH_PLANNED, decision.sessionType)
        assertEquals("green_strength_needed", decision.reasonKey)
    }

    @Test
    fun `GREEN + zone5 needed selects zone5 when eligible and spaced`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.HIGH,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 2,
                            zone2Done = 6,
                            mobilityDone = 1,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                    lastZone5EpochDay = 9_997L,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE5, decision.sessionType)
        assertEquals("green_zone5_needed", decision.reasonKey)
    }

    @Test
    fun `GREEN + zone5 blocked by insufficient zone2 base falls back to zone2`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.OK,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 2,
                            zone2Done = 0,
                            mobilityDone = 0,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                    zone2Total = 5,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2, decision.sessionType)
    }

    @Test
    fun `GREEN + zone5 blocked by pause falls back to zone2`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.OK,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 2,
                            zone2Done = 0,
                            mobilityDone = 0,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                    zone5PausedUntilEpochDay = 10_002L,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2, decision.sessionType)
    }

    @Test
    fun `GREEN + zone5 blocked by spacing falls back to zone2`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.OK,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 2,
                            zone2Done = 0,
                            mobilityDone = 0,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                    lastZone5EpochDay = 9_999L,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2, decision.sessionType)
    }

    @Test
    fun `YELLOW with strength needed selects modified strength`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.LOW,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 0,
                            zone2Done = 0,
                            mobilityDone = 0,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                ),
            )

        assertEquals(MicrodoseSessionType.STRENGTH_MODIFIED, decision.sessionType)
    }

    @Test
    fun `YELLOW with strength needed but spacing blocked selects zone2 or mobility`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.LOW,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 0,
                            zone2Done = 0,
                            mobilityDone = 0,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                    lastStrengthEpochDay = 9_999L,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2_OR_MOBILITY, decision.sessionType)
    }

    @Test
    fun `GREEN zone5 blocked when primer logged same day falls back to zone2`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.NONE,
                            painRegion = PainRegion.NONE,
                            energy = EnergyLevel.HIGH,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 2,
                            zone2Done = 0,
                            mobilityDone = 0,
                            zone5Done = 0,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                    sameDayHasPlyometricsPrimerLogged = true,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2, decision.sessionType)
    }

    @Test
    fun `RED selects mobility recovery`() {
        val engine = engine()
        val decision =
            engine.decide(
                baseInput(
                    readiness =
                        MicrodoseReadinessCheck(
                            painLevel = PainLevel.SIGNIFICANT,
                            painRegion = PainRegion.OTHER,
                            energy = EnergyLevel.OK,
                        ),
                    done =
                        RollingDoneCounts(
                            strengthDone = 2,
                            zone2Done = 2,
                            mobilityDone = 1,
                            zone5Done = 1,
                        ),
                    targets =
                        RollingTargetCounts(
                            strengthTarget = 2,
                            zone2Target = 2,
                            mobilityTarget = 1,
                            zone5Target = 1,
                        ),
                ),
            )

        assertEquals(MicrodoseSessionType.MOBILITY_RECOVERY, decision.sessionType)
    }
}
