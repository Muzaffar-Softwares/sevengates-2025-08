package com.sevengates.gates

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GateTestTrackerTest {
    private val tracker = GateTestTracker()

    @Test
    fun `two consecutive passes unlock next gate`() {
        val history =
            listOf(
                GateTestEvent(gateId = "G1", passed = true),
                GateTestEvent(gateId = "G1", passed = true),
            )

        val states = tracker.compute(history)

        val gate = states.getValue("G1")
        assertTrue(gate.unlocked)
        assertEquals(2, gate.consecutivePasses)
    }

    @Test
    fun `failure resets streak before requiring two passes again`() {
        val history =
            listOf(
                GateTestEvent(gateId = "G2", passed = true),
                GateTestEvent(gateId = "G2", passed = false),
                GateTestEvent(gateId = "G2", passed = true),
                GateTestEvent(gateId = "G2", passed = true),
            )

        val states = tracker.compute(history)

        val gate = states.getValue("G2")
        assertTrue(gate.unlocked)
        assertEquals(2, gate.consecutivePasses)
        assertFalse(gate.lockedMessage.isNullOrBlank())
    }

    @Test
    fun `separate gates maintain independent streaks`() {
        val history =
            listOf(
                GateTestEvent(gateId = "G1", passed = true),
                GateTestEvent(gateId = "G1", passed = true),
                GateTestEvent(gateId = "G2", passed = true),
                GateTestEvent(gateId = "G2", passed = false),
            )

        val states = tracker.compute(history)

        val gate1 = states.getValue("G1")
        val gate2 = states.getValue("G2")

        assertTrue(gate1.unlocked)
        assertFalse(gate2.unlocked)
        assertEquals(0, gate2.consecutivePasses)
    }
}
