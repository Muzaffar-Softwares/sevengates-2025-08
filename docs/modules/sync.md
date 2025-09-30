# Sync Module (`com.sevengates.sync`)

The sync layer is scoped for Milestone 12. No production code lives under `com.sevengates.sync` yet; this document captures the intended design so future work lands consistently.

## Goals
- Background sync of summaries (session metadata, tendon flags, weekly trends)—**never raw set-by-set data**.
- Toggle-controlled: local-only experience must continue working without an account.
- Deterministic conflict policy: last-write-wins for additive metrics, merge-with-max for safety caps, replay queues for deletions.

## Planned Architecture
1. **Storage:**
   - Local queue table `sync_outbox` capturing payload, payload type, and retry metadata.
   - `SyncState` table tracking last successful sync time per channel (sessions, analytics, health).
2. **Workers:**
   - `SyncScheduler` enqueues `WorkManager` jobs when the app enters foreground, on network reconnect, or when the user explicitly requests sync.
   - Workers dequeue payloads in FIFO order, POST to the backend, and mark items as synced on HTTP 200s; retry with exponential backoff on 5xx/connection errors.
3. **API Layer:**
   - Retrofit/Ktor client with auth interceptor (account work tracked under `TASK-AUTH-001`).
   - Use protobuf/JSON payloads with schema versioning to allow additive evolution.
4. **Conflict Resolution:**
   - Server sends authoritative weekly summaries; client reconciles by taking max safety caps and the latest `updatedAt` for logs.
   - On conflict, record a local analytics event for observability.

## Integration Points
- Consumes data from Room DAOs (`SessionDao`, `DayLogDao`, analytics) and health calculators.
- Emits domain events when sync succeeds/fails so UI can surface banners/snackbars.
- Data retention policy requires clearing `sync_outbox` when a deletion request completes (see [Data Retention & Deletion](../policies/data-retention.md)).

## Testing Strategy
- Unit tests: pure Kotlin tests with fake HTTP client and fake clock/backoff scheduler.
- Integration tests: Robolectric tests validating `WorkManager` enqueue/dequeue behaviour with `SyncOutboxDao`.
- Contract tests: JSON/protobuf fixtures shared with backend repo once available.

## TODO Before Implementation
- Finalize backend endpoint contracts and auth provider selection (Firebase vs. Supabase).
- Decide whether to bundle sync toggles into feature flags or remote config.
- Define analytics events for sync success/failure and queue depth.
