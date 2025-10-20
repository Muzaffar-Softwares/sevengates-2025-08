package com.sevengates.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "health_snapshots",
    indices = [Index(value = ["dateEpochDay"])],
)
data class HealthSnapshotEntity(
    @PrimaryKey val dateEpochDay: Long,
    val steps: Int?,
    val sleepMinutes: Int?,
    val restingHeartRateBpm: Int?,
    val syncedAtEpochMillis: Long,
)
