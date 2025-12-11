# Requirements Document

## Introduction

This feature enhances the weight input during onboarding to support decimal precision (two decimal places) and unit selection between kilograms (kg) and pounds (lbs). The current implementation only accepts integer values in kilograms. This enhancement improves accuracy for users who track their weight precisely and accommodates users in regions where pounds are the standard unit.

## Glossary

- **Weight_Input_Component**: The UI component in the onboarding flow that captures the user's body weight
- **Unit_System**: The measurement system preference (metric or imperial) that determines how weight is displayed and stored
- **Weight_Value**: A numeric value representing body weight, stored internally in kilograms with two decimal places precision
- **Unit_Toggle**: A UI control allowing users to switch between kg and lbs display units

## Requirements

### Requirement 1

**User Story:** As a user, I want to enter my weight with two decimal places precision, so that I can provide an accurate body weight measurement.

#### Acceptance Criteria

1. WHEN a user enters a weight value THEN the Weight_Input_Component SHALL accept numeric input with up to two decimal places
2. WHEN a user enters more than two decimal places THEN the Weight_Input_Component SHALL truncate the value to two decimal places
3. WHEN a user enters a weight value THEN the Weight_Input_Component SHALL display the value with up to two decimal places precision
4. WHEN a weight value is stored THEN the system SHALL persist the value in kilograms with two decimal places precision

### Requirement 2

**User Story:** As a user, I want to choose between kilograms and pounds for weight entry, so that I can use my preferred unit of measurement.

#### Acceptance Criteria

1. WHEN the Weight_Input_Component is displayed THEN the system SHALL show a Unit_Toggle with kg and lbs options
2. WHEN a user selects kg THEN the Weight_Input_Component SHALL display and accept input in kilograms
3. WHEN a user selects lbs THEN the Weight_Input_Component SHALL display and accept input in pounds
4. WHEN a user enters weight in lbs THEN the system SHALL convert and store the value in kilograms internally
5. WHEN a user switches units after entering a value THEN the system SHALL convert and display the equivalent value in the new unit

### Requirement 3

**User Story:** As a user, I want the weight input to validate my entry, so that I can only submit reasonable weight values.

#### Acceptance Criteria

1. WHEN a user enters a weight below 20 kg (45 lbs) THEN the Weight_Input_Component SHALL indicate the value is outside the valid range
2. WHEN a user enters a weight above 300 kg (661 lbs) THEN the Weight_Input_Component SHALL indicate the value is outside the valid range
3. WHEN a user attempts to continue with an invalid weight THEN the system SHALL prevent progression and display a validation message
4. WHEN a user enters a valid weight THEN the system SHALL enable the continue action
5. WHEN displaying imperial validation messages THEN the system SHALL use ceiling-rounded minimum (45 lbs) and floor-rounded maximum (661 lbs) thresholds to ensure displayed limits match the actual kg-based validation

### Requirement 4

**User Story:** As a user, I want my unit preference to be remembered, so that I see weights in my preferred unit throughout the app.

#### Acceptance Criteria

1. WHEN a user selects a unit preference during onboarding THEN the system SHALL persist the Unit_System preference
2. WHEN the user completes onboarding THEN the system SHALL apply the selected Unit_System to all weight displays in the app
