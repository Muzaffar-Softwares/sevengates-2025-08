package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface StrengthSetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(sets: List<StrengthSet>): List<Long>

    @Query("SELECT * FROM strength_sets WHERE sessionId = :sessionId ORDER BY id ASC")
    fun getBySession(sessionId: Long): List<StrengthSet>

    @Query("DELETE FROM strength_sets WHERE sessionId = :sessionId")
    fun deleteBySession(sessionId: Long)

    @Query(
        """
        SELECT * FROM strength_sets
        WHERE exercise = :exercise
        ORDER BY updatedAtEpochMillis DESC, id DESC
        LIMIT 1
        """,
    )
    fun latestForExercise(exercise: String): StrengthSet?

    @Query(
        """
        SELECT * FROM strength_sets
        WHERE sessionId IN (:sessionIds)
        ORDER BY sessionId ASC, id ASC
        """,
    )
    fun getBySessionIds(sessionIds: List<Long>): List<StrengthSet>
}
