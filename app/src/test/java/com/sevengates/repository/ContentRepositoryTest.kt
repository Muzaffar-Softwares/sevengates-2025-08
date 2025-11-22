package com.sevengates.repository

import com.sevengates.domain.Persona
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for ContentRepository persona-aware copy selection.
 * Requirements: 8.1, 8.2, 8.3, 8.4, 8.5
 */
class ContentRepositoryTest {
    /**
     * Test persona-specific copy selection for onboarding.
     * Requirement 8.1: Persona-Aware Copy Infrastructure
     * Requirement 8.2: Store selected Persona Overlay in user preferences
     */
    @Test
    fun `getOnboardingCopy returns persona-specific copy for Performance Seeker`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.PERFORMANCE_SEEKER
        val step = OnboardingStep.SESSION_LENGTH

        // Act
        val copy = repository.getOnboardingCopy(persona, step)

        // Assert
        assertNotNull("Copy should not be null", copy)
        assertTrue(
            "Performance Seeker copy should contain credibility signals",
            copy.contains("data") || copy.contains("evidence") || copy.contains("research"),
        )
    }

    @Test
    fun `getOnboardingCopy returns persona-specific copy for Active Older Adult`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.ACTIVE_OLDER_ADULT
        val step = OnboardingStep.SESSION_LENGTH

        // Act
        val copy = repository.getOnboardingCopy(persona, step)

        // Assert
        assertNotNull("Copy should not be null", copy)
        assertTrue(
            "Active Older Adult copy should be reassuring",
            copy.contains("safe") || copy.contains("comfortable") || copy.contains("gentle"),
        )
    }

    @Test
    fun `getOnboardingCopy returns persona-specific copy for Longevity Enthusiast`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.LONGEVITY_ENTHUSIAST
        val step = OnboardingStep.SESSION_LENGTH

        // Act
        val copy = repository.getOnboardingCopy(persona, step)

        // Assert
        assertNotNull("Copy should not be null", copy)
        assertTrue(
            "Longevity Enthusiast copy should be insight-driven",
            copy.contains("insight") || copy.contains("optimize") || copy.contains("longevity"),
        )
    }

    /**
     * Test safety message generation with alternatives.
     * Requirement 8.3: Provide Copy variant system that selects text based on Persona Overlay
     * Requirement 8.4: Surface credibility signals for Performance Seeker
     * Requirement 8.5: Use reassurance-first copy for Active Older Adult
     */
    @Test
    fun `getSafetyMessage returns warning with alternatives for Performance Seeker`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.PERFORMANCE_SEEKER
        val flag = SafetyFlag.PLYO_BUDGET_EXCEEDED

        // Act
        val safetyMessage = repository.getSafetyMessage(flag, persona)

        // Assert
        assertNotNull("Safety message should not be null", safetyMessage)
        assertNotNull("Warning should not be null", safetyMessage.warning)
        assertNotNull("Rationale should not be null", safetyMessage.rationale)
        assertTrue(
            "Should have at least one alternative",
            safetyMessage.alternatives.isNotEmpty(),
        )
        assertTrue(
            "Performance Seeker rationale should be evidence-based",
            safetyMessage.rationale.contains("tendon") ||
                safetyMessage.rationale.contains("load") ||
                safetyMessage.rationale.contains("recovery"),
        )
    }

    @Test
    fun `getSafetyMessage returns reassuring message for Active Older Adult`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.ACTIVE_OLDER_ADULT
        val flag = SafetyFlag.PLYO_BUDGET_EXCEEDED

        // Act
        val safetyMessage = repository.getSafetyMessage(flag, persona)

        // Assert
        assertNotNull("Safety message should not be null", safetyMessage)
        assertTrue(
            "Active Older Adult warning should be reassuring",
            safetyMessage.warning.contains("safe") ||
                safetyMessage.warning.contains("protect") ||
                safetyMessage.warning.contains("comfortable"),
        )
        assertTrue(
            "Should have multiple alternatives",
            safetyMessage.alternatives.size >= 2,
        )
    }

    @Test
    fun `getSafetyMessage alternatives include actionable options`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.LONGEVITY_ENTHUSIAST
        val flag = SafetyFlag.HIGH_ACWR

        // Act
        val safetyMessage = repository.getSafetyMessage(flag, persona)

        // Assert
        safetyMessage.alternatives.forEach { alternative ->
            assertNotNull("Alternative name should not be null", alternative.name)
            assertNotNull("Alternative description should not be null", alternative.description)
            assertTrue(
                "Alternative name should not be empty",
                alternative.name.isNotBlank(),
            )
            assertTrue(
                "Alternative description should not be empty",
                alternative.description.isNotBlank(),
            )
        }
    }

    /**
     * Test coach note context evaluation.
     * Requirement 8.1: Persona-Aware Copy Infrastructure
     * Requirement 8.3: Provide Copy variant system
     */
    @Test
    fun `getCoachNote returns context-appropriate note for Performance Seeker`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.PERFORMANCE_SEEKER
        val context =
            CoachNoteContext(
                weeklyCompliance = 0.85f,
                readinessStreak = 5,
                recentDeviations = 2,
                plyoBudgetUtilization = 0.7f,
            )

        // Act
        val coachNote = repository.getCoachNote(context, persona)

        // Assert
        assertNotNull("Coach note should not be null", coachNote)
        assertTrue(
            "Coach note should not be empty",
            coachNote.isNotBlank(),
        )
        assertTrue(
            "Performance Seeker note should be achievement-oriented",
            coachNote.contains("progress") ||
                coachNote.contains("performance") ||
                coachNote.contains("improvement"),
        )
    }

    @Test
    fun `getCoachNote returns encouraging note for Active Older Adult`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.ACTIVE_OLDER_ADULT
        val context =
            CoachNoteContext(
                weeklyCompliance = 0.60f,
                readinessStreak = 3,
                recentDeviations = 1,
                plyoBudgetUtilization = 0.4f,
            )

        // Act
        val coachNote = repository.getCoachNote(context, persona)

        // Assert
        assertNotNull("Coach note should not be null", coachNote)
        assertTrue(
            "Active Older Adult note should be encouraging",
            coachNote.contains("great") ||
                coachNote.contains("well done") ||
                coachNote.contains("keep") ||
                coachNote.contains("consistent"),
        )
    }

    @Test
    fun `getCoachNote adapts to low compliance context`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.LONGEVITY_ENTHUSIAST
        val lowComplianceContext =
            CoachNoteContext(
                weeklyCompliance = 0.30f,
                readinessStreak = 1,
                recentDeviations = 5,
                plyoBudgetUtilization = 0.2f,
            )

        // Act
        val coachNote = repository.getCoachNote(lowComplianceContext, persona)

        // Assert
        assertNotNull("Coach note should not be null", coachNote)
        assertTrue(
            "Low compliance note should be supportive",
            coachNote.contains("restart") ||
                coachNote.contains("return") ||
                coachNote.contains("back") ||
                coachNote.contains("continue"),
        )
    }

    @Test
    fun `getCoachNote adapts to high compliance context`() {
        // Arrange
        val repository = ContentRepository()
        val persona = Persona.PERFORMANCE_SEEKER
        val highComplianceContext =
            CoachNoteContext(
                weeklyCompliance = 0.95f,
                readinessStreak = 10,
                recentDeviations = 0,
                plyoBudgetUtilization = 0.9f,
            )

        // Act
        val coachNote = repository.getCoachNote(highComplianceContext, persona)

        // Assert
        assertNotNull("Coach note should not be null", coachNote)
        assertTrue(
            "High compliance note should acknowledge achievement",
            coachNote.contains("excellent") ||
                coachNote.contains("outstanding") ||
                coachNote.contains("strong") ||
                coachNote.contains("consistent"),
        )
    }
}
