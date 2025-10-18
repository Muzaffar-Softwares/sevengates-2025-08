package com.sevengates.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Write-ahead log entry capturing a single field mutation for a draft set.
 *
 * Entries remain even after application to provide recovery history. Pending
 * entries are identified by a `null` `appliedSessionId`.
 */
@Entity(
    tableName = "set_log_wal",
    indices = [
        Index(value = ["draftId", "setId", "field"]),
        Index(value = ["appliedSessionId"]),
    ],
    foreignKeys = [
        ForeignKey(
            entity = Session::class,
            parentColumns = ["id"],
            childColumns = ["appliedSessionId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class SetLogWalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val draftId: String,
    val setId: String,
    val field: String,
    val value: String,
    val updatedAtEpochMillis: Long,
    val appliedSessionId: Long? = null,
)
