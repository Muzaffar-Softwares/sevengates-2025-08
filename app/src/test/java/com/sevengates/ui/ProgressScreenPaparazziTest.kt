package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test

class ProgressScreenPaparazziTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    @Test
    fun progress_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                ProgressScreen(state = sampleState())
            }
        }
    }

    @Test
    fun progress_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                ProgressScreen(state = sampleState())
            }
        }
    }

    private fun sampleState(): ProgressUiState =
        ProgressUiState(
            workouts = ProgressMetricUi(label = "Workouts/week", value = "3.1", targetLabel = ">= 3", onTrack = true),
            totalSets = ProgressMetricUi(label = "Sets/week", value = "19", targetLabel = "18-30", onTrack = true),
            meanRir = ProgressMetricUi(label = "Mean RIR", value = "1.6", targetLabel = "1-2", onTrack = true),
            rirBuckets =
                listOf(
                    RirBucketUi(label = "0", count = 5),
                    RirBucketUi(label = "1", count = 20),
                    RirBucketUi(label = "2", count = 30),
                    RirBucketUi(label = "3+", count = 10),
                ),
            oneRmEstimates =
                listOf(
                    OneRmEstimateUi(exercise = "Trap-bar Deadlift", estimateLabel = "142 kg"),
                    OneRmEstimateUi(exercise = "Split Squat", estimateLabel = "32 kg"),
                ),
        )
}
