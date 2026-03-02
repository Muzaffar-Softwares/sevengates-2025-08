@file:Suppress("MaxLineLength")

package com.sevengates.domain.microdose

/**
 * Deterministic decision engine driven by persisted logs + [MicrodoseRulesConfig].
 * The decision tree is intentionally explicit to match the PRD/config v2.
 */
class MicrodoseEngine(
    private val config: MicrodoseRulesConfig,
) {
    @Suppress("ReturnCount")
    fun readinessStateFor(check: MicrodoseReadinessCheck): ReadinessState {
        for (rule in config.readiness.stateRules) {
            if (rule.otherwise) return rule.state
            if (rule.ifAny.any { conditionMatches(it, check) }) return rule.state
        }
        // Safe fallback when config is malformed.
        return ReadinessState.YELLOW
    }

    @Suppress("LongMethod", "ReturnCount")
    fun decide(input: MicrodoseDecisionInput): MicrodoseDecision {
        val readinessState = readinessStateFor(input.readinessCheck)

        val strengthNeeded = input.rollingDone.strengthDone < input.targets.strengthTarget
        val zone2Needed = input.rollingDone.zone2Done < input.targets.zone2Target
        val zone5Needed = input.rollingDone.zone5Done < input.targets.zone5Target

        val strengthSpacingOk =
            if (!config.sessionSelection.spacingRules.avoidConsecutiveStrength) {
                true
            } else {
                val minStrengthSpacingDays =
                    config.sessionSelection.spacingRules
                        .minHoursBetweenStrength
                        .toMinDaySpacing()
                input.lastStrengthEpochDay == null ||
                    (input.dateEpochDay - input.lastStrengthEpochDay) >= minStrengthSpacingDays
            }

        return when (readinessState) {
            ReadinessState.RED ->
                decision(
                    sessionType = MicrodoseSessionType.MOBILITY_RECOVERY,
                    readinessState = readinessState,
                    reasonKey = "red_readiness",
                )

            ReadinessState.YELLOW ->
                if (strengthNeeded && strengthSpacingOk) {
                    decision(
                        sessionType = MicrodoseSessionType.STRENGTH_MODIFIED,
                        readinessState = readinessState,
                        reasonKey = "yellow_readiness_strength_needed",
                    )
                } else {
                    decision(
                        sessionType = MicrodoseSessionType.ZONE2_OR_MOBILITY,
                        readinessState = readinessState,
                        reasonKey = "yellow_readiness_targets_met",
                    )
                }

            ReadinessState.GREEN -> {
                if (strengthNeeded && strengthSpacingOk) {
                    return decision(
                        sessionType = MicrodoseSessionType.STRENGTH_PLANNED,
                        readinessState = readinessState,
                        reasonKey = "green_strength_needed",
                    )
                }

                val zone5Decision =
                    decideZone5(
                        input = input,
                        readinessState = readinessState,
                        zone5Needed = zone5Needed,
                    )
                if (zone5Decision != null) return zone5Decision

                if (zone2Needed) {
                    return decision(
                        sessionType = MicrodoseSessionType.ZONE2,
                        readinessState = readinessState,
                        reasonKey = "green_zone2_needed",
                    )
                }

                decision(
                    sessionType = MicrodoseSessionType.MOBILITY_RECOVERY,
                    readinessState = readinessState,
                    reasonKey = "green_targets_met",
                )
            }
        }
    }

    fun zone5TemplateFor(trainingAge: MicrodoseTrainingAge): Zone5Template {
        val match =
            config.patterns.zone5.templates.firstOrNull { trainingAge in it.trainingAges }
        return match ?: config.patterns.zone5.templates.first()
    }

    @Suppress("CyclomaticComplexMethod", "ReturnCount")
    private fun decideZone5(
        input: MicrodoseDecisionInput,
        readinessState: ReadinessState,
        zone5Needed: Boolean,
    ): MicrodoseDecision? {
        if (!config.zone5.enabled) return null
        if (!zone5Needed) return null

        // Caps: do not recommend past the rolling cap.
        if (input.zone5DoneRolling7d >= config.zone5.caps.maxSessionsPerRolling7d) return null

        val eligibility = config.zone5.eligibility
        if (readinessState != eligibility.requireReadinessState) return null

        if (input.symptomFlagsAny) return null

        val pausedUntil = input.zone5PausedUntilEpochDay
        if (pausedUntil != null && input.dateEpochDay <= pausedUntil) return null

        val painRegionBlocked = input.readinessCheck.painRegion in eligibility.blockedIfPainRegionsAny
        if (painRegionBlocked) return null

        if (eligibility.pauseIfSignificantPain && input.readinessCheck.painLevel == PainLevel.SIGNIFICANT) return null

        if (input.zone2SessionsCompletedTotal < eligibility.minZone2SessionsCompleted) return null

        val minZone5SpacingDays = config.zone5.caps.minHoursBetweenZone5.toMinDaySpacing()
        val spacingOk =
            input.lastZone5EpochDay == null ||
                (input.dateEpochDay - input.lastZone5EpochDay) >= minZone5SpacingDays
        if (!spacingOk) return null

        if (isZone5BlockedByStacking(input)) return null

        return decision(
            sessionType = MicrodoseSessionType.ZONE5,
            readinessState = readinessState,
            reasonKey = "green_zone5_needed",
        )
    }

    private fun decision(
        sessionType: MicrodoseSessionType,
        readinessState: ReadinessState,
        reasonKey: String,
    ): MicrodoseDecision {
        val reasonText = config.explainability.reasonTemplates[reasonKey] ?: reasonKey
        return MicrodoseDecision(
            sessionType = sessionType,
            readinessState = readinessState,
            reasonKey = reasonKey,
            reasonText = reasonText,
            configVersion = config.appVersion,
        )
    }

    private fun conditionMatches(
        condition: ReadinessCondition,
        check: MicrodoseReadinessCheck,
    ): Boolean {
        return when (condition.field) {
            "pain_level" -> check.painLevel.name.equals(condition.equals, ignoreCase = true)
            "energy" -> check.energy.name.equals(condition.equals, ignoreCase = true)
            else -> false
        }
    }

    private fun Int.toMinDaySpacing(): Long {
        if (this <= 0) return 0L
        // We store history at epoch-day precision, so round hours up to full days.
        return (this + HOURS_PER_DAY - 1).toLong() / HOURS_PER_DAY
    }

    private fun isZone5BlockedByStacking(input: MicrodoseDecisionInput): Boolean {
        val stackingBlocks =
            config.zone5.stackingBlocks.blockIfSameDayHas
                .map { block -> block.trim().uppercase() }
                .toSet()

        val strengthBlocked =
            input.sameDayHasStrengthLogged &&
                stackingBlocks.any { it in STRENGTH_STACKING_BLOCKERS }
        val plyometricsBlocked =
            input.sameDayHasPlyometricsPrimerLogged &&
                STACKING_BLOCKER_PLYOMETRICS_PRIMER in stackingBlocks

        return strengthBlocked || plyometricsBlocked
    }

    private companion object {
        private const val HOURS_PER_DAY = 24
        private const val STACKING_BLOCKER_PLYOMETRICS_PRIMER = "PLYOMETRICS_PRIMER"
        private val STRENGTH_STACKING_BLOCKERS =
            setOf(
                "STRENGTH",
                "STRENGTH_PLANNED",
                "STRENGTH_MODIFIED",
            )
    }
}
