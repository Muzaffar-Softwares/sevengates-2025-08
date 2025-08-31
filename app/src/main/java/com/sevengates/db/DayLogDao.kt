package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DayLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(dayLog: DayLog)

    @Query("SELECT * FROM day_logs WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    fun getByDate(dateEpochDay: Long): DayLog?

    @Query("SELECT * FROM day_logs ORDER BY dateEpochDay DESC LIMIT :numDays")
    fun getLastNDays(numDays: Int): List<DayLog>

    @Query(
        """
        SELECT COALESCE(SUM(workload), 0.0)
        FROM day_logs
        WHERE dateEpochDay BETWEEN :fromEpochDay AND :toEpochDay
        """,
    )
    fun sumWorkloadBetween(
        fromEpochDay: Long,
        toEpochDay: Long,
    ): Double
}
