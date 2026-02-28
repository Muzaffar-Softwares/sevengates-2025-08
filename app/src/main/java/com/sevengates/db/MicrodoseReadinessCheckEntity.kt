package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "microdose_readiness_checks")
data class MicrodoseReadinessCheckEntity(
    @PrimaryKey val dateEpochDay: Long,
    val painLevel: String,
    val painRegion: String? = null,
    val energy: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
