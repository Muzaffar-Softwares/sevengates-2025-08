package com.sevengates.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

/**
 * Data Access Object for carry log entries.
 * Provides methods to insert and query carry performance data.
 */
@Dao
interface CarryLogDao {
    /**
     * Upserts a carry log entry. If an entry exists for the same epoch_day,
     * it updates the existing entry. Otherwise, it inserts a new entry.
     */
    @Upsert
    suspend fun upsert(entry: CarryLogEntity)

    @Query("SELECT * FROM carry_log WHERE epoch_day = :epochDay LIMIT 1")
    suspend fun getLogForDay(epochDay: Long): CarryLogEntity?

    @Query("SELECT * FROM carry_log ORDER BY epoch_day DESC LIMIT :limit")
    suspend fun getRecentLogs(limit: Int = 30): List<CarryLogEntity>

    @Query("SELECT AVG(weight_lbs) FROM carry_log WHERE epoch_day >= :startDay AND epoch_day <= :endDay")
    suspend fun getAverageWeight(
        startDay: Long,
        endDay: Long,
    ): Double?
}
