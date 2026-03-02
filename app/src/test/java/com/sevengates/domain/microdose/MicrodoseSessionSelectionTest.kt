package com.sevengates.domain.microdose

import com.sevengates.data.microdose.MicrodoseRulesLoader
import com.sevengates.fixtures.FixtureLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MicrodoseSessionSelectionTest {
    private val fixtures = FixtureLoader()
    private val loader = MicrodoseRulesLoader()

    private fun engine(
        minHoursBetweenStrengthOverride: Int? = null,
        minHoursBetweenZone5Override: Int? = null,
        zone5StackingBlocksOverride: Set<String>? = null,
    ): MicrodoseEngine {
        val json = fixtures.loadText("microdose/mvp_rules_v2.json")
        val parsed = loader.parse(json)
        val withStrengthSpacing =
            if (minHoursBetweenStrengthOverride == null) {
                parsed
            } else {
                parsed.copy(
                    sessionSelection =
                        parsed.sessionSelection.copy(
                            spacingRules =
                                parsed.sessionSelection.spacingRules.copy(
                                    minHoursBetweenStrength = minHoursBetweenStrengthOverride,
                                ),
                        ),
                )
            }
        val withZone5Spacing =
            if (minHoursBetweenZone5Override == null) {
                withStrengthSpacing
            } else {
                withStrengthSpacing.copy(
                    zone5 =
                        withStrengthSpacing.zone5.copy(
                            caps =
                                withStrengthSpacing.zone5.caps.copy(
                                    minHoursBetweenZone5 = minHoursBetweenZone5Override,
                                ),
                        ),
                )
            }
        val config =
            if (zone5StackingBlocksOverride == null) {
                withZone5Spacing
            } else {
                withZone5Spacing.copy(
                    zone5 =
                        withZone5Spacing.zone5.copy(
                            stackingBlocks =
                                withZone5Spacing.zone5.stackingBlocks.copy(
                                    blockIfSameDayHas = zone5StackingBlocksOverride,
                                ),
                        ),
                )
            }
        return MicrodoseEngine(config)
    }

    @Suppress("LongParameterList")
    private fun baseInput(
        readiness: MicrodoseReadinessCheck,
        done: RollingDoneCounts,
        targets: RollingTargetCounts,
        zone5DoneRolling7d: Int = done.zone5Done,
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
            zone5DoneRolling7d = zone5DoneRolling7d,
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
    fun `GREEN + strength needed uses configured min hours between strength sessions`() {
        val engine = engine(minHoursBetweenStrengthOverride = 72)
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
                            zone5Target = 0,
                        ),
                    // Two days apart (48h) should fail when spacing is configured to 72h.
                    lastStrengthEpochDay = 9_998L,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2, decision.sessionType)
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
    fun `GREEN + zone5 cap uses rolling 7 day count`() {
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
                            zone2Done = 1,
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
                    zone5DoneRolling7d = 2,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2, decision.sessionType)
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
    fun `GREEN + zone5 needed uses configured min hours between zone5 sessions`() {
        val engine = engine(minHoursBetweenZone5Override = 72)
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
                    // Two days apart (48h) should fail when spacing is configured to 72h.
                    lastZone5EpochDay = 9_998L,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE2, decision.sessionType)
    }

    @Test
    fun `GREEN + zone5 ignores strength log when strength is removed from stacking blockers`() {
        val engine = engine(zone5StackingBlocksOverride = setOf("PLYOMETRICS_PRIMER"))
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
                    sameDayHasStrengthLogged = true,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE5, decision.sessionType)
    }

    @Test
    fun `GREEN + zone5 ignores plyometrics log when plyometrics is removed from stacking blockers`() {
        val engine = engine(zone5StackingBlocksOverride = setOf("STRENGTH_PLANNED"))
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
                    sameDayHasPlyometricsPrimerLogged = true,
                ),
            )

        assertEquals(MicrodoseSessionType.ZONE5, decision.sessionType)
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
