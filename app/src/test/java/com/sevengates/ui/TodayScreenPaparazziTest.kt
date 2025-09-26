package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test

class TodayScreenPaparazziTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    @Test
    fun today_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                TodayScreen(onStartSession = {})
            }
        }
    }

    @Test
    fun today_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                TodayScreen(onStartSession = {})
            }
        }
    }
}
