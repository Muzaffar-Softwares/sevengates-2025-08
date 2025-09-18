package com.sevengates.ui

import com.sevengates.gates.UserMode

/**
 * Centralizes which gate names are visible for a given UserMode.
 */
object ModeGates {
    private val baseGates = listOf("Strength", "Hypertrophy", "Power", "Zone 2", "VO2")
    private val athleteOnly = listOf("Max Speed", "Speed Endurance")

    fun visibleGateNamesFor(mode: UserMode): List<String> =
        when (mode) {
            UserMode.LONGEVITY_BASE -> baseGates
            UserMode.ATHLETE -> baseGates + athleteOnly
        }
}
