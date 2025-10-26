package com.sevengates.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movement_snacks")
data class MovementSnack(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduledAtEpochMillis: Long,
    val doneAtEpochMillis: Long? = null,
    val missedAtEpochMillis: Long? = null,
    val dismissedAtEpochMillis: Long? = null,
)
