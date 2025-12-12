# Implementation Plan

- [x] 1. Remove perceivedExertion from data models





  - [x] 1.1 Remove perceivedExertion field from Session entity


    - Remove the `perceivedExertion: Int` field from `Session.kt`
    - _Requirements: 2.4_

  - [x] 1.2 Remove perceivedExertion field from SessionLogDraft

    - Remove the `perceivedExertion: Int` field from `SessionLogDraft` in `AppUiModels.kt`
    - _Requirements: 2.4_

  - [x] 1.3 Update Room database schema

    - Increment database version in `AppDatabase.kt`
    - Add destructive migration fallback
    - Run `./gradlew assembleDebug` to export new schema
    - _Requirements: 2.5_

- [x] 2. Remove RPE UI components and callbacks







  - [x] 2.1 Remove RpeCard from LogSessionScreen


    - Remove the `RpeCard` composable function
    - Remove the `RpeCard` call from the screen layout
    - Remove `onRpeChange` parameter from `LogSessionScreen` composable
    - _Requirements: 2.1, 2.2, 1.1_
  - [x] 2.2 Remove SessionLoggerRpeCard from SessionLoggerScreen


    - Remove the `SessionLoggerRpeCard` composable function
    - Remove the `SessionLoggerRpeCard` call from the screen layout
    - Remove `onRpeChange` parameter if present
    - _Requirements: 2.1, 2.2, 1.1_
  - [x] 2.3 Remove updateSessionRpe from AppViewModel


    - Remove the `updateSessionRpe(newRpe: Int)` function
    - _Requirements: 2.3_
  - [x] 2.4 Remove RPE callback wiring from MainActivity


    - Remove `onUpdateRpe` callback from `LogSessionScreen` call
    - _Requirements: 2.2_


- [x] 3. Update tests







  - [x] 3.1 Update AppViewModelTest

    - Remove tests for `updateSessionRpe`
    - Update any test code that constructs `SessionLogDraft` with `perceivedExertion`
    - _Requirements: 1.2_

  - [x] 3.2 Update SessionLoggerTest

    - Remove assertions for `SessionLogger-RPECard` test tag
    - Remove assertions for "Session RPE" text
    - _Requirements: 1.1_

  - [x] 3.3 Update any other tests referencing perceivedExertion

    - Search for and fix any remaining test references
    - _Requirements: 1.2_

- [x] 4. Final verification





  - Ensure all tests pass, ask the user if questions arise.
