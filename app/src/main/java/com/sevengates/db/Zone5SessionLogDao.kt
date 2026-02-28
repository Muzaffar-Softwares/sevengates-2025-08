package com.sevengates.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface Zone5SessionLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: Zone5SessionLogEntity)

    @Query("SELECT * FROM zone5_session_logs WHERE sessionId = :sessionId LIMIT 1")
    fun getBySessionId(sessionId: Long): Zone5SessionLogEntity?
}
