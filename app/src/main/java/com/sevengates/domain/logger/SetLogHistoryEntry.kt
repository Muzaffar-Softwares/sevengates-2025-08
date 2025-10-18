package com.sevengates.domain.logger

/**
 * Audit trail item for a field mutation within a set draft.
 *
 * Stored alongside the session for recovery or debugging of offline edits.
 */
data class SetLogHistoryEntry(
    val field: String,
    val value: String,
    val updatedAtEpochMillis: Long,
)
