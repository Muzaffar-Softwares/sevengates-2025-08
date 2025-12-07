# Implementation Plan

- [x] 1. Add CarryLog persistence layer






  - [x] 1.1 Create CarryLogEntity and CarryLogDao

    - Create `CarryLogEntity` with epochDay (PK), weightLbs
    - Create `CarryLogDao` with upsert, getLogForDay, getRecentLogs, getAverageWeight
    - Add entity to AppDatabase
    - Create migration (version bump)
    - _Requirements: 5.3_

  - [x] 1.2 Write property test for carry log round-trip

    - **Property 7: Carry Log Round-Trip**
    - **Validates: Requirements 5.3**


- [x] 2. Add carry weight validation to FoundationProgressService





  - [x] 2.1 Add logCarryPerformance function

    - Inject CarryLogDao into FoundationProgressService
    - Implement logCarryPerformance(weightLbs, epochDay)
    - Validate input range [0, 500]
    - _Requirements: 5.2, 5.3_

  - [x] 2.2 Write property test for carry weight input validation

    - **Property 6: Carry Weight Input Validation**
    - **Validates: Requirements 5.2**


- [x] 3. Add Balance success validation



  - [x] 3.1 Implement Balance target checking


    - Add getBalanceTargetForLevel(level) function returning 30 for L1/L2, 45 for L3
    - Add isBalanceSuccessful(leftSeconds, rightSeconds, level) function
    - _Requirements: 4.1, 4.2, 4.3_

  - [x] 3.2 Write property test for Balance success validation


    - **Property 5: Balance Success Validation**
    - **Validates: Requirements 4.2, 4.3**


- [x] 4. Checkpoint - Ensure all tests pass




  - Ensure all tests pass, ask the user if questions arise.

- [x] 5. Wire up automatic level advancement in markComplete





  - [x] 5.1 Modify markComplete to call advanceCategoryIfEligible


    - After incrementing daysAtLevel, call advanceCategoryIfEligible for each category
    - For Balance: only increment daysAtLevel if today's balance log meets target
    - For Carries: check weight validation for L2→L3 advancement
    - Handle same-day completion (don't double-increment)
    - _Requirements: 1.1, 2.1, 2.2, 2.3_
  - [x] 5.2 Write property test for automatic advancement trigger


    - **Property 1: Automatic Advancement Trigger**
    - **Validates: Requirements 1.1, 2.3**
  - [x] 5.3 Write property test for level bounds on advancement

    - **Property 2: Level Bounds on Advancement**
    - **Validates: Requirements 1.4**
  - [x] 5.4 Write property test for days reset on advancement

    - **Property 3: Days Reset on Advancement**
    - **Validates: Requirements 1.2**
  - [x] 5.5 Write property test for multi-category advancement

    - **Property 4: Multi-Category Advancement**
    - **Validates: Requirements 1.3**

- [x] 6. Add Carry-specific advancement logic







  - [x] 6.1 Implement Carry baseline and validation functions


    - Add getCarryBaselineForLevel(level) to get average weight from logs at that level
    - Add isCarrySuccessful(weightLbs, baselineLbs, level) for L3 validation
    - Implement fallback to completion-only if no weight logs
    - _Requirements: 6.1, 6.2, 6.3, 6.4_

  - [x] 6.2 Write property test for carry fallback advancement

    - **Property 8: Carry Fallback Advancement**
    - **Validates: Requirements 6.3**

  - [x] 6.3 Write property test for carry L3 weight validation
    - **Property 9: Carry L3 Weight Validation**
    - **Validates: Requirements 6.4**

- [x] 7. Checkpoint - Ensure all tests pass







  - Ensure all tests pass, ask the user if questions arise.

- [x] 8. Add CarryLogDialog UI composable






  - [x] 8.1 Create CarryLogDialog composable






    - Input field for total weight (0-500 lbs)
    - Show guidance hint: "Foundation carries use lighter weights than workout carries. Start with 10-15% of your body weight total."
    - Validation feedback for out-of-range values
    - Save and cancel buttons
    - _Requirements: 5.1, 5.2_


  - [x] 8.2 Write unit tests for CarryLogDialog





    - Test input validation
    - Test save/cancel callbacks
    - _Requirements: 5.1, 5.2_


- [x] 9. Integrate CarryLogDialog into FoundationBlock







  - [x] 9.1 Wire up CarryLogDialog in FoundationBlock

    - Trigger CarryLogDialog after Carries drill (similar to BalanceLogDialog)
    - Add onCarryLog callback to FoundationBlock
    - Wire through to AppViewModel.onFoundationCarryLog
    - _Requirements: 5.1_


  - [ ] 9.2 Add onFoundationCarryLog to AppViewModel
    - Call foundationProgressService.logCarryPerformance
    - _Requirements: 5.3_



- [x] 10. Expose regressCategory in UI





  - [x] 10.1 Add regression UI to drill card or settings
    - Add "Regress Level" option accessible from drill card long-press or settings
    - Wire to AppViewModel.onFoundationRegress(category)

    - _Requirements: 3.1_
  - [x] 10.2 Add onFoundationRegress to AppViewModel


    - Call foundationProgressService.regressCategory
    - Refresh UI state
    - _Requirements: 3.2, 3.3_


- [x] 11. Final Checkpoint - Ensure all tests pass






  - Ensure all tests pass, ask the user if questions arise.
