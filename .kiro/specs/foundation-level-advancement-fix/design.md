# Design Document: Foundation Level Advancement Fix

## Overview

This design addresses a critical bug where Foundation level advancement is never triggered, leaving users stuck at level 1 forever. The fix involves wiring up the existing `advanceCategoryIfEligible` function to be called after each Foundation completion, and adding performance-based validation for Balance and Carries categories.

### Key Changes

1. **Wire up automatic advancement**: Call `advanceCategoryIfEligible` for all categories after `markComplete` increments `daysAtLevel`
2. **Balance validation**: Only count days where both legs meet duration targets toward advancement
3. **Carry weight logging**: Add optional weight tracking with persistence
4. **Carry validation**: Optional weight-based advancement criteria for L3

## Architecture

The fix primarily modifies `FoundationProgressService` and adds a new `CarryLogEntity` for weight persistence. The existing `BalanceLogEntity` is already in place.

```
┌─────────────────────────────────────────────────────────────────┐
│                        AppViewModel                              │
│  onFoundationComplete() → foundationProgressService.markComplete │
│  onFoundationBalanceLog() → foundationProgressService.logBalance │
│  onFoundationCarryLog() → foundationProgressService.logCarry     │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                  FoundationProgressService                       │
│  markComplete(epochDay)                                          │
│    1. Update streak                                              │
│    2. Increment daysAtLevel for non-performance categories       │
│    3. Check Balance/Carries success for the day                  │
│    4. Increment daysAtLevel for successful performance categories│
│    5. Call advanceCategoryIfEligible for ALL categories          │
│                                                                  │
│  logBalancePerformance(left, right, epochDay)                    │
│    - Persist to BalanceLogDao                                    │
│    - Check if meets target for current level                     │
│                                                                  │
│  logCarryPerformance(weightLbs, epochDay)                        │
│    - Persist to CarryLogDao                                      │
│    - Track baseline for progression                              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Room Database                               │
│  BalanceLogEntity (existing)                                     │
│  CarryLogEntity (new)                                            │
│  PreferencesRepository (existing - levels, daysAtLevel, streak)  │
└─────────────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### FoundationProgressService (Modified)

```kotlin
class FoundationProgressService(
    private val preferencesRepository: PreferencesRepository,
    private val balanceLogDao: BalanceLogDao,
    private val carryLogDao: CarryLogDao,  // NEW
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    // Existing functions (modified)
    suspend fun markComplete(epochDay: Long)
    suspend fun advanceCategoryIfEligible(category: FoundationCategory): Boolean
    suspend fun regressCategory(category: FoundationCategory)
    suspend fun logBalancePerformance(leftSeconds: Int, rightSeconds: Int, epochDay: Long)
    fun calculateStreak(completionDates: List<Long>, today: Long): Int
    
    // New functions
    suspend fun logCarryPerformance(weightLbs: Int, epochDay: Long)
    fun isBalanceSuccessful(leftSeconds: Int, rightSeconds: Int, level: Int): Boolean
    fun getBalanceTargetForLevel(level: Int): Int
    suspend fun getCarryBaselineForLevel(level: Int): Int?
    fun isCarrySuccessful(weightLbs: Int, baselineLbs: Int?, level: Int): Boolean
}
```

### CarryLogEntity (New)

```kotlin
@Entity(tableName = "carry_log")
data class CarryLogEntity(
    @PrimaryKey val epochDay: Long,
    val weightLbs: Int,
)
```

### CarryLogDao (New)

```kotlin
@Dao
interface CarryLogDao {
    @Upsert
    suspend fun upsert(entry: CarryLogEntity)
    
    @Query("SELECT * FROM carry_log WHERE epochDay = :epochDay")
    suspend fun getLogForDay(epochDay: Long): CarryLogEntity?
    
    @Query("SELECT * FROM carry_log ORDER BY epochDay DESC LIMIT :limit")
    suspend fun getRecentLogs(limit: Int = 30): List<CarryLogEntity>
    
    @Query("SELECT AVG(weightLbs) FROM carry_log WHERE epochDay >= :startDay AND epochDay <= :endDay")
    suspend fun getAverageWeight(startDay: Long, endDay: Long): Double?
}
```

## Data Models

### Balance Targets by Level

| Level | Target Duration (per leg) |
|-------|---------------------------|
| 1     | 30 seconds                |
| 2     | 30 seconds                |
| 3     | 45 seconds                |

### Carry Weight Guidance

Foundation carries are lighter than workout carries since they're done daily as part of a stability routine.

| Level | Weight Guidance | Focus |
|-------|-----------------|-------|
| L1 | 10-15% body weight total | Form, posture, daily habit |
| L2 | Same as L1 | Duration endurance (30s → 45s) |
| L3 | +20-30% from L1 | Moderate load increase |

**Example for 150 lb person:**
- L1/L2: 15-22 lbs total (two 8-11 lb dumbbells)
- L3: 18-29 lbs total (20-30% increase)

**UI Hint:** "Foundation carries use lighter weights than workout carries. Start with 10-15% of your body weight total (e.g., two 10 lb dumbbells = 20 lbs total)."

### Carry Progression Criteria

| Transition | Criteria |
|------------|----------|
| L1 → L2    | 7 completions (weight optional) |
| L2 → L3    | 7 completions AND (no weight logged OR weight >= 120% of L1 baseline) |

### Category Advancement Rules

| Category | Advancement Criteria |
|----------|---------------------|
| BREATHING | 7 completions |
| BALANCE | 7 successful completions (both legs meet target) |
| FEET_TOES | 7 completions |
| SPINE | 7 completions |
| SCAPULAR | 7 completions |
| CARRIES | 7 completions (with optional weight validation for L3) |
| HIP_HINGE | 7 completions |

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Automatic Advancement Trigger

*For any* FoundationCategory at level < 3 with daysAtLevel >= 7, calling `markComplete` SHALL advance that category to the next level.

**Validates: Requirements 1.1, 2.3**

### Property 2: Level Bounds on Advancement

*For any* FoundationCategory at level 3, calling `markComplete` (regardless of daysAtLevel) SHALL maintain level at 3.

**Validates: Requirements 1.4**

### Property 3: Days Reset on Advancement

*For any* FoundationCategory that advances, the daysAtLevel counter SHALL be reset to 0.

**Validates: Requirements 1.2**

### Property 4: Multi-Category Advancement

*For any* set of categories where multiple have daysAtLevel >= 7 and level < 3, calling `markComplete` SHALL advance all eligible categories in a single call.

**Validates: Requirements 1.3**

### Property 5: Balance Success Validation

*For any* Balance log where both leftSeconds and rightSeconds meet or exceed the level target, the day SHALL count toward Balance advancement. *For any* Balance log where either leg is below target, the day SHALL NOT count.

**Validates: Requirements 4.2, 4.3**

### Property 6: Carry Weight Input Validation

*For any* carry weight value, the system SHALL accept values in range [0, 500] and reject values outside this range.

**Validates: Requirements 5.2**

### Property 7: Carry Log Round-Trip

*For any* valid carry weight and epochDay, logging the carry then querying the log for that day SHALL return the same weight.

**Validates: Requirements 5.3**

### Property 8: Carry Fallback Advancement

*For any* Carries category with no weight logs, advancement SHALL occur after 7 completions (same as completion-only categories).

**Validates: Requirements 6.3**

### Property 9: Carry L3 Weight Validation

*For any* Carries category advancing from L2 to L3 with weight logs, the average weight at L2 SHALL be at least 120% of the L1 baseline weight.

**Validates: Requirements 6.4**

## Error Handling

### Invalid Inputs

- **Carry weight out of range**: Throw `IllegalArgumentException` with descriptive message
- **Balance duration out of range**: Already handled by existing validation (0-300 seconds)

### Missing Data

- **No Balance log for day**: Day does not count toward Balance advancement (conservative approach)
- **No Carry log for day**: Day counts toward Carries advancement (permissive approach)
- **No L1 baseline for Carries**: Skip weight validation, advance on completion count

### Edge Cases

- **Same-day completion**: If `markComplete` is called multiple times for the same day, only increment daysAtLevel once
- **Level already at max**: `advanceCategoryIfEligible` returns false, no state change
- **Level already at min**: `regressCategory` keeps level at 1, still resets daysAtLevel

## Testing Strategy

### Property-Based Testing

The design uses **Kotest** property-based testing library (already in use in the project) to verify correctness properties.

Each property-based test MUST:
1. Be annotated with a comment referencing the property: `**Feature: foundation-level-advancement-fix, Property {N}: {name}**`
2. Run a minimum of 100 iterations
3. Use generators that cover edge cases (level bounds, day counts at boundaries)

### Unit Tests

Unit tests cover:
- Specific examples demonstrating correct behavior
- Integration between components (ViewModel → Service → DAO)
- UI state updates after advancement

### Test Generators

```kotlin
// Generator for category levels (1-3)
val levelArb = Arb.int(1..3)

// Generator for daysAtLevel (0-14, covering before/at/after threshold)
val daysAtLevelArb = Arb.int(0..14)

// Generator for balance durations (0-300 seconds)
val balanceDurationArb = Arb.int(0..300)

// Generator for carry weights (0-500 lbs)
val carryWeightArb = Arb.int(0..500)

// Generator for category state maps
val categoryStateArb = Arb.map(
    Arb.enum<FoundationCategory>(),
    Arb.pair(levelArb, daysAtLevelArb)
)
```
