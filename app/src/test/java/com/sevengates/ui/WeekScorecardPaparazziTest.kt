package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test

class WeekScorecardPaparazziTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    private val sampleStates =
        listOf(
            GateTileState(
                gateName = "VO2",
                status = GateStatus.Unlocked,
                progress = 1f,
                reason = "Gate cleared this week; keep touch-up volume steady.",
                recommendedSession = "Tempo 400s",
                unlockCriteria = "Maintain VO2 focus twice weekly.",
            ),
            GateTileState(
                gateName = "Zone 2",
                status = GateStatus.Suggested,
                progress = 0.45f,
                reason = "Log at least 2 sessions to unlock advanced work.",
                recommendedSession = "45 min aerobic base",
                unlockCriteria = "Accumulate 120 minutes of Z2 running.",
            ),
            GateTileState(
                gateName = "Speed",
                status = GateStatus.Locked,
                progress = 0.2f,
                reason = "Clear strength competency before sprint loading.",
                recommendedSession = "Acceleration drills",
                unlockCriteria = "Complete 3 strength builders and retest.",
            ),
        )

    private val safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED")

    @Test
    fun weekScorecard_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                WeekScorecard(states = sampleStates, safetyFlags = safetyFlags)
            }
        }
    }

    @Test
    fun weekScorecard_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                WeekScorecard(states = sampleStates, safetyFlags = safetyFlags)
            }
        }
    }
}
