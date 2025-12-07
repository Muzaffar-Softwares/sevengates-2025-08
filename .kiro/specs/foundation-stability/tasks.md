# Implementation Plan

- [-] 1. Set up Foundation data persistence layer




  - [x] 1.1 Add BalanceLogEntity and BalanceLogDao to Room database

    - Create `BalanceLogEntity` with id, epochDay, leftSeconds, rightSeconds
    - Create `BalanceLogDao` with insert, getRecentLogs, getLogForDay methods
    - Add entity to AppDatabase
    - Create migration if needed
    - _Requirements: 3.3_
  - [x] 1.2 Write property test for balance log round-trip






    - **Property 6: Balance Log Round-Trip**
    - **Validates: Requirements 3.3**
  - [x] 1.3 Add Foundation progress keys to PreferencesRepository



    - Add keys for level per category (foundation_level_{category})
    - Add keys for streak count and last completed date
    - Add keys for days at current level per category
    - Create Flow for FoundationProgress
    --_Requirements: 4.2, 6.2_

  - [x] 1.4 Write property test for completion round-trip





    - **Property 7: Completion Round-Trip**
    - **Validates: Requirements 4.1**
-

- [x] 2. Checkpoint - Ensure all tests pass




  - Ensure all tests pass, ask the user if questions arise.
-

- [x] 3. Implement FoundationDrillSelector



  - [x] 3.1 Create FoundationDrillSelector object


    - Define CATEGORY_ORDER constant
    - Implement selectDrillsForDay(levelByCategory) function
    - Return 7 drills in fixed category order at user's levels
    - _Requirements: 1.1, 1.2, 1.3_
  - [x] 3.2 Write property test for drill count invariant








    - **Property 1: Drill Count Invariant**
    - **Validates: Requirements 1.1**
  - [x] 3.3 Write property test for category order



    - **Property 2: Category Order**
    - **Validates: Requirements 1.2**

  - [x] 3.4 Write property test for level-matched drills



    - **Property 3: Level-Matched Drills**
    - **Validates: Requirements 1.3**

- [x] 4. Implement FoundationProgressService





  - [x] 4.1 Create FoundationProgressService class


    - Inject PreferencesRepository, BalanceLogDao, Clock
    - Expose progressFlow: Flow<FoundationProgress>
    - _Requirements: 4.1, 5.1, 6.1_
  - [x] 4.2 Implement streak calculation logic


    - Implement calculateStreak(completionDates, today) function
    - Increment on consecutive days, reset on gaps
    - _Requirements: 5.1, 5.2_
  - [x] 4.3 Write property test for streak calculation



    - **Property 8: Streak Calculation**
    - **Validates: Requirements 5.1, 5.2**
  - [x] 4.4 Implement markComplete function


    - Record completion date to preferences
    - Update streak count
    - _Requirements: 4.1, 4.2_

  - [x] 4.5 Implement level advancement logic

    - Implement advanceCategoryIfEligible(category) function
    - Advance if consecutiveDaysAtLevel >= 7 and level < 3
    - Cap at level 3
    - _Requirements: 6.1, 6.3_
  - [x] 4.6 Write property test for level advancement with bounds



    - **Property 9: Level Advancement with Bounds**
    - **Validates: Requirements 6.1, 6.3, 6.4**
  - [x] 4.7 Implement level regression logic


    - Implement regressCategory(category) function
    - Decrease level by 1 (min 1), reset daysAtLevel to 0
    - _Requirements: 7.1, 7.2, 7.3_
  - [x] 4.8 Write property test for level regression with bounds



    - **Property 10: Level Regression with Bounds**
    - **Validates: Requirements 7.1, 7.2, 7.3**
  - [x] 4.9 Implement balance logging


    - Implement logBalancePerformance(leftSeconds, rightSeconds, epochDay)
    - Validate input range [0, 300]
    - _Requirements: 3.1, 3.2, 3.3_
  - [x] 4.10 Write property test for balance input validation



    - **Property 5: Balance Input Validation**
    - **Validates: Requirements 3.2**


- [x] 5. Checkpoint - Ensure all tests pass




  - Ensure all tests pass, ask the user if questions arise.


- [x] 6. Add Foundation copy to Copy.kt




  - [x] 6.1 Add Copy.Foundation object


    - Add title constant "THE FOUNDATION"
    - Add 7 motivational taglines list
    - Add taglineForDay(epochDay) function using modulo rotation
    - Add button labels and prompt strings
    - _Requirements: 9.1, 9.2, 9.3, 9.4_
  - [x] 6.2 Write property test for tagline rotation



    - **Property 12: Tagline Rotation**
    - **Validates: Requirements 9.2, 9.3, 9.4**

- [x] 7. Implement FoundationBlock UI composables



  - [x] 7.1 Create DrillCard composable


    - Display drill name, level badge (L1/L2/L3), prescription
    - Support expanded/collapsed state
    - Show numbered coaching cues when expanded
    - _Requirements: 2.1, 2.2, 2.3, 2.4_

  - [x] 7.2 Create DrillCuesList composable


    - Display cues as numbered list
    - Style for readability
    - _Requirements: 2.3, 2.4_
  - [x] 7.3 Create BalanceLogDialog composable


    - Input fields for left and right leg duration (0-300 seconds)
    - Validation feedback
    - Save and cancel buttons
    - _Requirements: 3.1, 3.2_


  - [x] 7.4 Create FoundationBlock composable


    - Header with title and rotating tagline
    - Streak display
    - List of 7 DrillCards
    - Complete Foundation button
    - Handle drill expansion (one at a time)
    - Trigger BalanceLogDialog after Balance drill
    - _Requirements: 1.1, 4.1, 5.3, 9.1, 9.2_
  - [x] 7.5 Write unit tests for FoundationBlock UI states



    - Test completed vs incomplete states
    - Test drill expansion behavior
    - Test streak display
    - _Requirements: 4.3, 5.3_


- [x] 8. Integrate Foundation into Today screen





  - [x] 8.1 Add FoundationBlock to TodayScreen

    - Wire up FoundationProgressService
    - Wire up FoundationDrillSelector
    - Handle completion callback
    - _Requirements: 1.1, 4.1_

  - [x] 8.2 Write integration test for Today screen Foundation display


    - Verify 7 drills displayed
    - Verify completion flow
    - _Requirements: 1.1, 4.1_

- [x] 9. Integrate Foundation into session flow







  - [x] 9.1 Add FoundationBlock to session screen
    - Display Foundation block before other session content
    - Use same drill selection as Today screen
    - _Requirements: 8.1, 8.2_
  - [x] 9.2 Write property test for session drill consistency



    - **Property 11: Session Drill Consistency**
    - **Validates: Requirements 8.2**


- [x] 10. Final Checkpoint - Ensure all tests pass




  - Ensure all tests pass, ask the user if questions arise.
