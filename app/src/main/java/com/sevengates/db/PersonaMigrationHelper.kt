package com.sevengates.db

import androidx.compose.ui.unit.dp
import com.sevengates.domain.CalibrationDefaults
import com.sevengates.domain.CopyVariant
import com.sevengates.domain.Persona
import com.sevengates.domain.PersonaClassifier
import com.sevengates.domain.PersonaProfile
import com.sevengates.domain.SafetyBias
import com.sevengates.ui.EquipmentOption
import com.sevengates.ui.UserProfile

/**
 * Helper for migrating existing user data to persona system.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 */
object PersonaMigrationHelper {
    /**
     * Infers persona from existing user profile based on configuration choices.
     */
    fun inferPersonaFromProfile(profile: UserProfile): Persona =
        when {
            // Users with caution flag are likely Active Older Adults
            profile.caution -> Persona.ACTIVE_OLDER_ADULT

            // Users with full gym equipment and longer sessions are likely Performance Seekers
            profile.equipment == EquipmentOption.FULL_GYM && profile.sessionMinutes >= 45 ->
                Persona.PERFORMANCE_SEEKER

            // Default to Longevity Enthusiast for moderate settings
            else -> Persona.LONGEVITY_ENTHUSIAST
        }

    /**
     * Creates a PersonaProfile from a Persona enum using PersonaClassifier.
     */
    fun createPersonaProfile(persona: Persona): PersonaProfile = PersonaClassifier.selectProfile(persona)

    /**
     * Converts PersonaProfile domain model to Room entity.
     */
    fun toEntity(profile: PersonaProfile): PersonaProfileEntity =
        PersonaProfileEntity(
            persona = profile.persona.name,
            selectedAtEpochMillis = profile.selectedAt.toEpochMilli(),
            onboardingTone = profile.copyVariant.onboardingTone,
            sessionTone = profile.copyVariant.sessionTone,
            safetyTone = profile.copyVariant.safetyTone,
            reinforcementTone = profile.copyVariant.reinforcementTone,
            quickLookEnabled = profile.calibrationDefaults.quickLookEnabled,
            experimentModeAvailable = profile.calibrationDefaults.experimentModeAvailable,
            safetyBiasLevel = profile.calibrationDefaults.safetyBiasLevel.name,
            touchTargetSizeDp = profile.calibrationDefaults.touchTargetSize.value.toInt(),
        )

    /**
     * Converts Room entity to PersonaProfile domain model.
     */
    fun fromEntity(entity: PersonaProfileEntity): PersonaProfile =
        PersonaProfile(
            persona = Persona.valueOf(entity.persona),
            selectedAt = java.time.Instant.ofEpochMilli(entity.selectedAtEpochMillis),
            copyVariant =
                CopyVariant(
                    onboardingTone = entity.onboardingTone,
                    sessionTone = entity.sessionTone,
                    safetyTone = entity.safetyTone,
                    reinforcementTone = entity.reinforcementTone,
                ),
            calibrationDefaults =
                CalibrationDefaults(
                    quickLookEnabled = entity.quickLookEnabled,
                    experimentModeAvailable = entity.experimentModeAvailable,
                    safetyBiasLevel = SafetyBias.valueOf(entity.safetyBiasLevel),
                    touchTargetSize = entity.touchTargetSizeDp.dp,
                ),
        )
}
