package com.sevengates.ui

import androidx.compose.material3.MaterialTheme
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

class TendonPlanPaparazziTest {
    @get:Rule val paparazzi = Paparazzi()

    @Test
    fun snapshotPlanCard() {
        val state =
            TendonPlanUiState(
                weekLabel = "Jan 6–12",
                readinessLabel = "Readiness: Green",
                gatingChips = listOf("ACWR High", "Deload"),
                exposures =
                    listOf(
                        TendonExposureUiModel(
                            dateLabel = "Mon · Jan 6",
                            drillName = "Midfoot Isometric Hold",
                            focus = "Long-lever holds to prime patellar and Achilles.",
                            prescription = "3-5 x 45s per leg, 2 min rest",
                            notes = "Mild discomfort OK, sharp pain no.",
                        ),
                        TendonExposureUiModel(
                            dateLabel = "Thu · Jan 9",
                            drillName = "4-2 Split Squat",
                            focus = "Controlled eccentric tempo before plyos.",
                            prescription = "3 x 8 per leg @ 4-2-1 tempo",
                            notes = "Keep torso tall; stop at 3/10 pain.",
                        ),
                        TendonExposureUiModel(
                            dateLabel = "Sat · Jan 11",
                            drillName = "Ankle Pogos",
                            focus = "Elastic pogo jumps staying under 40 contacts.",
                            prescription = "3 x 12 contacts per leg, rest 2 min",
                            notes = "Avoid pairing with L4–L5 plyos.",
                        ),
                    ),
            )
        paparazzi.snapshot {
            MaterialTheme {
                tendonPlanCard(state = state, onLogClick = {})
            }
        }
    }
}
