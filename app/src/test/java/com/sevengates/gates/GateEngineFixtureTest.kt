package com.sevengates.gates

import com.sevengates.fixtures.FixtureLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GateEngineFixtureTest {
    private val loader = FixtureLoader()

    @Test
    fun `vo2 fixture unlocks`() {
        val json = loader.loadText("gates/vo2_unlock.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        assertEquals(true, "VO2" in unlocked)
    }

    @Test
    fun `vo2 fixture blocks`() {
        val json = loader.loadText("gates/vo2_block_shortfall.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        assertEquals(false, "VO2" in unlocked)
    }
}
