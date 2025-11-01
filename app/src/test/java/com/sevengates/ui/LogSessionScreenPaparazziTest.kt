package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.UnilateralSide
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
                    onWeightDelta = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onRpeChange = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = {},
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
                    onWeightDelta = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onRpeChange = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = {},
                )
            }
        }
    }

    private fun sampleDraft(): SessionLogDraft =
        SessionLogDraft(
            draftId = "strength-demo",
            sets =
                listOf(
                    SetLogDraft(
                        exercise = "Trap-bar Deadlift",
                        setNumber = 1,
                        targetRepsLow = 5,
                        targetRepsHigh = 8,
                        targetWeightKg = 40f,
                        completedReps = 5,
                        weightKg = 40f,
                        rir = 2,
                    ),
                    SetLogDraft(
                        exercise = "DB Split Squat",
                        setNumber = 2,
                        targetRepsLow = 8,
                        targetRepsHigh = 12,
                        targetWeightKg = 22.5f,
                        completedReps = 8,
                        weightKg = 22.5f,
                        unilateralSide = UnilateralSide.Left,
                    ),
                ),
            durationMinutes = 30,
            perceivedExertion = 6,
            activeToast =
                CoachToastUi(
                    setId = "set-1",
                    advice = SetAdvice.AddWeightNow,
                    headline = "Add weight now",
                    detail = "Trap-bar Deadlift ready for +2.5%",
                ),
            missingRirSetIds = emptySet(),
        )
}
