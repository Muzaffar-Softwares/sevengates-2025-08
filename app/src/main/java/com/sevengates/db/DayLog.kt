package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a user's daily training log.
 * Primary key is the date expressed as epoch day (UTC).
 */
@Entity(tableName = "day_logs")
data class DayLog(
    @PrimaryKey val dateEpochDay: Long,
    val workload: Double,
    val proteinMet: Boolean = false,
    val creatineTaken: Boolean = false,
    val sleepHours: Float? = null,
)
