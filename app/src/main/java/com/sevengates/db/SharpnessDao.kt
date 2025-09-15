package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SharpnessDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entry: SharpnessEntry): Long

    @Query(
        "SELECT * FROM sharpness WHERE dateEpochDay BETWEEN :start AND :end ORDER BY dateEpochDay ASC",
    )
    fun getRange(
        start: Long,
        end: Long,
    ): List<SharpnessEntry>
}
