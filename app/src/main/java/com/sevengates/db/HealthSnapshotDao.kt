package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface HealthSnapshotDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: HealthSnapshotEntity)

    @Query("DELETE FROM health_snapshots WHERE dateEpochDay < :thresholdEpochDay")
    suspend fun deleteOlderThan(thresholdEpochDay: Long)
}
