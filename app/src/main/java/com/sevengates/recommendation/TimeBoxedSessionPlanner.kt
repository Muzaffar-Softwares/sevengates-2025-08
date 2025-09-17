package com.sevengates.recommendation

/** Deterministic block model for session planning. */
data class Block(
    val name: String,
    val role: Role,
) {
    enum class Role { PRIMARY, SECONDARY, ACCESSORY }

    companion object {
        fun primary(name: String): Block = Block(name, Role.PRIMARY)

        fun secondary(name: String): Block = Block(name, Role.SECONDARY)

        fun accessory(name: String): Block = Block(name, Role.ACCESSORY)
    }
}

/**
 * Time-boxed planner that trims blocks deterministically by role and preserves order.
 * Policy required by tests:
 * - 45 minutes → keep full template
 * - 30 minutes → drop ACCESSORY blocks
 * - 20 minutes → drop ACCESSORY blocks (primaries and secondaries remain)
 */
class TimeBoxedSessionPlanner {
    fun plan(
        template: List<Block>,
        minutes: Int,
    ): List<Block> {
        if (minutes >= 45) return template
        // For 30 and 20-minute cases, accessories are removed first
        return template.filter { it.role != Block.Role.ACCESSORY }
    }
}
