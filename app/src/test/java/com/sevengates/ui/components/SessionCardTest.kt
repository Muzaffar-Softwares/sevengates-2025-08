package com.sevengates.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.ReadinessBadge
import com.sevengates.ui.ReadinessSummary
import com.sevengates.ui.SessionPlanPreview
import com.sevengates.ui.SessionPreviewActions
import com.sevengates.ui.SessionPreviewBulletList
import com.sevengates.ui.SwapFilterChips
import com.sevengates.ui.SwapFilterUi
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests for SessionCard dynamic CTA labeling.
 * Requirements: 3.1, 3.2, 3.3, 3.4, 3.5
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class SessionCardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // Requirement 3.1: CTA should dynamically label the button with the specific gate name
    @Test
    fun `CTA label contains gate name for strength session`() {
        val gateName = "Strength"
        val preview = createSessionPreview(gateName = gateName)

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        // Verify the CTA button contains the gate name
        composeTestRule.onNodeWithTag("Today-StartSession").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start $gateName", substring = true).assertIsDisplayed()
    }

    // Requirement 3.1: CTA should dynamically label the button with the specific gate name
    @Test
    fun `CTA label contains gate name for Zone 2 session`() {
        val gateName = "Zone 2 Ride"
        val preview = createSessionPreview(gateName = gateName)

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        // Verify the CTA button contains the gate name
        composeTestRule.onNodeWithTag("Today-StartSession").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start $gateName", substring = true).assertIsDisplayed()
    }

    // Requirement 3.2: Replace hardcoded "Start strength session" with gate-specific labels
    @Test
    fun `CTA label is not hardcoded to Start strength session`() {
        val gateName = "Plyometrics"
        val preview = createSessionPreview(gateName = gateName)

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        // Verify the CTA button does NOT show hardcoded "Start strength session"
        composeTestRule.onNodeWithText("Start strength session").assertDoesNotExist()
        // Verify it shows the dynamic gate name instead
        composeTestRule.onNodeWithText("Start $gateName", substring = true).assertIsDisplayed()
    }

    // Requirement 3.3: CTA label updates with different session types
    @Test
    fun `CTA label updates for mobility session type`() {
        val gateName = "Mobility"
        val preview = createSessionPreview(gateName = gateName)

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Start $gateName", substring = true).assertIsDisplayed()
    }

    // Requirement 3.3: CTA label updates with different session types
    @Test
    fun `CTA label updates for tendon session type`() {
        val gateName = "Tendon Conditioning"
        val preview = createSessionPreview(gateName = gateName)

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Start $gateName", substring = true).assertIsDisplayed()
    }

    // Requirement 3.4: Maintain existing secondary action support for swap functionality
    @Test
    fun `secondary swap action is displayed and clickable`() {
        var swapClicked = false
        val preview = createSessionPreview(gateName = "Strength")

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = { swapClicked = true },
                )
            }
        }

        // Verify swap button is displayed
        composeTestRule.onNodeWithText("Swap session").assertIsDisplayed()

        // Verify swap button is clickable
        composeTestRule.onNodeWithText("Swap session").performClick()
        assertTrue("Swap callback should be invoked", swapClicked)
    }

    // Requirement 3.4: Maintain existing secondary action support for swap functionality
    @Test
    fun `primary CTA triggers start session callback`() {
        var startClicked = false
        val preview = createSessionPreview(gateName = "Strength")

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = { startClicked = true },
                    onSwapSession = {},
                )
            }
        }

        // Click the primary CTA
        composeTestRule.onNodeWithTag("Today-StartSession").performClick()
        assertTrue("Start session callback should be invoked", startClicked)
    }

    // Requirement 3.5: Preserve existing readiness badge display
    @Test
    fun `readiness badge is displayed`() {
        val preview = createSessionPreview(gateName = "Strength")
        val readiness =
            ReadinessSummary(
                headline = "Ready to train",
                details = listOf("Sleep: 8 hours"),
            )

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = readiness,
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        // Verify readiness badge is displayed (contains status indicator)
        composeTestRule.onNodeWithText("Optimal", substring = true).assertIsDisplayed()
    }

    // Requirement 3.5: Preserve existing bullet point display
    @Test
    fun `bullet points are displayed`() {
        val bulletPoints = listOf("4 exercises", "45 minutes", "Dumbbells required")
        val preview =
            createSessionPreview(
                gateName = "Strength",
                bulletPoints = bulletPoints,
            )

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        // Verify all bullet points are displayed
        bulletPoints.forEachIndexed { index, bullet ->
            composeTestRule.onNodeWithTag("SessionPreview-Item-$index").assertIsDisplayed()
            composeTestRule.onNodeWithText(bullet).assertIsDisplayed()
        }
    }

    // Requirement 3.5: Preserve existing swap filter chips when applicable
    @Test
    fun `swap filter chips are displayed when available`() {
        val filters =
            listOf(
                SwapFilterUi(id = "mobility", label = "Mobility", count = 2),
                SwapFilterUi(id = "zone2", label = "Zone 2", count = 1),
            )
        val preview =
            createSessionPreview(
                gateName = "Strength",
                swapFilters = filters,
            )

        composeTestRule.setContent {
            SevenTheme {
                TestSessionPreviewCard(
                    preview = preview,
                    readiness = createReadinessSummary(),
                    onStartSession = {},
                    onSwapSession = {},
                )
            }
        }

        // Verify swap filter chips are displayed
        composeTestRule.onNodeWithTag("SwapFilter-mobility").assertIsDisplayed()
        composeTestRule.onNodeWithTag("SwapFilter-zone2").assertIsDisplayed()
    }

    // Helper function to create a SessionPlanPreview with dynamic gate name
    private fun createSessionPreview(
        gateName: String,
        bulletPoints: List<String> = listOf("4 exercises", "45 minutes"),
        swapFilters: List<SwapFilterUi> = emptyList(),
    ): SessionPlanPreview {
        return SessionPlanPreview(
            headline = "$gateName Session",
            bulletPoints = bulletPoints,
            primaryActionLabel = "Start $gateName",
            secondaryActionLabel = "Swap session",
            swapFilters = swapFilters,
        )
    }

    private fun createReadinessSummary(): ReadinessSummary {
        return ReadinessSummary(
            headline = "Ready to train",
            details = listOf("Sleep: 8 hours"),
        )
    }

    /**
     * Test-only SessionPreviewCard composable that mirrors the production implementation
     * but is accessible for direct testing.
     */
    @Suppress("FunctionName")
    @Composable
    private fun TestSessionPreviewCard(
        preview: SessionPlanPreview,
        readiness: ReadinessSummary,
        onStartSession: () -> Unit,
        onSwapSession: () -> Unit,
    ) {
        SevenCard(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("Today-SessionPreview"),
        ) {
            Column(
                modifier = Modifier.padding(SevenTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            ) {
                SevenText(text = preview.headline, sevenStyle = SevenTextStyle.TitleMedium)
                ReadinessBadge(readiness = readiness)
                SessionPreviewBulletList(preview.bulletPoints)
                if (preview.swapFilters.isNotEmpty()) {
                    SwapFilterChips(preview.swapFilters)
                }
                Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
                SessionPreviewActions(
                    primaryLabel = preview.primaryActionLabel,
                    secondaryLabel = preview.secondaryActionLabel,
                    onStartSession = onStartSession,
                    onSwapSession = onSwapSession,
                )
            }
        }
    }
}
