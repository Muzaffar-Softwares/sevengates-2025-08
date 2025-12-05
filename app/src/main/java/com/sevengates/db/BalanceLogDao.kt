package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for balance log entries.
 * Provides methods to insert and query balance performance data.
 */
@Dao
interface BalanceLogDao {
    @Insert
    suspend fun insert(entry: BalanceLogEntity)

    @Query("SELECT * FROM balance_log ORDER BY epoch_day DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 30): Flow<List<BalanceLogEntity>>

    @Query("SELECT * FROM balance_log WHERE epoch_day = :epochDay LIMIT 1")
    suspend fun getLogForDay(epochDay: Long): BalanceLogEntity?
}
