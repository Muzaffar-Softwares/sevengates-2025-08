package com.sevengates.repository

import com.sevengates.db.HealthSnapshotDao
import com.sevengates.db.HealthSnapshotEntity
import com.sevengates.health.HealthSnapshot
import com.sevengates.health.HealthSnapshotStore
import java.time.LocalDate

class RoomHealthSnapshotStore(
    private val dao: HealthSnapshotDao,
) : HealthSnapshotStore {
    override suspend fun upsert(snapshot: HealthSnapshot) {
        dao.upsert(
            HealthSnapshotEntity(
                dateEpochDay = snapshot.date.toEpochDay(),
                steps = snapshot.steps,
                sleepMinutes = snapshot.sleepMinutes,
                restingHeartRateBpm = snapshot.restingHeartRateBpm,
                syncedAtEpochMillis = snapshot.syncedAtEpochMillis,
            ),
        )
    }

    override suspend fun prune(before: LocalDate) {
        dao.deleteOlderThan(before.toEpochDay())
    }
}
