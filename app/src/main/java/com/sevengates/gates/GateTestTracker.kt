package com.sevengates.gates

data class GateTestEvent(
    val gateId: String,
    val passed: Boolean,
)

data class GateTestState(
    val gateId: String,
    val consecutivePasses: Int,
    val unlocked: Boolean,
    val lockedMessage: String,
)

class GateTestTracker(
    private val passesRequired: Int = 2,
) {
    fun compute(history: List<GateTestEvent>): Map<String, GateTestState> {
        if (history.isEmpty()) return emptyMap()

        val states = mutableMapOf<String, GateTestState>()
        history.forEach { event ->
            val previous = states[event.gateId]
            val priorPasses = previous?.consecutivePasses ?: 0
            val wasUnlocked = previous?.unlocked ?: false

            val newPasses =
                if (!event.passed) {
                    0
                } else if (wasUnlocked) {
                    passesRequired
                } else {
                    priorPasses + 1
                }
            val nowUnlocked = wasUnlocked || (event.passed && newPasses >= passesRequired)
            val effectivePasses =
                when {
                    !event.passed -> 0
                    nowUnlocked -> passesRequired
                    else -> newPasses
                }

            states[event.gateId] =
                GateTestState(
                    gateId = event.gateId,
                    consecutivePasses = effectivePasses,
                    unlocked = nowUnlocked,
                    lockedMessage = defaultLockedMessage(event.gateId),
                )
        }
        return states
    }

    private fun defaultLockedMessage(gateId: String): String = "Pass $gateId twice to unlock next templates."
}
