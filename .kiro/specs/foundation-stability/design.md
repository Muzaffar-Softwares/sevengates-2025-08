# Design Document: Foundation Stability

## Overview

The Foundation feature implements a daily stability routine (3-5 minutes) that serves as the base layer for all training. It provides:

1. **Daily Drill Selection**: 7 drills per day (one from each category)
2. **Category-Specific Progression**: 7 categories × 3 levels with independent advancement
3. **Balance Performance Logging**: Track duration per leg over time
4. **Streak Tracking**: Consecutive day completion tracking
5. **Motivational Copy**: Rotating inspirational taglines

The feature integrates with the existing `FoundationDrill.kt` data models and extends `PreferencesRepository` for persistence.

## Architecture

```mermaid
graph TB
    subgraph UI Layer
        FB[FoundationBlock Composable]
        BD[BalanceDialog Composable]
        TS[TodayScreen]
        SS[SessionScreen]
    end
    
    subgraph Domain Layer
        FPS[FoundationProgressService]
        FDS[FoundationDrillSelector]
    end
    
    subgraph Data Layer
        PR[PreferencesRepository]
        BLD[BalanceLogDao]
        DB[(Room Database)]
    end
    
    TS --> FB
    SS --> FB
    FB --> BD
    FB --> FPS
    FB --> FDS
    FPS --> PR
    FPS --> BLD
    BLD --> DB
    FDS --> FDL[FoundationDrillLibrary]
```

## Components and Interfaces

### 1. FoundationProgressService

Manages progression logic, streak calculation, and level advancement.

```kotlin
class FoundationProgressService(
    private val preferencesRepository: PreferencesRepository,
    private val balanceLogDao: BalanceLogDao,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    val progressFlow: Flow<FoundationProgress>
    
    suspend fun markComplete(epochDay: Long)
    suspend fun advanceCategoryIfEligible(category: FoundationCategory): Boolean
    suspend fun regressCategory(category: FoundationCategory)
    suspend fun logBalancePerformance(leftSeconds: Int, rightSeconds: Int, epochDay: Long)
    fun calculateStreak(completionDates: List<Long>, today: Long): Int
    fun shouldAdvance(consecutiveDaysAtLevel: Int): Boolean
}
```

### 2. FoundationDrillSelector

Selects all 7 daily drills based on user's current level per category.

```kotlin
object FoundationDrillSelector {
    private val CATEGORY_ORDER = listOf(
        FoundationCategory.BREATHING,
        FoundationCategory.BALANCE,
        FoundationCategory.FEET_TOES,
        FoundationCategory.SPINE,
        FoundationCategory.SCAPULAR,
        FoundationCategory.CARRIES,
        FoundationCategory.HIP_HINGE,
    )
    
    fun selectDrillsForDay(
        levelByCategory: Map<FoundationCategory, Int>,
    ): List<FoundationDrill>
}
```

### 3. BalanceLogEntity (Room)

Persists balance performance data.

```kotlin
@Entity(tableName = "balance_log")
data class BalanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "left_seconds") val leftSeconds: Int,
    @ColumnInfo(name = "right_seconds") val rightSeconds: Int,
)

@Dao
interface BalanceLogDao {
    @Insert
    suspend fun insert(entry: BalanceLogEntity)
    
    @Query("SELECT * FROM balance_log ORDER BY epoch_day DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 30): Flow<List<BalanceLogEntity>>
    
    @Query("SELECT * FROM balance_log WHERE epoch_day = :epochDay LIMIT 1")
    suspend fun getLogForDay(epochDay: Long): BalanceLogEntity?
}
```

### 4. FoundationBlock Composable

The main UI component displaying the Foundation routine with expandable drill instructions.

```kotlin
@Composable
fun FoundationBlock(
    drills: List<FoundationDrill>,
    progress: FoundationProgress,
    tagline: String,
    isCompleted: Boolean,
    expandedDrillId: String?,
    onDrillClick: (FoundationDrill) -> Unit,
    onComplete: () -> Unit,
    onBalanceLog: (leftSeconds: Int, rightSeconds: Int) -> Unit,
    modifier: Modifier = Modifier,
)

@Composable
fun DrillCard(
    drill: FoundationDrill,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
)

@Composable
fun DrillCuesList(
    cues: List<String>,
    modifier: Modifier = Modifier,
)
```

**Drill Card Behavior:**
- Collapsed: Shows drill name, level badge (L1/L2/L3), and prescription
- Expanded: Shows all of the above plus numbered step-by-step coaching cues
- Tapping toggles expanded/collapsed state
- Only one drill can be expanded at a time

### 5. Copy Extensions

Motivational taglines in `Copy.kt`.

```kotlin
object Copy {
    object Foundation {
        const val title = "THE FOUNDATION"
        val taglines = listOf(
            "The deeper the foundation, the loftier the building",
            "Stability is the platform from which power is launched",
            "Master the basics, and the advanced becomes possible",
            "Every great structure begins with a solid foundation",
            "Small daily improvements lead to stunning results",
            "The body achieves what the mind believes",
            "Consistency beats intensity over time",
        )
        fun taglineForDay(epochDay: Long): String = 
            taglines[(epochDay % taglines.size).toInt()]
        
        const val completeButton = "Complete Foundation"
        const val streakLabel = "day streak"
        const val balancePromptTitle = "Log Balance Performance"
        const val balanceLeftLabel = "Left leg (seconds)"
        const val balanceRightLabel = "Right leg (seconds)"
    }
}
```

## Data Models

### Existing Models (in FoundationDrill.kt)

| Model | Fields | Notes |
|-------|--------|-------|
| FoundationCategory | enum: BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE | Already exists |
| ProgressionType | enum: POSITION, DURATION, SENSORY, CONTROL, LOAD, ECCENTRIC | Already exists |
| FoundationDrill | id, category, level, name, prescription, progressionType, cues | Already exists |
| FoundationProgress | levelByCategory, streakDays, lastCompletedDate | Already exists |

### New Models

| Model | Fields | Notes |
|-------|--------|-------|
| BalanceLogEntity | id, epochDay, leftSeconds, rightSeconds | Room entity for balance tracking |
| FoundationCompletionEntity | id, epochDay | Room entity for completion history |

### PreferencesRepository Extensions

| Key | Type | Purpose |
|-----|------|---------|
| foundation_level_{category} | Int | Level (1-3) per category |
| foundation_streak | Int | Current consecutive day streak |
| foundation_last_completed | Long | Last completion epochDay |
| foundation_days_at_level_{category} | Int | Days at current level per category |

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*



### Property 1: Drill Count Invariant

*For any* valid levelByCategory map, the `selectDrillsForDay` function SHALL return exactly 7 drills (one per category).

**Validates: Requirements 1.1**

### Property 2: Category Order

*For any* valid levelByCategory map, the drills returned by `selectDrillsForDay` SHALL be in the order: BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE.

**Validates: Requirements 1.2**

### Property 3: Level-Matched Drills

*For any* valid levelByCategory map, each drill returned by `selectDrillsForDay` SHALL have a level matching the corresponding category's level in the input map.

**Validates: Requirements 1.3**

### Property 5: Balance Input Validation

*For any* integer value in the range [0, 300], the balance duration input SHALL be accepted. *For any* integer value outside this range, the input SHALL be rejected.

**Validates: Requirements 3.2**

### Property 6: Balance Log Round-Trip

*For any* valid BalanceLogEntity with leftSeconds in [0, 300], rightSeconds in [0, 300], and a valid epochDay, inserting then querying by epochDay SHALL return an entity with identical leftSeconds, rightSeconds, and epochDay values.

**Validates: Requirements 3.3**

### Property 7: Completion Round-Trip

*For any* valid epochDay, calling `markComplete(epochDay)` then querying the last completed date SHALL return that same epochDay.

**Validates: Requirements 4.1**

### Property 8: Streak Calculation

*For any* list of epochDays representing completion dates and a "today" epochDay:
- If the list contains N consecutive days ending at (today - 1) or today, the streak SHALL equal N
- If there is a gap (missing day) in the sequence, the streak SHALL reset to count only consecutive days from the most recent completion

**Validates: Requirements 5.1, 5.2**

### Property 9: Level Advancement with Bounds

*For any* FoundationCategory and current level:
- If level < 3 and consecutiveDaysAtLevel >= 7, `advanceCategoryIfEligible` SHALL increase level by 1
- If level == 3, `advanceCategoryIfEligible` SHALL maintain level at 3
- The drill returned for a category SHALL always match the user's current level for that category

**Validates: Requirements 6.1, 6.3, 6.4**

### Property 10: Level Regression with Bounds

*For any* FoundationCategory and current level:
- If level > 1, `regressCategory` SHALL decrease level by 1 and reset daysAtLevel to 0
- If level == 1, `regressCategory` SHALL maintain level at 1

**Validates: Requirements 7.1, 7.2, 7.3**

### Property 11: Session Drill Consistency

*For any* epochDay, the drills displayed in the session Foundation block SHALL be identical to the drills displayed on the Today screen for that same epochDay.

**Validates: Requirements 8.2**

### Property 12: Tagline Rotation

*For any* epochDay, `taglineForDay(epochDay)` SHALL return `taglines[epochDay % taglines.size]`, ensuring deterministic rotation through the pool.

**Validates: Requirements 9.2, 9.3, 9.4**

## Error Handling

| Scenario | Expected Behavior |
|----------|-------------------|
| Invalid balance duration (negative or > 300) | Reject input, show validation error |
| Database write failure | Retry once, then show error toast |
| Missing level for category | Default to level 1 |
| Corrupted streak data | Reset streak to 0 |
| Clock skew (future date) | Clamp to current system date |

## Testing Strategy

### Property-Based Testing Library

This feature will use **Kotest** with its property-based testing module (`kotest-property`) for Kotlin. Each correctness property will be implemented as a property-based test with a minimum of 100 iterations.

### Unit Tests

Unit tests will cover:
- Specific edge cases (level boundaries, streak reset scenarios)
- Integration points between FoundationProgressService and repositories
- UI state transitions in FoundationBlock

### Property-Based Tests

Each correctness property (1-12) will have a corresponding property-based test:
- Tests will be tagged with `**Feature: foundation-stability, Property N: {property_text}**`
- Generators will produce random epochDays, level maps, and completion sequences
- Minimum 100 iterations per property

### Test File Organization

```
app/src/test/java/com/sevengates/foundation/
├── FoundationDrillSelectorTest.kt      # Properties 1-4
├── FoundationProgressServiceTest.kt    # Properties 5-10
├── FoundationTaglineTest.kt            # Property 12
└── FoundationBlockTest.kt              # Property 11, UI tests
```

### Key Test Scenarios

1. **Drill Selection**: Verify 7 drills, correct category order, level-matched drills
2. **Streak Logic**: Consecutive days increment, gaps reset, boundary conditions
3. **Level Progression**: 7-day advancement, level 3 cap, regression with reset
4. **Balance Logging**: Input validation, persistence round-trip
5. **Tagline Rotation**: Deterministic selection, cycling behavior
