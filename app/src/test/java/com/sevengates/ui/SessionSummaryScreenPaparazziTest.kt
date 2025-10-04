package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test

class SessionSummaryScreenPaparazziTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    @Test
    fun sessionSummary_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                SessionSummaryScreen(summary = sampleSummary(), onDone = {})
            }
        }
    }

    @Test
    fun sessionSummary_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                SessionSummaryScreen(summary = sampleSummary(), onDone = {})
            }
        }
    }

    private fun sampleSummary(): SessionSummaryUi =
        SessionSummaryUi(
            sessionId = 42L,
            durationMinutes = 32,
            accomplishments =
                listOf(
                    "Hit target volume",
                    "RPE stayed below 7",
                    "Logged two movement snacks",
                ),
        )
}
