package com.sevengates.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TendonPlanScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `displays weekly exposures readiness and gating chips`() {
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
                            notes = "Stop if pain rises above 3/10.",
                        ),
                        TendonExposureUiModel(
                            dateLabel = "Thu · Jan 9",
                            drillName = "4-2 Split Squat",
                            focus = "Slow eccentric load before returning to plyos.",
                            prescription = "3 x 8 per leg @ 4-2-1 tempo",
                            notes = "Keep torso tall; avoid sharp pain.",
                        ),
                    ),
            )

        compose.setContent {
            MaterialTheme {
                TendonPlanCard(state = state, onLogClick = {})
            }
        }

        compose.onNodeWithText("Jan 6–12").assertIsDisplayed()
        compose.onNodeWithText("Readiness: Green").assertIsDisplayed()
        compose.onNodeWithText("ACWR High").assertIsDisplayed()
        compose.onNodeWithText("Deload").assertIsDisplayed()
        compose.onNodeWithText("Midfoot Isometric Hold").assertIsDisplayed()
        compose.onNodeWithText("3-5 x 45s per leg, 2 min rest").assertIsDisplayed()
    }
}
