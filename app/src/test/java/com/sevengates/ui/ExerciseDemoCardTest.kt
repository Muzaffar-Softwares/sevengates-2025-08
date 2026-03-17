package com.sevengates.ui

import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import com.sevengates.data.ExerciseDemoAsset
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExerciseDemoCardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `renders video state when a video asset path is present`() {
        composeTestRule.setContent {
            SevenTheme {
                ExerciseDemoCard(
                    demo =
                        ExerciseDemoAsset(
                            key = "hiphinge_l1",
                            title = "Step-Down",
                            videoAssetPath = "exercise_demos/foundation/hiphinge_l1.mp4",
                            whatToNotice = "Control the descent through the stance leg.",
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag("ExerciseDemoCard-hiphinge_l1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ExerciseDemoCard-hiphinge_l1-video").assertIsDisplayed()
        composeTestRule.onNodeWithText("Control the descent through the stance leg.").assertIsDisplayed()
    }

    @Test
    fun `non-looping videos stay paused while keeping replay controls`() {
        var hostView: View? = null

        composeTestRule.setContent {
            hostView = LocalView.current.rootView
            SevenTheme {
                ExerciseDemoCard(
                    demo =
                        ExerciseDemoAsset(
                            key = "hiphinge_l1",
                            title = "Step-Down",
                            videoAssetPath = "exercise_demos/foundation/hiphinge_l1.mp4",
                            whatToNotice = "Control the descent through the stance leg.",
                            loopByDefault = false,
                        ),
                )
            }
        }

        composeTestRule.waitForIdle()

        val playerView = requireNotNull(hostView).findDescendant(PlayerView::class.java)
        assertNotNull(playerView)
        assertEquals(Player.REPEAT_MODE_OFF, playerView?.player?.repeatMode)
        assertTrue(playerView?.player?.playWhenReady == false)
        assertTrue(playerView?.useController == true)
    }

    @Test
    fun `video controls update when loop mode changes`() {
        var hostView: View? = null
        var demo by
            mutableStateOf(
                ExerciseDemoAsset(
                    key = "hiphinge_l1",
                    title = "Step-Down",
                    videoAssetPath = "exercise_demos/foundation/hiphinge_l1.mp4",
                    whatToNotice = "Control the descent through the stance leg.",
                    loopByDefault = true,
                ),
            )

        composeTestRule.setContent {
            hostView = LocalView.current.rootView
            SevenTheme {
                ExerciseDemoCard(demo = demo)
            }
        }

        composeTestRule.waitForIdle()

        val playerView = requireNotNull(hostView).findDescendant(PlayerView::class.java)
        assertNotNull(playerView)
        assertTrue(playerView?.useController == false)

        composeTestRule.runOnIdle {
            demo = demo.copy(loopByDefault = false)
        }

        composeTestRule.waitForIdle()

        assertEquals(Player.REPEAT_MODE_OFF, playerView?.player?.repeatMode)
        assertTrue(playerView?.player?.playWhenReady == false)
        assertTrue(playerView?.useController == true)
    }

    @Test
    fun `renders poster state when only a poster asset path is present`() {
        composeTestRule.setContent {
            SevenTheme {
                ExerciseDemoCard(
                    demo =
                        ExerciseDemoAsset(
                            key = "balance_l1",
                            title = "Single-Leg Stance",
                            posterAssetPath = "exercise_demos/foundation/balance_l1.png",
                            whatToNotice = "Stand tall and stay quiet through the foot.",
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag("ExerciseDemoCard-balance_l1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ExerciseDemoCard-balance_l1-poster").assertIsDisplayed()
    }

    @Test
    fun `renders placeholder state when no media paths are available`() {
        composeTestRule.setContent {
            SevenTheme {
                ExerciseDemoCard(
                    demo =
                        ExerciseDemoAsset(
                            key = "bench-press",
                            title = "Bench Press",
                            whatToNotice = "Keep shoulders packed and wrists stacked.",
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag("ExerciseDemoCard-bench-press").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ExerciseDemoCard-bench-press-placeholder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Keep shoulders packed and wrists stacked.").assertIsDisplayed()
    }

    private fun <T : View> View.findDescendant(viewClass: Class<T>): T? =
        when {
            viewClass.isInstance(this) -> viewClass.cast(this)
            this !is ViewGroup -> null
            else ->
                (0 until childCount)
                    .asSequence()
                    .mapNotNull { index -> getChildAt(index).findDescendant(viewClass) }
                    .firstOrNull()
        }
}
