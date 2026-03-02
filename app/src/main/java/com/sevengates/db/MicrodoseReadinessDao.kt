package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MicrodoseReadinessDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(entity: MicrodoseReadinessCheckEntity)

    @Query("SELECT * FROM microdose_readiness_checks WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    fun getByDate(dateEpochDay: Long): MicrodoseReadinessCheckEntity?

    @Query("SELECT * FROM microdose_readiness_checks WHERE dateEpochDay >= :sinceEpochDay ORDER BY dateEpochDay DESC")
    fun findSince(sinceEpochDay: Long): List<MicrodoseReadinessCheckEntity>
}
