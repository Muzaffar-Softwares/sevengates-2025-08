package com.sevengates.ui.components

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test

class SessionCardPaparazziTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    @Test
    fun sessionCard_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                SessionCard(
                    title = "Acceleration Primer",
                    subtitle = "Warm-up + Plyometrics",
                    durationMinutes = 45,
                    onClick = {},
                )
            }
        }
    }

    @Test
    fun sessionCard_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                SessionCard(
                    title = "Acceleration Primer",
                    subtitle = "Warm-up + Plyometrics",
                    durationMinutes = 45,
                    onClick = {},
                )
            }
        }
    }
}
