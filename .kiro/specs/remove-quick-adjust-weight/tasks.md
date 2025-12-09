# Implementation Plan

- [x] 1. Remove WeightQuickAdjustRow composable and clean up LogSessionSetComponents





  - [x] 1.1 Remove the `WeightQuickAdjustRow` private composable function from `LogSessionSetComponents.kt`


    - Delete the entire `WeightQuickAdjustRow` function (lines ~171-191)
    - _Requirements: 2.1_
  - [x] 1.2 Remove `onWeightDelta` parameter from `SetControlRows` and delete its invocation


    - Remove `onWeightDelta: (String, Float) -> Unit` parameter
    - Remove the `WeightQuickAdjustRow(setId = set.id, onWeightDelta = onWeightDelta)` call
    - _Requirements: 2.2_
  - [x] 1.3 Remove `onWeightDelta` parameter from `SetEditorCard` composable


    - Remove parameter and its pass-through to `SetControlRows`
    - _Requirements: 2.2_
  - [x] 1.4 Remove `onWeightDelta` parameter from `ExerciseSetList` composable


    - Remove parameter and its pass-through to `SetEditorCard`
    - _Requirements: 2.2_


- [x] 2. Clean up MainActivity composable hierarchy


  - [x] 2.1 Remove `onWeightQuickAdjust` from `ExerciseCardContent` composable


    - Remove parameter and its pass-through to `ExerciseSetList`
    - _Requirements: 2.2_

  - [x] 2.2 Remove `onWeightQuickAdjust` from `ExerciseCard` composable
    - Remove parameter and its pass-through to `ExerciseCardContent`
    - _Requirements: 2.2_

  - [x] 2.3 Remove `onWeightQuickAdjust` from `LogSessionContent` composable

    - Remove parameter and its pass-through to `ExerciseCard`
    - Remove the lambda `{ id, delta -> viewModel.adjustSetWeight(id, delta) }` from the call site
    - _Requirements: 2.2_


- [x] 3. Remove ViewModel function





  - [x] 3.1 Remove `adjustSetWeight` function from `AppViewModel.kt`

    - Delete the entire `adjustSetWeight` function
    - _Requirements: 2.3_

- [x] 4. Update test files





  - [x] 4.1 Update `LogSessionScreenTest.kt` to remove `onWeightDelta` parameter references


    - Remove `onWeightDelta = { _, _ -> }` from all test composable invocations
    - _Requirements: 2.4_

  - [x] 4.2 Update `LogSessionScreenPaparazziTest.kt` to remove `onWeightDelta` parameter references

    - Remove `onWeightDelta = { _, _ -> }` from all test composable invocations
    - _Requirements: 2.4_


- [x] 5. Final verification





  - [x] 5.1 Run `./gradlew check` to verify all code compiles and tests pass

    - Ensure all tests pass, ask the user if questions arise.
    - _Requirements: 1.1, 1.2, 1.3_
