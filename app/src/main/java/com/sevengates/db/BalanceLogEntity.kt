package com.sevengates.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for persisting balance drill performance data.
 * Tracks duration held per leg for the Balance category drills.
 */
@Entity(
    tableName = "balance_log",
    indices = [Index(value = ["epoch_day"], unique = true)],
)
data class BalanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "left_seconds") val leftSeconds: Int,
    @ColumnInfo(name = "right_seconds") val rightSeconds: Int,
)
