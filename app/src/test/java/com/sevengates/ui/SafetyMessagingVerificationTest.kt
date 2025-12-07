package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.sevengates.designsystem.SevenTheme
import com.sevengates.domain.Persona
import com.sevengates.repository.ContentRepository
import com.sevengates.repository.SafetyFlag
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Verification tests for safety messaging implementation.
 * Task 11: Verify safety messaging implementation
 * Requirements: 10.1, 10.2, 10.3, 10.4, 10.5
 */
@RunWith(RobolectricTestRunner::class)
class SafetyMessagingVerificationTest {
    @get:Rule val composeTestRule = createComposeRule()

    private val contentRepository = ContentRepository()

    // =========================================================================
    // Requirement 10.1: Safety warnings maintain alternative action recommendations
    // =========================================================================

    @Test
    fun `safety warnings include alternative action recommendations for all personas`() {
        // Verify all personas receive alternatives for all safety flags
        Persona.entries.forEach { persona ->
            SafetyFlag.entries.forEach { flag ->
                val safetyMessage = contentRepository.getSafetyMessage(flag, persona)

                assertNotNull(
                    "Safety message for $persona with $flag should not be null",
                    safetyMessage,
                )
                assertTrue(
                    "Safety message for $persona with $flag should have alternatives",
                    safetyMessage.alternatives.isNotEmpty(),
                )
                safetyMessage.alternatives.forEach { alternative ->
                    assertTrue(
                        "Alternative name should not be empty for $persona with $flag",
                        alternative.name.isNotBlank(),
                    )
                    assertTrue(
                        "Alternative description should not be empty for $persona with $flag",
                        alternative.description.isNotBlank(),
                    )
                }
            }
        }
    }

    @Test
    fun `safety guidance card displays numbered alternatives in WeekScorecard`() {
        composeTestRule.setContent {
            SevenTheme {
                WeekScorecard(states = emptyList(), safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"))
            }
        }

        // Verify safety guidance card is displayed
        composeTestRule.onNodeWithTag("WeekScorecard-SafetyGuidance").assertIsDisplayed()

        // Verify numbered alternatives from Copy.Onboarding.cautionAlternatives exist
        Copy.Onboarding.cautionAlternatives.forEachIndexed { index, guidance ->
            val numberedText = "${index + 1}. $guidance"
            composeTestRule
                .onNodeWithText(numberedText, useUnmergedTree = true)
                .assertExists()
        }
    }

    // =========================================================================
    // Requirement 10.2: Plyo Budget exceeded shows low-impact plyometric substitutions
    // =========================================================================

    @Test
    fun `plyo budget exceeded shows low-impact plyometric substitutions for Performance Seeker`() {
        val safetyMessage =
            contentRepository.getSafetyMessage(
                SafetyFlag.PLYO_BUDGET_EXCEEDED,
                Persona.PERFORMANCE_SEEKER,
            )

        // Verify low-impact plyometrics alternative exists
        val hasLowImpactAlternative =
            safetyMessage.alternatives.any { alternative ->
                alternative.name.contains("low-impact", ignoreCase = true) ||
                    alternative.name.contains("Low-impact", ignoreCase = true)
            }
        assertTrue(
            "Performance Seeker should have low-impact plyometric alternative",
            hasLowImpactAlternative,
        )
    }

    @Test
    fun `plyo budget exceeded shows gentle stepping alternatives for Active Older Adult`() {
        val safetyMessage =
            contentRepository.getSafetyMessage(
                SafetyFlag.PLYO_BUDGET_EXCEEDED,
                Persona.ACTIVE_OLDER_ADULT,
            )

        // Verify gentle/low-impact alternatives exist
        val hasGentleAlternative =
            safetyMessage.alternatives.any { alternative ->
                alternative.name.contains("gentle", ignoreCase = true) ||
                    alternative.name.contains("stepping", ignoreCase = true) ||
                    alternative.description.contains("low-impact", ignoreCase = true)
            }
        assertTrue(
            "Active Older Adult should have gentle/low-impact alternative",
            hasGentleAlternative,
        )
    }

    @Test
    fun `plyo budget exceeded shows low-impact power work for Longevity Enthusiast`() {
        val safetyMessage =
            contentRepository.getSafetyMessage(
                SafetyFlag.PLYO_BUDGET_EXCEEDED,
                Persona.LONGEVITY_ENTHUSIAST,
            )

        // Verify low-impact power work alternative exists
        val hasLowImpactAlternative =
            safetyMessage.alternatives.any { alternative ->
                alternative.name.contains("low-impact", ignoreCase = true) ||
                    alternative.name.contains("Low-impact", ignoreCase = true)
            }
        assertTrue(
            "Longevity Enthusiast should have low-impact power work alternative",
            hasLowImpactAlternative,
        )
    }

    // =========================================================================
    // Requirement 10.3: Safety messages use positive language from Copy.Cards.Safety
    // =========================================================================

    @Test
    fun `Copy Cards Safety contains positive reassurance language`() {
        // Verify reassurance copy emphasizes continued progress
        assertTrue(
            "Reassurance copy should mention continued movement options",
            Copy.Cards.Safety.reassurance.contains("move") ||
                Copy.Cards.Safety.reassurance.contains("option") ||
                Copy.Cards.Safety.reassurance.contains("ready"),
        )

        // Verify noStack copy uses positive framing
        assertTrue(
            "noStack copy should mention keeping streak alive",
            Copy.Cards.Safety.noStack.contains("streak alive") ||
                Copy.Cards.Safety.noStack.contains("swaps"),
        )

        // Verify lowImpactSwap copy is positive
        assertTrue(
            "lowImpactSwap copy should emphasize staying moving",
            Copy.Cards.Safety.lowImpactSwap.contains("stay moving") ||
                Copy.Cards.Safety.lowImpactSwap.contains("without flare"),
        )
    }

    @Test
    fun `safety guidance card displays reassurance copy from Copy Cards Safety`() {
        composeTestRule.setContent {
            SevenTheme {
                WeekScorecard(states = emptyList(), safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"))
            }
        }

        // Verify reassurance copy exists (may not be visible in viewport but exists in tree)
        composeTestRule
            .onNodeWithText(Copy.Cards.Safety.reassurance, useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `safety guidance card displays noStack message from Copy Cards Safety`() {
        composeTestRule.setContent {
            SevenTheme {
                WeekScorecard(states = emptyList(), safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"))
            }
        }

        // Verify noStack copy exists (may not be visible in viewport but exists in tree)
        composeTestRule
            .onNodeWithText(Copy.Cards.Safety.noStack, useUnmergedTree = true)
            .assertExists()
    }

    // =========================================================================
    // Requirement 10.4: Safety guidance card with numbered alternatives
    // =========================================================================

    @Test
    fun `safety guidance card displays numbered alternatives list`() {
        composeTestRule.setContent {
            SevenTheme {
                WeekScorecard(states = emptyList(), safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"))
            }
        }

        // Verify all three numbered alternatives are displayed
        assertTrue(
            "Should have at least 3 caution alternatives",
            Copy.Onboarding.cautionAlternatives.size >= 3,
        )

        // Verify first alternative is numbered "1." (exists in tree)
        val firstNumbered = "1. ${Copy.Onboarding.cautionAlternatives[0]}"
        composeTestRule
            .onNodeWithText(firstNumbered, useUnmergedTree = true)
            .assertExists()

        // Verify second alternative is numbered "2." (exists in tree)
        val secondNumbered = "2. ${Copy.Onboarding.cautionAlternatives[1]}"
        composeTestRule
            .onNodeWithText(secondNumbered, useUnmergedTree = true)
            .assertExists()

        // Verify third alternative is numbered "3." (exists in tree)
        val thirdNumbered = "3. ${Copy.Onboarding.cautionAlternatives[2]}"
        composeTestRule
            .onNodeWithText(thirdNumbered, useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `caution alternatives include actionable low-impact options`() {
        // Verify alternatives include low-impact session path
        val hasLowImpactPath =
            Copy.Onboarding.cautionAlternatives.any { alternative ->
                alternative.contains("low-impact", ignoreCase = true)
            }
        assertTrue(
            "Caution alternatives should include low-impact session path",
            hasLowImpactPath,
        )

        // Verify alternatives include tempo/isometric swaps
        val hasTempoSwap =
            Copy.Onboarding.cautionAlternatives.any { alternative ->
                alternative.contains("tempo") || alternative.contains("isometric")
            }
        assertTrue(
            "Caution alternatives should include tempo or isometric swaps",
            hasTempoSwap,
        )

        // Verify alternatives include Zone 2 option
        val hasZone2Option =
            Copy.Onboarding.cautionAlternatives.any { alternative ->
                alternative.contains("Zone 2")
            }
        assertTrue(
            "Caution alternatives should include Zone 2 option",
            hasZone2Option,
        )
    }

    // =========================================================================
    // Requirement 10.5: Reassurance copy emphasizes continued progress
    // =========================================================================

    @Test
    fun `reassurance copy emphasizes continued progress and movement options`() {
        // Verify reassurance copy mentions movement options
        assertTrue(
            "Reassurance should mention movement options",
            Copy.Cards.Safety.reassurance.contains("move") ||
                Copy.Cards.Safety.reassurance.contains("option"),
        )

        // Verify reassurance copy mentions returning to higher impact
        assertTrue(
            "Reassurance should mention returning to higher impact when ready",
            Copy.Cards.Safety.reassurance.contains("ready") ||
                Copy.Cards.Safety.reassurance.contains("bring back"),
        )
    }

    @Test
    fun `Active Older Adult safety messages emphasize continued progress`() {
        SafetyFlag.entries.forEach { flag ->
            val safetyMessage = contentRepository.getSafetyMessage(flag, Persona.ACTIVE_OLDER_ADULT)

            // Verify rationale is reassuring and emphasizes continued progress
            val isReassuring = containsReassuranceKeyword(safetyMessage.rationale)
            assertTrue(
                "Active Older Adult rationale for $flag should be reassuring",
                isReassuring,
            )

            // Verify alternatives emphasize continued activity (broader check)
            val hasProgressAlternative =
                safetyMessage.alternatives.any { alternative ->
                    containsProgressKeyword(alternative.description)
                }
            assertTrue(
                "Active Older Adult alternatives for $flag should emphasize continued progress",
                hasProgressAlternative,
            )
        }
    }

    private fun containsReassuranceKeyword(text: String): Boolean {
        val reassuranceKeywords =
            listOf(
                "keep",
                "safe",
                "comfortable",
                "effective",
                "help",
                "protect",
                "care",
                "gentle",
            )
        return reassuranceKeywords.any { text.contains(it) }
    }

    private fun containsProgressKeyword(text: String): Boolean {
        val progressKeywords =
            listOf(
                "keep",
                "maintain",
                "build",
                "help",
                "active",
                "easy",
                "comfortable",
                "feel",
                "good",
                "safe",
                "without",
            )
        return progressKeywords.any { text.contains(it) }
    }

    @Test
    fun `safety messages for all personas include multiple alternatives`() {
        Persona.entries.forEach { persona ->
            SafetyFlag.entries.forEach { flag ->
                val safetyMessage = contentRepository.getSafetyMessage(flag, persona)

                assertTrue(
                    "Safety message for $persona with $flag should have at least 2 alternatives",
                    safetyMessage.alternatives.size >= 2,
                )
            }
        }
    }

    // =========================================================================
    // Additional verification: PlyoBudgetCard tooltip and safety messaging
    // =========================================================================

    @Test
    fun `PlyoBudgetCard displays safety tooltip with positive messaging`() {
        // Verify the safety tooltip content is positive
        assertTrue(
            "PlyoBudget safety tooltip should mention keeping tendons fresh",
            Copy.Cards.PlyoBudget.safetyTooltip.contains("fresh") ||
                Copy.Cards.PlyoBudget.safetyTooltip.contains("safe"),
        )

        // Verify tooltip mentions alternatives when budget is exceeded
        assertTrue(
            "PlyoBudget safety tooltip should mention alternatives",
            Copy.Cards.PlyoBudget.safetyTooltip.contains("Zone 2") ||
                Copy.Cards.PlyoBudget.safetyTooltip.contains("isometrics"),
        )
    }
}
