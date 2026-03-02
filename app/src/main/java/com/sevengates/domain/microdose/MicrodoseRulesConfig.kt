package com.sevengates.domain.microdose

data class MicrodoseRulesConfig(
    val appVersion: String,
    val readiness: ReadinessConfig,
    val weeklyTargets: WeeklyTargetsConfig,
    val patterns: PatternsConfig,
    val zone5: Zone5Config,
    val sessionSelection: SessionSelectionConfig,
    val explainability: ExplainabilityConfig,
)

data class ReadinessConfig(
    val stateRules: List<ReadinessStateRule>,
)

data class ReadinessStateRule(
    val state: ReadinessState,
    val ifAny: List<ReadinessCondition> = emptyList(),
    val otherwise: Boolean = false,
)

data class ReadinessCondition(
    val field: String,
    val equals: String,
)

data class WeeklyTargetsConfig(
    val byTrainingAge: Map<MicrodoseTrainingAge, BaseTargets>,
    val zone5Defaults: Map<MicrodoseTrainingAge, Int>,
    val zone5MaxPerWeek: Int,
    val rollingWindowDays: Int,
    val minStrengthFloor: Int = 0,
)

data class BaseTargets(
    val strength: Int,
    val zone2: Int,
    val mobility: Int,
)

data class PatternsConfig(
    val zone2DurationRangeMinutes: IntRange,
    val mobilityDurationRangeMinutes: IntRange,
    val zone5: Zone5PatternConfig,
)

data class Zone5PatternConfig(
    val defaultModalityPriority: List<String>,
    val hardIntensityCue: String,
    val restIntensityCue: String,
    val templates: List<Zone5Template>,
)

data class Zone5Template(
    val id: String,
    val trainingAges: Set<MicrodoseTrainingAge>,
    val hardSeconds: Int,
    val easySeconds: Int,
    val reps: Int,
    val totalHardSeconds: Int,
)

data class Zone5Config(
    val enabled: Boolean,
    val eligibility: Zone5Eligibility,
    val caps: Zone5Caps,
    val stackingBlocks: Zone5StackingBlocks,
)

data class Zone5Eligibility(
    val requireReadinessState: ReadinessState,
    val minZone2SessionsCompleted: Int,
    val pauseIfSignificantPain: Boolean,
    val blockedIfPainRegionsAny: Set<PainRegion>,
    val blockedIfRecentSymptomFlagsAny: Set<String>,
)

data class Zone5Caps(
    val maxSessionsPerRolling7d: Int,
    val minHoursBetweenZone5: Int,
)

data class Zone5StackingBlocks(
    val blockIfSameDayHas: Set<String>,
)

data class SessionSelectionConfig(
    val spacingRules: SpacingRules,
)

data class SpacingRules(
    val avoidConsecutiveStrength: Boolean,
    val minHoursBetweenStrength: Int,
)

data class ExplainabilityConfig(
    val reasonTemplates: Map<String, String>,
)
