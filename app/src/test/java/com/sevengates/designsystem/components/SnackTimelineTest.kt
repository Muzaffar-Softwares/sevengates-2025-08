package com.sevengates.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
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

    private fun createConfig(
        wakeTime: LocalTime = LocalTime.of(7, 0),
        bedTime: LocalTime = LocalTime.of(22, 0),
        currentTime: LocalTime = LocalTime.of(12, 0),
        snacks: List<SnackMarker> = emptyList(),
    ) = SnackTimelineConfig(wakeTime, bedTime, currentTime, snacks)

    // Test for horizontal timeline display from wake time to bedtime (Requirement 5.1)
    @Test
    fun `timeline displays horizontal bar from wake time to bedtime`() {
        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(config = createConfig())
            }
        }

        composeTestRule.onNodeWithTag("snack_timeline_track").assertIsDisplayed()
        composeTestRule.onNodeWithText("7:00 AM").assertIsDisplayed()
        composeTestRule.onNodeWithText("10:00 PM").assertIsDisplayed()
    }

    // Test for filled markers at completed snack timestamps (Requirement 5.2)
    @Test
    fun `completed snacks display filled markers at logged timestamps`() {
        val completedSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(10, 0),
                completedTime = LocalTime.of(10, 15),
                isCompleted = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    config =
                        createConfig(
                            currentTime = LocalTime.of(15, 0),
                            snacks = listOf(completedSnack),
                        ),
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Completed snack at 10:15 AM").assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_filled_0").assertIsDisplayed()
    }

    // Test for unfilled markers at scheduled but incomplete snack timestamps (Requirement 5.3)
    @Test
    fun `scheduled incomplete snacks display unfilled markers at scheduled timestamps`() {
        val scheduledSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(14, 0),
                completedTime = null,
                isCompleted = false,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    config =
                        createConfig(
                            currentTime = LocalTime.of(9, 0),
                            snacks = listOf(scheduledSnack),
                        ),
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Scheduled snack at 2:00 PM").assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_unfilled_0").assertIsDisplayed()
    }

    // Test for current time marker visibility during waking hours (Requirement 5.5)
    @Test
    fun `current time marker is visible when within waking hours`() {
        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(config = createConfig(currentTime = LocalTime.of(14, 30)))
            }
        }

        composeTestRule.onNodeWithTag("current_time_marker").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Current time: 2:30 PM").assertIsDisplayed()
    }

    @Test
    fun `current time marker is not visible when outside waking hours`() {
        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(config = createConfig(currentTime = LocalTime.of(23, 0)))
            }
        }

        composeTestRule.onNodeWithTag("current_time_marker").assertDoesNotExist()
    }

    // Test for marker state transition on snack completion (Requirement 5.4)
    @Test
    fun `incomplete snack shows unfilled marker`() {
        val incompleteSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(10, 0),
                completedTime = null,
                isCompleted = false,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(config = createConfig(snacks = listOf(incompleteSnack)))
            }
        }

        composeTestRule.onNodeWithTag("snack_marker_unfilled_0").assertIsDisplayed()
    }

    @Test
    fun `completed snack shows filled marker`() {
        val completedSnack =
            SnackMarker(
                scheduledTime = LocalTime.of(10, 0),
                completedTime = LocalTime.of(10, 5),
                isCompleted = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(config = createConfig(snacks = listOf(completedSnack)))
            }
        }

        composeTestRule.onNodeWithTag("snack_marker_filled_0").assertIsDisplayed()
    }

    // Test for maintaining numerical display alongside timeline (Requirement 5.6)
    @Test
    fun `numerical summary displays completed count alongside timeline`() {
        val snacks =
            listOf(
                SnackMarker(LocalTime.of(9, 0), LocalTime.of(9, 10), true),
                SnackMarker(LocalTime.of(12, 0), LocalTime.of(12, 5), true),
                SnackMarker(LocalTime.of(15, 0), null, false),
                SnackMarker(LocalTime.of(18, 0), null, false),
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    config =
                        createConfig(
                            currentTime = LocalTime.of(15, 0),
                            snacks = snacks,
                        ),
                )
            }
        }

        composeTestRule.onNodeWithText("2/4 completed").assertIsDisplayed()
    }

    @Test
    fun `multiple snack markers are displayed at correct positions`() {
        val snacks =
            listOf(
                SnackMarker(LocalTime.of(9, 0), LocalTime.of(9, 5), true),
                SnackMarker(LocalTime.of(12, 0), null, false),
                SnackMarker(LocalTime.of(17, 0), null, false),
            )

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    config =
                        createConfig(
                            currentTime = LocalTime.of(14, 0),
                            snacks = snacks,
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag("snack_marker_filled_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_unfilled_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("snack_marker_unfilled_2").assertIsDisplayed()
    }

    @Test
    fun `timeline displays correctly with no snacks`() {
        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(config = createConfig())
            }
        }

        composeTestRule.onNodeWithTag("snack_timeline_track").assertIsDisplayed()
        composeTestRule.onNodeWithText("0/0 completed").assertIsDisplayed()
    }

    @Test
    fun `onSnackTap callback is invoked when snack marker is tapped`() {
        val snack = SnackMarker(LocalTime.of(10, 0), null, false)
        var tappedSnack: SnackMarker? = null

        composeTestRule.setContent {
            SevenTheme {
                SnackTimeline(
                    config = createConfig(snacks = listOf(snack)),
                    onSnackTap = { tappedSnack = it },
                )
            }
        }

        composeTestRule.onNodeWithTag("snack_marker_unfilled_0").performClick()
        assert(tappedSnack == snack) { "onSnackTap callback should be invoked with the tapped snack" }
    }

    @Test
    fun `tap in overlapping marker touch targets can select earlier snack`() {
        val firstSnack = SnackMarker(LocalTime.of(10, 0), null, false)
        val secondSnack = SnackMarker(LocalTime.of(10, 40), null, false)
        var tappedSnack: SnackMarker? = null
        val timelineWidth = 300.dp
        val markerSize = 16.dp
        val minTouchTarget = 48.dp
        val trackWidth = timelineWidth - markerSize
        val wakeMinutes = LocalTime.of(7, 0).toSecondOfDay() / 60
        val totalMinutes = (LocalTime.of(22, 0).toSecondOfDay() / 60) - wakeMinutes
        val firstPosition =
            ((firstSnack.scheduledTime.toSecondOfDay() / 60) - wakeMinutes).toFloat() / totalMinutes
        val secondPosition =
            ((secondSnack.scheduledTime.toSecondOfDay() / 60) - wakeMinutes).toFloat() / totalMinutes
        val firstPlacement =
            calculateMarkerPlacement(
                position = firstPosition,
                trackWidth = trackWidth,
                markerSize = markerSize,
                minTouchTarget = minTouchTarget,
            )
        val secondPlacement =
            calculateMarkerPlacement(
                position = secondPosition,
                trackWidth = trackWidth,
                markerSize = markerSize,
                minTouchTarget = minTouchTarget,
            )
        val firstCenter = firstPlacement.touchTargetOffset + (minTouchTarget / 2)
        val secondCenter = secondPlacement.touchTargetOffset + (minTouchTarget / 2)
        val overlapTapX = (firstCenter + secondCenter) / 2

        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.width(timelineWidth)) {
                    SnackTimeline(
                        config = createConfig(snacks = listOf(firstSnack, secondSnack)),
                        onSnackTap = { tappedSnack = it },
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("snack_timeline_track").performTouchInput {
            click(
                position =
                    Offset(
                        x = with(composeTestRule.density) { overlapTapX.toPx() },
                        y = center.y,
                    ),
            )
        }

        assert(tappedSnack == firstSnack) {
            "Tap in overlap should resolve to the earlier marker instead of being shadowed by the later marker"
        }
    }
}
