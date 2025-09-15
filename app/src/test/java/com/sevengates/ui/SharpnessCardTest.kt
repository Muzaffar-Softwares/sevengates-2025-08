package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.repository.SharpnessRepository
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SharpnessCardTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `captures balance and reaction-time then shows weekly trend`() {
        val repo = SharpnessRepository.inMemory()
        compose.setContent { SharpnessCard(repo = repo) }

        compose.onNodeWithTag("Sharpness-Balance-Start").performClick()
        compose.onNodeWithText("Balance saved").assertIsDisplayed()

        compose.onNodeWithTag("Sharpness-Reaction-Start").performClick()
        compose.onNodeWithText("Reaction saved").assertIsDisplayed()

        compose.setContent { WeekScorecard(states = emptyList(), safetyFlags = emptySet()) }
        compose.onNodeWithTag("Sharpness-WeeklyTrend").assertIsDisplayed()
    }
}
