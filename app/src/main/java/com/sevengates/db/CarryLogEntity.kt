package com.sevengates.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for persisting carry drill performance data.
 * Tracks total weight carried for the Carries category drills.
 */
@Entity(tableName = "carry_log")
data class CarryLogEntity(
    @PrimaryKey
    @ColumnInfo(name = "epoch_day")
    val epochDay: Long,
    @ColumnInfo(name = "weight_lbs") val weightLbs: Int,
)
