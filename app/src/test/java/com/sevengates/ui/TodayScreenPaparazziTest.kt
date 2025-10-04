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
                TodayScreen(
                    state = sampleState(),
                    onDailyLogChange = {},
                    onStartSession = {},
                    onScheduleSnack = {},
                )
            }
        }
    }

    @Test
    fun today_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                TodayScreen(
                    state = sampleState(),
                    onDailyLogChange = {},
                    onStartSession = {},
                    onScheduleSnack = {},
                )
            }
        }
    }

    private fun sampleState(): TodayUiState =
        TodayUiState(
            readiness =
                ReadinessSummary(
                    headline = "Ready to train",
                    details = listOf("Protein on track", "Slept 7.5h"),
                ),
            sessionPreview =
                SessionPlanPreview(
                    headline = "Strength — 30 min",
                    bulletPoints =
                        listOf(
                            "Trap-bar deadlift 3×5",
                            "DB split squat 3×8",
                            "Core finisher 2×60s",
                        ),
                ),
            snackDueCount = 1,
            dailyLog = DailyLogEntry(proteinMet = true, creatineTaken = false, sleepHours = 7.5f),
        )
}
