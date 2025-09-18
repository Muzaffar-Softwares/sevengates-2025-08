package com.sevengates.ui

import com.sevengates.gates.UserMode
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ModeToggleTest {
    @Test
    fun test_baseModeHidesAthleteOnly() {
        val names = ModeGates.visibleGateNamesFor(UserMode.LONGEVITY_BASE)
        assertFalse(names.contains("Max Speed"))
        assertFalse(names.contains("Speed Endurance"))
        // Sanity: base essentials still present
        assertTrue(names.contains("VO2"))
        assertTrue(names.contains("Zone 2"))
    }

    @Test
    fun test_athleteModeRevealsAthleteOnly() {
        val names = ModeGates.visibleGateNamesFor(UserMode.ATHLETE)
        assertTrue(names.contains("Max Speed"))
        assertTrue(names.contains("Speed Endurance"))
    }
}
