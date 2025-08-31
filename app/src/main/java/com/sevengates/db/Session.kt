package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Represents a training session performed by the user.
 */
@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val type: SessionType,
    val durationMinutes: Int,
    val perceivedExertion: Int,
)

enum class SessionType {
    STRENGTH,
    CARDIO,
    MOBILITY,
    OTHER,
}
