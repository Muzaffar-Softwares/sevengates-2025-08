package com.sevengates.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TendonLogSurfaceTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `pain slider capped at three and surfaces suggestion`() {
        val state =
            TendonLogUiState(
                suggestedExposure = "Ankle Pogos",
                painScore = 1.5f,
                notes = "",
            )
        compose.setContent {
            MaterialTheme {
                tendonLogCard(
                    state = state,
                    onPainChange = {},
                    onNotesChange = {},
                    onSubmit = {},
                )
            }
        }

        compose.onNodeWithTag("TendonLog-PainSlider")
            .assertIsDisplayed()
            .assertRangeInfoEquals(ProgressBarRangeInfo(1.5f, 0f..3f, 0))
        compose.onNodeWithText("Next: Ankle Pogos").assertIsDisplayed()
    }
}
