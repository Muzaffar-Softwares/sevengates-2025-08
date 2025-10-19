package com.sevengates.experiments

/**
 * Central registry for feature flags staged during Milestone 15.
 *
 * Flags map to deterministic values so downstream components can gate behaviour without
 * relying on remote config.
 */
object FeatureToggleRegistry {
    private val milestone15Flags: Map<String, String> =
        mapOf(
            "rir_chips" to "staged",
            "coach_toasts" to "staged",
            "gates" to "staged",
            "warmup_engine" to "staged",
        )

    fun stagedFlags(): Map<String, String> = milestone15Flags

    fun stagedToggles(): List<ExperimentToggle> =
        listOf(
            ExperimentToggle(
                id = "bws_milestone15",
                variants =
                    listOf(
                        ExperimentVariant(
                            id = "staged",
                            flags = milestone15Flags,
                        ),
                    ),
            ),
        )
}
