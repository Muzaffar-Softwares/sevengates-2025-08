package com.sevengates.gates

import com.sevengates.fixtures.FixtureLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RestAndPlyoGatesTest {
    private val loader = FixtureLoader()

    @Test
    fun `rest hard is blocked on recent overload`() {
        val json = loader.loadText("gates/rest_hard_block.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        assertEquals(false, "RestHard" in unlocked)
    }

    @Test
    fun `plyo is blocked when recent taper and high chronic`() {
        val json = loader.loadText("gates/plyo_block.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        assertEquals(false, "Plyo" in unlocked)
    }
}
