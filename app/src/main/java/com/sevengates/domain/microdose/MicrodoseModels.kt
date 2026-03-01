package com.sevengates.domain.microdose

enum class PainLevel {
    NONE,
    MILD,
    SIGNIFICANT,
}

enum class PainRegion {
    NONE,
    KNEE,
    ANKLE_FOOT,
    ACHILLES,
    HIP,
    LOW_BACK,
    SHOULDER,
    WRIST_ELBOW,
    OTHER,
}

enum class EnergyLevel {
    LOW,
    OK,
    HIGH,
}

enum class ReadinessState {
    GREEN,
    YELLOW,
    RED,
}

enum class MicrodoseTrainingAge {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
}

enum class MicrodoseSessionType {
    STRENGTH_PLANNED,
    STRENGTH_MODIFIED,
    ZONE2,
    ZONE2_OR_MOBILITY,
    MOBILITY_RECOVERY,
    REST,
    ZONE5,
}

enum class EffortBucket {
    EASY,
    HARD,
    GRIND,
}

data class MicrodoseReadinessCheck(
    val painLevel: PainLevel,
    val painRegion: PainRegion,
    val energy: EnergyLevel,
)

data class RollingDoneCounts(
    val strengthDone: Int,
    val zone2Done: Int,
    val mobilityDone: Int,
    val zone5Done: Int,
)

data class RollingTargetCounts(
    val strengthTarget: Int,
    val zone2Target: Int,
    val mobilityTarget: Int,
    val zone5Target: Int,
)

data class MicrodoseDecisionInput(
    val dateEpochDay: Long,
    val readinessCheck: MicrodoseReadinessCheck,
    val rollingDone: RollingDoneCounts,
    val zone5DoneRolling7d: Int = rollingDone.zone5Done,
    val targets: RollingTargetCounts,
    val lastStrengthEpochDay: Long?,
    val lastZone5EpochDay: Long?,
    val zone2SessionsCompletedTotal: Int,
    val symptomFlagsAny: Boolean,
    val zone5PausedUntilEpochDay: Long?,
    val sameDayHasStrengthLogged: Boolean,
    val sameDayHasPlyometricsPrimerLogged: Boolean,
)

data class MicrodoseDecision(
    val sessionType: MicrodoseSessionType,
    val readinessState: ReadinessState,
    val reasonKey: String,
    val reasonText: String,
    val configVersion: String,
)
