package com.sevengates.domain

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.Instant

/*
 * Persona classification system for tailoring copy and defaults.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 */

/**
 * User persona types that drive copy variants and calibration defaults.
 */
enum class Persona {
    PERFORMANCE_SEEKER,
    ACTIVE_OLDER_ADULT,
    LONGEVITY_ENTHUSIAST,
}

/**
 * Safety bias levels for training recommendations.
 */
enum class SafetyBias {
    CONSERVATIVE,
    BALANCED,
    PROGRESSIVE,
}

/**
 * Copy tone variants for different contexts.
 */
data class CopyVariant(
    val onboardingTone: String,
    val sessionTone: String,
    val safetyTone: String,
    val reinforcementTone: String,
)

/**
 * Calibration defaults based on persona.
 */
data class CalibrationDefaults(
    val quickLookEnabled: Boolean,
    val experimentModeAvailable: Boolean,
    val safetyBiasLevel: SafetyBias,
    val touchTargetSize: Dp,
)

/**
 * Complete persona profile with copy variants and calibration defaults.
 */
data class PersonaProfile(
    val persona: Persona,
    val selectedAt: Instant,
    val copyVariant: CopyVariant,
    val calibrationDefaults: CalibrationDefaults,
)

/**
 * Classifier that selects appropriate profile based on persona.
 */
object PersonaClassifier {
    private data class PersonaConfiguration(
        val copyVariant: CopyVariant,
        val calibrationDefaults: CalibrationDefaults,
    )

    private val personaConfigurations =
        mapOf(
            Persona.PERFORMANCE_SEEKER to
                PersonaConfiguration(
                    copyVariant =
                        CopyVariant(
                            onboardingTone = "credibility-focused",
                            sessionTone = "data-driven",
                            safetyTone = "evidence-based",
                            reinforcementTone = "achievement-oriented",
                        ),
                    calibrationDefaults =
                        CalibrationDefaults(
                            quickLookEnabled = true,
                            experimentModeAvailable = true,
                            safetyBiasLevel = SafetyBias.BALANCED,
                            touchTargetSize = 48.dp,
                        ),
                ),
            Persona.ACTIVE_OLDER_ADULT to
                PersonaConfiguration(
                    copyVariant =
                        CopyVariant(
                            onboardingTone = "reassurance-first",
                            sessionTone = "supportive",
                            safetyTone = "empathetic-reassurance",
                            reinforcementTone = "encouraging",
                        ),
                    calibrationDefaults =
                        CalibrationDefaults(
                            quickLookEnabled = true,
                            experimentModeAvailable = false,
                            safetyBiasLevel = SafetyBias.CONSERVATIVE,
                            touchTargetSize = 56.dp,
                        ),
                ),
            Persona.LONGEVITY_ENTHUSIAST to
                PersonaConfiguration(
                    copyVariant =
                        CopyVariant(
                            onboardingTone = "insight-driven",
                            sessionTone = "data-informed",
                            safetyTone = "evidence-based",
                            reinforcementTone = "insight-focused",
                        ),
                    calibrationDefaults =
                        CalibrationDefaults(
                            quickLookEnabled = true,
                            experimentModeAvailable = true,
                            safetyBiasLevel = SafetyBias.BALANCED,
                            touchTargetSize = 48.dp,
                        ),
                ),
        )

    /**
     * Selects a complete PersonaProfile based on the given Persona.
     * Sets selectedAt to current time and configures appropriate copy variants
     * and calibration defaults.
     */
    fun selectProfile(persona: Persona): PersonaProfile {
        val configuration = personaConfigurations.getValue(persona)
        return PersonaProfile(
            persona = persona,
            selectedAt = Instant.now(),
            copyVariant = configuration.copyVariant,
            calibrationDefaults = configuration.calibrationDefaults,
        )
    }
}
