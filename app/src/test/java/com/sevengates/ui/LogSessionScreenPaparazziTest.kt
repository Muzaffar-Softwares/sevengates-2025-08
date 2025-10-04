package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test

class LogSessionScreenPaparazziTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    @Test
    fun logSession_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                LogSessionScreen(
                    draft = sampleDraft(),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRpeChange = {},
                    onSave = {},
                    onScheduleSnack = {},
                )
            }
        }
    }

    @Test
    fun logSession_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                LogSessionScreen(
                    draft = sampleDraft(),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRpeChange = {},
                    onSave = {},
                    onScheduleSnack = {},
                )
            }
        }
    }

    private fun sampleDraft(): SessionLogDraft =
        SessionLogDraft(
            sets =
                listOf(
                    SetLogDraft(
                        exercise = "Trap-bar Deadlift",
                        setNumber = 1,
                        targetReps = 5,
                        targetWeightKg = 40f,
                        completedReps = 5,
                        weightKg = 40f,
                    ),
                    SetLogDraft(
                        exercise = "DB Split Squat",
                        setNumber = 2,
                        targetReps = 8,
                        targetWeightKg = 22.5f,
                        completedReps = 8,
                        weightKg = 22.5f,
                    ),
                ),
            durationMinutes = 30,
            perceivedExertion = 6,
        )
}
