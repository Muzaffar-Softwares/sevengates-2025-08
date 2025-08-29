package com.sevengates.gates

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GateEngineTest {
    @Test
    fun `acwr in moderate range unlocks VO2`() {
        val daily = List(21) { 100.0 } + List(7) { 120.0 } // ACWR ~ 1.066
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        assertEquals(true, "VO2" in unlocked)
    }

    @Test
    fun `low acwr suggests Hypertrophy`() {
        val daily = List(28) { 50.0 } // ACWR 1.0, but also include alternative
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        assertEquals(true, "Hypertrophy" in unlocked)
    }
}
