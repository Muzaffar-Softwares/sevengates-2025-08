package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_snapshots")
data class HealthSnapshotEntity(
    @PrimaryKey val dateEpochDay: Long,
    val steps: Int?,
    val sleepMinutes: Int?,
    val restingHeartRateBpm: Int?,
    val syncedAtEpochMillis: Long,
)
