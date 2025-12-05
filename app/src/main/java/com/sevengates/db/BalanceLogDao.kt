package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for balance log entries.
 * Provides methods to insert and query balance performance data.
 */
@Dao
interface BalanceLogDao {
    /**
     * Upserts a balance log entry. If an entry exists for the same epoch_day,
     * it updates the existing entry preserving the original ID. Otherwise,
     * it inserts a new entry.
     */
    @Transaction
    suspend fun upsert(entry: BalanceLogEntity) {
        val existing = getLogForDay(entry.epochDay)
        if (existing != null) {
            updateInternal(entry.copy(id = existing.id))
        } else {
            insertInternal(entry)
        }
    }

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInternal(entry: BalanceLogEntity)

    @Update
    suspend fun updateInternal(entry: BalanceLogEntity)

    @Query("SELECT * FROM balance_log ORDER BY epoch_day DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 30): Flow<List<BalanceLogEntity>>

    @Query("SELECT * FROM balance_log WHERE epoch_day = :epochDay ORDER BY id DESC LIMIT 1")
    suspend fun getLogForDay(epochDay: Long): BalanceLogEntity?
}
