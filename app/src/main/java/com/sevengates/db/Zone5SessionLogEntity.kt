package com.sevengates.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "zone5_session_logs",
    foreignKeys = [
        ForeignKey(
            entity = Session::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["sessionId"])],
)
data class Zone5SessionLogEntity(
    @PrimaryKey val sessionId: Long,
    val templateId: String,
    val modality: String,
    val effortBucket: String? = null,
    val painLevel: String,
    val painRegion: String? = null,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
