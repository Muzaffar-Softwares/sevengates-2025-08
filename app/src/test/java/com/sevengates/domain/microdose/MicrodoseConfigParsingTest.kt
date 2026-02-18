package com.sevengates.domain.microdose

import com.sevengates.data.microdose.MicrodoseRulesLoader
import com.sevengates.fixtures.FixtureLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MicrodoseConfigParsingTest {
    private val fixtures = FixtureLoader()
    private val loader = MicrodoseRulesLoader()

    @Test
    fun `parses app version and zone5 templates`() {
        val json = fixtures.loadText("microdose/mvp_rules_v2.json")
        val config = loader.parse(json)

        assertEquals("mvp_rules_v2", config.appVersion)
        assertEquals(ReadinessState.GREEN, config.zone5.eligibility.requireReadinessState)
        assertEquals(2, config.zone5.caps.maxSessionsPerRolling7d)
        assertTrue(config.explainability.reasonTemplates.containsKey("green_zone5_needed"))
        assertTrue(config.patterns.zone5.templates.any { it.id == "z5_intermediate_60_120" })
    }
}
