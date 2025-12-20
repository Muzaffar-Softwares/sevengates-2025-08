package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface MovementSnackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(snack: MovementSnack): Long

    @Query("SELECT * FROM movement_snacks WHERE id = :id LIMIT 1")
    fun getById(id: Long): MovementSnack?

    @Query("SELECT * FROM movement_snacks ORDER BY id DESC LIMIT 1")
    fun getLatest(): MovementSnack?

    @Query(
        "SELECT COUNT(*) FROM movement_snacks " +
            "WHERE doneAtEpochMillis IS NULL AND dismissedAtEpochMillis IS NULL " +
            "AND scheduledAtEpochMillis <= :now",
    )
    fun countDue(now: Long): Int

    @Query(
        "SELECT * FROM movement_snacks " +
            "WHERE doneAtEpochMillis IS NULL " +
            "AND missedAtEpochMillis IS NULL " +
            "AND dismissedAtEpochMillis IS NULL " +
            "AND scheduledAtEpochMillis < :threshold",
    )
    fun getActiveScheduledBefore(threshold: Long): List<MovementSnack>

    @Transaction
    @Query("UPDATE movement_snacks SET doneAtEpochMillis = :doneAtEpochMillis WHERE id = :id")
    fun markDone(
        id: Long,
        doneAtEpochMillis: Long,
    )

    @Transaction
    @Query("UPDATE movement_snacks SET scheduledAtEpochMillis = :newScheduledAtEpochMillis WHERE id = :id")
    fun markSnoozed(
        id: Long,
        newScheduledAtEpochMillis: Long,
    )

    @Transaction
    @Query("UPDATE movement_snacks SET missedAtEpochMillis = :missedAtEpochMillis WHERE id = :id")
    fun markMissed(
        id: Long,
        missedAtEpochMillis: Long,
    )

    @Transaction
    @Query("UPDATE movement_snacks SET dismissedAtEpochMillis = :dismissedAtEpochMillis WHERE id = :id")
    fun markDismissed(
        id: Long,
        dismissedAtEpochMillis: Long,
    )

    @Query(
        "SELECT * FROM movement_snacks " +
            "WHERE scheduledAtEpochMillis >= :startOfDayMillis " +
            "AND scheduledAtEpochMillis < :endOfDayMillis " +
            "ORDER BY scheduledAtEpochMillis ASC",
    )
    fun getSnacksForDay(
        startOfDayMillis: Long,
        endOfDayMillis: Long,
    ): List<MovementSnack>
}
