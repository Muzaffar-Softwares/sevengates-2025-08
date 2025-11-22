package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing persona profile data.
 * Requirements: 8.1 - Persona-Aware Copy Infrastructure
 */
@Entity(tableName = "persona_profiles")
data class PersonaProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val persona: String,
    val selectedAtEpochMillis: Long,
    val onboardingTone: String,
    val sessionTone: String,
    val safetyTone: String,
    val reinforcementTone: String,
    val quickLookEnabled: Boolean,
    val experimentModeAvailable: Boolean,
    val safetyBiasLevel: String,
    val touchTargetSizeDp: Int,
)
