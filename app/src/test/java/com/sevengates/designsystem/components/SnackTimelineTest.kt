package com.sevengates.designsystem.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalTime

@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class SnackTimelineTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // Test for horizontal timeline display from wake time to bedtime (Requirement 5.1)
    @Test
    fun `timeline displays horizontal bar from wake time to bedtime`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(12, 0)

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = emptyList(),
                )
            }
        }

        // Verify timeline track is displayed
        composeTestRule.onNodeWithTag("snack_timeline_track").assertIsDisplayed()
        // Verify wake time label is displayed
        composeTestRule.onNodeWithText("7:00 AM").assertIsDisplayed()
        // Verify bedtime label is displayed
        composeTestRule.onNodeWithText("10:00 PM").assertIsDisplayed()
    }

    // Test for filled markers at completed snack timestamps (Requirement 5.2)
    @Test
    fun `completed snacks display filled markers at logged timestamps`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(15, 0)
        val completedSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(10, 0),
                completedTime = LocalTime.of(10, 15),
                isCompleted = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = listOf(completedSnack),
                )
            }
        }

        // Verify filled marker is displayed for completed snack
        composeTestRule.onNodeWithContentDescription("Completed snack at 10:15 AM")
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_filled_0").assertIsDisplayed()
    }

    // Test for unfilled markers at scheduled but incomplete snack timestamps (Requirement 5.3)
    @Test
    fun `scheduled incomplete snacks display unfilled markers at scheduled timestamps`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(9, 0)
        val scheduledSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(14, 0),
                completedTime = null,
                isCompleted = false,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = listOf(scheduledSnack),
                )
            }
        }

        // Verify unfilled marker is displayed for scheduled incomplete snack
        composeTestRule.onNodeWithContentDescription("Scheduled snack at 2:00 PM")
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_unfilled_0").assertIsDisplayed()
    }

    // Test for current time marker visibility during waking hours (Requirement 5.5)
    @Test
    fun `current time marker is visible when within waking hours`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(14, 30) // Within waking hours

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = emptyList(),
                )
            }
        }

        // Verify current time marker is displayed
        composeTestRule.onNodeWithTag("current_time_marker").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Current time: 2:30 PM").assertIsDisplayed()
    }

    @Test
    fun `current time marker is not visible when outside waking hours`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(23, 0) // Outside waking hours

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = emptyList(),
                )
            }
        }

        // Verify current time marker is not displayed
        composeTestRule.onNodeWithTag("current_time_marker").assertDoesNotExist()
    }

    // Test for marker state transition on snack completion (Requirement 5.4)
    // This test verifies that incomplete snacks show unfilled markers
    @Test
    fun `incomplete snack shows unfilled marker`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(12, 0)

        val incompleteSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(10, 0),
                completedTime = null,
                isCompleted = false,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = listOf(incompleteSnack),
                )
            }
        }

        // Verify unfilled marker is displayed for incomplete snack
        composeTestRule.onNodeWithTag("snack_marker_unfilled_0").assertIsDisplayed()
    }

    // Test for marker state transition on snack completion (Requirement 5.4)
    // This test verifies that completed snacks show filled markers
    @Test
    fun `completed snack shows filled marker`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(12, 0)

        val completedSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(10, 0),
                completedTime = LocalTime.of(10, 5),
                isCompleted = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = listOf(completedSnack),
                )
            }
        }

        // Verify filled marker is displayed for completed snack
        composeTestRule.onNodeWithTag("snack_marker_filled_0").assertIsDisplayed()
    }

    // Test for maintaining numerical display alongside timeline (Requirement 5.6)
    @Test
    fun `numerical summary displays completed count alongside timeline`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(15, 0)
        val snacks =
            listOf(
                SnackMarker(
                    scheduledTime = LocalTime.of(9, 0),
                    completedTime = LocalTime.of(9, 10),
                    isCompleted = true,
                ),
                SnackMarker(
                    scheduledTime = LocalTime.of(12, 0),
                    completedTime = LocalTime.of(12, 5),
                    isCompleted = true,
                ),
                SnackMarker(
                    scheduledTime = LocalTime.of(15, 0),
                    completedTime = null,
                    isCompleted = false,
                ),
                SnackMarker(
                    scheduledTime = LocalTime.of(18, 0),
                    completedTime = null,
                    isCompleted = false,
                ),
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = snacks,
                )
            }
        }

        // Verify numerical summary is displayed (2 completed out of 4 total)
        composeTestRule.onNodeWithText("2/4 completed").assertIsDisplayed()
    }

    // Test for multiple markers at different positions
    @Test
    fun `multiple snack markers are displayed at correct positions`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(14, 0)
        val snacks =
            listOf(
                SnackMarker(
                    scheduledTime = LocalTime.of(9, 0),
                    completedTime = LocalTime.of(9, 5),
                    isCompleted = true,
                ),
                SnackMarker(
                    scheduledTime = LocalTime.of(12, 0),
                    completedTime = null,
                    isCompleted = false,
                ),
                SnackMarker(
                    scheduledTime = LocalTime.of(17, 0),
                    completedTime = null,
                    isCompleted = false,
                ),
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = snacks,
                )
            }
        }

        // Verify all markers are displayed
        composeTestRule.onNodeWithTag("snack_marker_filled_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_unfilled_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_unfilled_2").assertIsDisplayed()
    }

    // Test for empty snacks list
    @Test
    fun `timeline displays correctly with no snacks`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(12, 0)

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = emptyList(),
                )
            }
        }

        // Verify timeline track is still displayed
        composeTestRule.onNodeWithTag("snack_timeline_track").assertIsDisplayed()
        // Verify numerical summary shows 0/0
        composeTestRule.onNodeWithText("0/0 completed").assertIsDisplayed()
    }

    // Test for snack tap callback
    @Test
    fun `onSnackTap callback is invoked when snack marker is tapped`() {
        val wakeTime = LocalTime.of(7, 0)
        val bedTime = LocalTime.of(22, 0)
        val currentTime = LocalTime.of(12, 0)
        val snack =
            SnackMarker(
                scheduledTime = LocalTime.of(10, 0),
                completedTime = null,
                isCompleted = false,
            )
        var tappedSnack: SnackMarker? = null

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    wakeTime = wakeTime,
                    bedTime = bedTime,
                    currentTime = currentTime,
                    snacks = listOf(snack),
                    onSnackTap = { tappedSnack = it },
                )
            }
        }

        // Tap on the snack marker
        composeTestRule.onNodeWithTag("snack_marker_unfilled_0").performClick()

        // Verify callback was invoked with correct snack
        assert(tappedSnack == snack) { "onSnackTap callback should be invoked with the tapped snack" }
    }
}
