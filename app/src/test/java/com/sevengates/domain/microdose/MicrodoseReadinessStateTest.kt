package com.sevengates.domain.microdose

import com.sevengates.data.microdose.MicrodoseRulesLoader
import com.sevengates.fixtures.FixtureLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MicrodoseReadinessStateTest {
    private val fixtures = FixtureLoader()
    private val loader = MicrodoseRulesLoader()

    private fun engine(): MicrodoseEngine {
        val json = fixtures.loadText("microdose/mvp_rules_v2.json")
        return MicrodoseEngine(loader.parse(json))
    }

    @Test
    fun `significant pain is RED`() {
        val engine = engine()
        val state =
            engine.readinessStateFor(
                MicrodoseReadinessCheck(
                    painLevel = PainLevel.SIGNIFICANT,
                    painRegion = PainRegion.KNEE,
                    energy = EnergyLevel.OK,
                ),
            )
        assertEquals(ReadinessState.RED, state)
    }

    @Test
    fun `mild pain is YELLOW`() {
        val engine = engine()
        val state =
            engine.readinessStateFor(
                MicrodoseReadinessCheck(
                    painLevel = PainLevel.MILD,
                    painRegion = PainRegion.SHOULDER,
                    energy = EnergyLevel.OK,
                ),
            )
        assertEquals(ReadinessState.YELLOW, state)
    }

    @Test
    fun `low energy is YELLOW`() {
        val engine = engine()
        val state =
            engine.readinessStateFor(
                MicrodoseReadinessCheck(
                    painLevel = PainLevel.NONE,
                    painRegion = PainRegion.NONE,
                    energy = EnergyLevel.LOW,
                ),
            )
        assertEquals(ReadinessState.YELLOW, state)
    }

    @Test
    fun `none and ok is GREEN`() {
        val engine = engine()
        val state =
            engine.readinessStateFor(
                MicrodoseReadinessCheck(
                    painLevel = PainLevel.NONE,
                    painRegion = PainRegion.NONE,
                    energy = EnergyLevel.OK,
                ),
            )
        assertEquals(ReadinessState.GREEN, state)
    }
}
