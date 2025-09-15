package com.sevengates.repository

import com.sevengates.db.SharpnessDao
import com.sevengates.db.SharpnessEntry
import java.time.LocalDate
import java.util.concurrent.CopyOnWriteArrayList

class SharpnessRepository(
    private val dao: SharpnessDao,
) {
    fun saveBalance(
        date: LocalDate,
        seconds: Int,
    ) {
        dao.insert(
            SharpnessEntry(
                dateEpochDay = date.toEpochDay(),
                balanceSeconds = seconds,
                reactionMs = null,
            ),
        )
    }

    fun saveReaction(
        date: LocalDate,
        reactionMs: Int,
    ) {
        dao.insert(
            SharpnessEntry(
                dateEpochDay = date.toEpochDay(),
                balanceSeconds = null,
                reactionMs = reactionMs,
            ),
        )
    }

    fun weekly(date: LocalDate): List<SharpnessEntry> {
        val end = date.toEpochDay()
        val start = end - 6
        return dao.getRange(start, end)
    }

    companion object {
        /** Lightweight in-memory repo for tests without Android context. */
        fun inMemory(): SharpnessRepository {
            class FakeDao : SharpnessDao {
                private val data = CopyOnWriteArrayList<SharpnessEntry>()

                override fun insert(entry: SharpnessEntry): Long {
                    val nextId = (data.maxOfOrNull { it.id } ?: 0L) + 1L
                    val toStore = entry.copy(id = nextId)
                    data.add(toStore)
                    return nextId
                }

                override fun getRange(
                    start: Long,
                    end: Long,
                ): List<SharpnessEntry> {
                    return data.filter { it.dateEpochDay in start..end }.sortedBy { it.dateEpochDay }
                }
            }
            return SharpnessRepository(FakeDao())
        }
    }
}
