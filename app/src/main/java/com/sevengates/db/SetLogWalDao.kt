package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SetLogWalDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(entry: SetLogWalEntry): Long

    @Query(
        """
        SELECT * FROM set_log_wal
        WHERE draftId = :draftId AND appliedSessionId IS NULL
        ORDER BY updatedAtEpochMillis ASC, id ASC
        """,
    )
    fun pendingEntriesForDraft(draftId: String): List<SetLogWalEntry>

    @Query(
        """
        UPDATE set_log_wal
        SET appliedSessionId = :sessionId
        WHERE draftId = :draftId AND appliedSessionId IS NULL
        """,
    )
    fun markApplied(
        draftId: String,
        sessionId: Long,
    )
}
