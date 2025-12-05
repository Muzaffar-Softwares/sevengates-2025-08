# Design Document: Balance Log Stale Entry Fix

## Overview

This design addresses a data integrity bug where `getLogForDay` can return stale balance log entries when a user re-logs performance on the same day. The fix involves three changes:

1. **Query ordering**: Add `ORDER BY id DESC` to ensure the most recent entry is returned
2. **Upsert semantics**: Change from `@Insert` to `@Upsert` with `epoch_day` as the conflict target
3. **Schema migration**: Add a unique constraint on `epoch_day` and deduplicate existing data

## Architecture

```mermaid
graph TB
    subgraph "Current (Buggy)"
        A1[Insert Entry] --> B1[Multiple rows per epoch_day]
        B1 --> C1[getLogForDay returns arbitrary row]
    end
    
    subgraph "Fixed"
        A2[Upsert Entry] --> B2[One row per epoch_day]
        B2 --> C2[getLogForDay returns latest row]
    end
```

## Components and Interfaces

### 1. BalanceLogDao (Modified)

```kotlin
@Dao
interface BalanceLogDao {
    @Upsert
    suspend fun upsert(entry: BalanceLogEntity)
    
    @Query("SELECT * FROM balance_log ORDER BY epoch_day DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 30): Flow<List<BalanceLogEntity>>
    
    @Query("SELECT * FROM balance_log WHERE epoch_day = :epochDay ORDER BY id DESC LIMIT 1")
    suspend fun getLogForDay(epochDay: Long): BalanceLogEntity?
}
```

**Changes:**
- Replace `insert()` with `upsert()` - Room's `@Upsert` handles insert-or-update based on primary key or unique constraint conflicts
- Add `ORDER BY id DESC` to `getLogForDay` query as a safety net (the unique constraint should prevent duplicates, but ordering ensures correctness even if duplicates exist)

### 2. BalanceLogEntity (Modified)

```kotlin
@Entity(
    tableName = "balance_log",
    indices = [Index(value = ["epoch_day"], unique = true)],
)
data class BalanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "left_seconds") val leftSeconds: Int,
    @ColumnInfo(name = "right_seconds") val rightSeconds: Int,
)
```

**Changes:**
- Add `unique = true` to the `epoch_day` index

### 3. Migration 15 to 16

```kotlin
fun migration15To16(): Migration =
    object : Migration(15, 16) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.migrateBalanceLogToUniqueEpochDay()
        }
    }

private fun SupportSQLiteDatabase.migrateBalanceLogToUniqueEpochDay() {
    // Step 1: Create new table with unique constraint
    execSQL(
        """
        CREATE TABLE IF NOT EXISTS balance_log_new (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            epoch_day INTEGER NOT NULL,
            left_seconds INTEGER NOT NULL,
            right_seconds INTEGER NOT NULL
        )
        """.trimIndent(),
    )
    execSQL(
        "CREATE UNIQUE INDEX IF NOT EXISTS index_balance_log_epoch_day ON balance_log_new(epoch_day)",
    )
    
    // Step 2: Copy data, keeping only the highest id per epoch_day
    execSQL(
        """
        INSERT INTO balance_log_new (id, epoch_day, left_seconds, right_seconds)
        SELECT id, epoch_day, left_seconds, right_seconds
        FROM balance_log
        WHERE id IN (
            SELECT MAX(id) FROM balance_log GROUP BY epoch_day
        )
        """.trimIndent(),
    )
    
    // Step 3: Drop old table and rename new table
    execSQL("DROP TABLE IF EXISTS balance_log")
    execSQL("ALTER TABLE balance_log_new RENAME TO balance_log")
}
```

## Data Models

### BalanceLogEntity Changes

| Field | Type | Change |
|-------|------|--------|
| id | Long (PK, autoGenerate) | No change |
| epochDay | Long | Add unique index |
| leftSeconds | Int | No change |
| rightSeconds | Int | No change |

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Latest Entry Returned

*For any* database state with one or more balance log entries for a given epoch_day, calling `getLogForDay(epochDay)` SHALL return the entry with the highest id value for that epoch_day.

**Validates: Requirements 1.1, 1.2**

### Property 2: Upsert Round-Trip

*For any* valid BalanceLogEntity with epochDay E, leftSeconds L, and rightSeconds R:
- If no entry exists for epoch_day E, upserting SHALL create a new entry
- If an entry already exists for epoch_day E, upserting SHALL update that entry with the new L and R values
- Querying by epoch_day E after upsert SHALL return an entity with leftSeconds = L and rightSeconds = R

**Validates: Requirements 2.1, 2.2**

### Property 3: Upsert ID Preservation

*For any* existing BalanceLogEntity with id I and epoch_day E, upserting a new entry with the same epoch_day E SHALL preserve the original id I (the row is updated, not replaced).

**Validates: Requirements 2.3**

## Error Handling

| Scenario | Expected Behavior |
|----------|-------------------|
| Migration with no duplicates | Migration completes successfully, no data loss |
| Migration with duplicates | Keep highest-id entry per epoch_day, remove others |
| Upsert with invalid data | Room validation rejects, no database change |
| Query for non-existent epoch_day | Return null |

## Testing Strategy

### Property-Based Testing Library

This feature will use **Kotest** with its property-based testing module (`kotest-property`) for Kotlin. Each correctness property will be implemented as a property-based test with a minimum of 100 iterations.

### Unit Tests

Unit tests will cover:
- Migration behavior with various duplicate scenarios
- Edge cases (empty table, single entry, no duplicates)
- Query ordering verification

### Property-Based Tests

Each correctness property (1-3) will have a corresponding property-based test:
- Tests will be tagged with `**Feature: balance-log-stale-entry-fix, Property N: {property_text}**`
- Generators will produce random epochDays, leftSeconds, and rightSeconds values
- Minimum 100 iterations per property

### Test File Organization

```
app/src/test/java/com/sevengates/db/
├── BalanceLogDaoTest.kt           # Properties 1-3, unit tests
└── BalanceLogMigrationTest.kt     # Migration tests
```

### Key Test Scenarios

1. **Latest Entry Query**: Insert multiple entries for same epoch_day, verify highest id returned
2. **Upsert Insert**: Upsert to empty table, verify entry created
3. **Upsert Update**: Upsert existing entry, verify values updated and id preserved
4. **Migration Deduplication**: Create database with duplicates, run migration, verify only highest-id entries remain
