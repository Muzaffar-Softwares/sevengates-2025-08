package com.sevengates.recommendation

/**
 * Provides warm-up and cool-down defaults for all session kinds.
 * Pure Kotlin and deterministic.
 */
class WarmupCooldownLibrary {
    fun attachDefaults(
        kind: RecSessionKind,
        mainBlocks: List<String>,
    ): List<String> {
        val warmup =
            when (kind) {
                RecSessionKind.VO2 -> "10' Z2 warm-up"
                RecSessionKind.HYPERTROPHY -> "5' global warm-up"
                RecSessionKind.STRENGTH -> "5' global warm-up"
            }
        val cooldown =
            when (kind) {
                RecSessionKind.VO2 -> "10' Z2 cool-down"
                RecSessionKind.HYPERTROPHY -> "5' easy cool-down"
                RecSessionKind.STRENGTH -> "5' easy cool-down"
            }
        return listOf(warmup) + mainBlocks + listOf(cooldown)
    }
}
