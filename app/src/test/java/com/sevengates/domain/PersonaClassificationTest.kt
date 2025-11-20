package com.sevengates.domain

import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

/**
 * Tests for persona classification system.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 */
class PersonaClassificationTest {
    @Test
    fun `Persona enum contains all three persona types`() {
        // Verify Persona enum has exactly three values
        val personas = Persona.values()
        assertEquals(3, personas.size, "Persona enum should have exactly 3 values")

        // Verify specific persona types exist
        assertTrue(personas.contains(Persona.PERFORMANCE_SEEKER))
        assertTrue(personas.contains(Persona.ACTIVE_OLDER_ADULT))
        assertTrue(personas.contains(Persona.LONGEVITY_ENTHUSIAST))
    }

    @Test
    fun `PersonaProfile contains required fields`() {
        val now = Instant.now()
        val copyVariant =
            CopyVariant(
                onboardingTone = "credibility",
                sessionTone = "data-driven",
                safetyTone = "evidence-based",
                reinforcementTone = "achievement",
            )
        val calibrationDefaults =
            CalibrationDefaults(
                quickLookEnabled = true,
                experimentModeAvailable = true,
                safetyBiasLevel = SafetyBias.BALANCED,
                touchTargetSize = 48.dp,
            )

        val profile =
            PersonaProfile(
                persona = Persona.PERFORMANCE_SEEKER,
                selectedAt = now,
                copyVariant = copyVariant,
                calibrationDefaults = calibrationDefaults,
            )

        assertEquals(Persona.PERFORMANCE_SEEKER, profile.persona)
        assertEquals(now, profile.selectedAt)
        assertNotNull(profile.copyVariant)
        assertNotNull(profile.calibrationDefaults)
    }

    @Test
    fun `CopyVariant contains all tone fields`() {
        val copyVariant =
            CopyVariant(
                onboardingTone = "reassurance",
                sessionTone = "supportive",
                safetyTone = "empathetic",
                reinforcementTone = "encouraging",
            )

        assertEquals("reassurance", copyVariant.onboardingTone)
        assertEquals("supportive", copyVariant.sessionTone)
        assertEquals("empathetic", copyVariant.safetyTone)
        assertEquals("encouraging", copyVariant.reinforcementTone)
    }

    @Test
    fun `CalibrationDefaults contains all configuration fields`() {
        val defaults =
            CalibrationDefaults(
                quickLookEnabled = false,
                experimentModeAvailable = false,
                safetyBiasLevel = SafetyBias.CONSERVATIVE,
                touchTargetSize = 56.dp,
            )

        assertEquals(false, defaults.quickLookEnabled)
        assertEquals(false, defaults.experimentModeAvailable)
        assertEquals(SafetyBias.CONSERVATIVE, defaults.safetyBiasLevel)
        assertEquals(56.dp, defaults.touchTargetSize)
    }

    @Test
    fun `SafetyBias enum contains all three levels`() {
        val levels = SafetyBias.values()
        assertEquals(3, levels.size, "SafetyBias enum should have exactly 3 values")

        assertTrue(levels.contains(SafetyBias.CONSERVATIVE))
        assertTrue(levels.contains(SafetyBias.BALANCED))
        assertTrue(levels.contains(SafetyBias.PROGRESSIVE))
    }

    @Test
    fun `PersonaClassifier selects Performance Seeker profile correctly`() {
        val profile = PersonaClassifier.selectProfile(Persona.PERFORMANCE_SEEKER)

        assertEquals(Persona.PERFORMANCE_SEEKER, profile.persona)
        assertTrue(profile.calibrationDefaults.experimentModeAvailable)
        assertEquals(SafetyBias.BALANCED, profile.calibrationDefaults.safetyBiasLevel)
        assertEquals(48.dp, profile.calibrationDefaults.touchTargetSize)
    }

    @Test
    fun `PersonaClassifier selects Active Older Adult profile correctly`() {
        val profile = PersonaClassifier.selectProfile(Persona.ACTIVE_OLDER_ADULT)

        assertEquals(Persona.ACTIVE_OLDER_ADULT, profile.persona)
        assertEquals(false, profile.calibrationDefaults.experimentModeAvailable)
        assertEquals(SafetyBias.CONSERVATIVE, profile.calibrationDefaults.safetyBiasLevel)
        assertEquals(56.dp, profile.calibrationDefaults.touchTargetSize)
    }

    @Test
    fun `PersonaClassifier selects Longevity Enthusiast profile correctly`() {
        val profile = PersonaClassifier.selectProfile(Persona.LONGEVITY_ENTHUSIAST)

        assertEquals(Persona.LONGEVITY_ENTHUSIAST, profile.persona)
        assertTrue(profile.calibrationDefaults.experimentModeAvailable)
        assertEquals(SafetyBias.BALANCED, profile.calibrationDefaults.safetyBiasLevel)
        assertEquals(48.dp, profile.calibrationDefaults.touchTargetSize)
    }

    @Test
    fun `PersonaClassifier generates appropriate copy variant for Performance Seeker`() {
        val profile = PersonaClassifier.selectProfile(Persona.PERFORMANCE_SEEKER)

        // Performance Seekers should get credibility-focused copy
        assertTrue(
            profile.copyVariant.onboardingTone.contains("credibility") ||
                profile.copyVariant.onboardingTone.contains("data"),
            "Performance Seeker should have credibility or data-focused onboarding tone",
        )
    }

    @Test
    fun `PersonaClassifier generates appropriate copy variant for Active Older Adult`() {
        val profile = PersonaClassifier.selectProfile(Persona.ACTIVE_OLDER_ADULT)

        // Active Older Adults should get reassurance-focused copy
        assertTrue(
            profile.copyVariant.safetyTone.contains("reassurance") ||
                profile.copyVariant.safetyTone.contains("empathetic"),
            "Active Older Adult should have reassurance or empathetic safety tone",
        )
    }

    @Test
    fun `PersonaClassifier generates appropriate copy variant for Longevity Enthusiast`() {
        val profile = PersonaClassifier.selectProfile(Persona.LONGEVITY_ENTHUSIAST)

        // Longevity Enthusiasts should get insight-focused copy
        assertTrue(
            profile.copyVariant.reinforcementTone.contains("insight") ||
                profile.copyVariant.reinforcementTone.contains("data"),
            "Longevity Enthusiast should have insight or data-focused reinforcement tone",
        )
    }

    @Test
    fun `PersonaClassifier sets selectedAt timestamp`() {
        val before = Instant.now()
        val profile = PersonaClassifier.selectProfile(Persona.PERFORMANCE_SEEKER)
        val after = Instant.now()

        assertTrue(
            !profile.selectedAt.isBefore(before) && !profile.selectedAt.isAfter(after),
            "selectedAt should be set to current time",
        )
    }
}
