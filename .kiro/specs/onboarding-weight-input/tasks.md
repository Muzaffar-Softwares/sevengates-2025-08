# Implementation Plan

- [x] 1. Create WeightConverter utility





  - [x] 1.1 Implement WeightConverter object with kg/lbs conversion functions


    - Create `WeightConverter.kt` in `com.sevengates.domain`
    - Implement `kgToLbs(kg: Float): Float` using constant 2.20462
    - Implement `lbsToKg(lbs: Float): Float` 
    - Implement `roundToTwoDecimals(value: Float): Float`
    - _Requirements: 2.4, 2.5, 1.2, 1.4_
  - [x] 1.2 Write property test for decimal truncation


    - **Property 1: Decimal Truncation Preserves Precision**
    - **Validates: Requirements 1.2, 1.4**

  - [x] 1.3 Write property test for unit conversion round-trip

    - **Property 2: Unit Conversion Round-Trip**
    - **Validates: Requirements 2.4, 2.5**


- [x] 2. Create WeightValidator utility





  - [x] 2.1 Implement WeightValidator object with validation functions

    - Create `WeightValidator.kt` in `com.sevengates.domain`
    - Define constants MIN_WEIGHT_KG = 20f, MAX_WEIGHT_KG = 300f
    - Implement `isValid(weightKg: Float): Boolean`
    - Implement `getValidationError(weightKg: Float, unitSystem: UnitSystem): String?`
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

  - [x] 2.2 Write property test for weight range validation

    - **Property 3: Weight Range Validation**
    - **Validates: Requirements 3.1, 3.2, 3.4**

- [x] 3. Checkpoint - Ensure all tests pass







  - Ensure all tests pass, ask the user if questions arise.

- [x] 4. Update OnboardingUiState with unit preference







  - [x] 4.1 Add weightUnitSystem field to OnboardingUiState


    - Add `weightUnitSystem: UnitSystem = UnitSystem.METRIC` to OnboardingUiState
    - Update MainActivity to pass unit system changes through onboarding callbacks
    - _Requirements: 2.1, 4.1_


- [x] 5. Implement UnitToggle composable





  - [x] 5.1 Create UnitToggle segmented button component


    - Create `UnitToggle.kt` in `com.sevengates.ui.components`
    - Implement segmented button with kg/lbs options
    - Use SevenTheme styling and proper accessibility (48dp touch targets)
    - Add testTag for UI testing
    - _Requirements: 2.1, 2.2, 2.3_

- [x] 6. Enhance WeightInputCard composable






  - [x] 6.1 Update WeightInputCard to support decimal input and unit toggle


    - Add unitSystem and onUnitChanged parameters
    - Update text field to accept decimal input (digits + single decimal point)
    - Integrate UnitToggle component
    - Display converted value based on selected unit
    - Add validation error display
    - _Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 3.3_
  - [x] 6.2 Write unit tests for WeightInputCard


    - Test decimal input parsing
    - Test unit toggle interaction
    - Test validation error display
    - _Requirements: 1.1, 3.3_

- [x] 7. Persist unit preference on onboarding completion






  - [x] 7.1 Update onboarding completion to save unit preference


    - Modify completeOnboarding in MainViewModel to persist weightUnitSystem
    - Store in existing SettingsPreferences using UnitSystem
    - _Requirements: 4.1, 4.2_
  - [x] 7.2 Write property test for unit preference persistence


    - **Property 4: Unit Preference Persistence Round-Trip**
    - **Validates: Requirements 4.1**

- [x] 8. Final Checkpoint - Ensure all tests pass







  - Ensure all tests pass, ask the user if questions arise.
