# Requirements Document

## Introduction

This spec addresses a bug where Foundation level advancement is never triggered despite the `advanceCategoryIfEligible` function being implemented. Currently, `markComplete` only updates the streak and increments `foundationDaysAtLevel`, but never calls the advancement logic. This means users are stuck at level 1 forever, breaking the per-category progression system described in Requirement 6.1 of the foundation-stability spec.

Additionally, this spec adds performance-based validation for Balance and Carries categories, where advancement requires meeting level-specific targets (not just completion count). Other categories advance based on completion count alone since they focus on habit-building and motor pattern development.

## Glossary

- **FoundationProgressService**: Service managing Foundation progress including streak, level advancement, and regression
- **markComplete**: Function called when user completes the Foundation block for a day
- **advanceCategoryIfEligible**: Function that checks if a category should advance (7+ days at level, level < 3) and advances it
- **regressCategory**: Function that decreases a category's level by 1 (minimum 1)
- **FoundationCategory**: One of seven movement categories (BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE)
- **daysAtLevel**: Counter tracking consecutive days completed at the current level for each category
- **Balance Target**: Duration threshold for Balance drill success (L1: 30s, L2: 30s, L3: 45s per leg)
- **Carry Weight**: Total weight carried during Farmer's Carry drill, used for progression tracking

## Requirements

### Requirement 1

**User Story:** As a user, I want my Foundation categories to automatically advance after 7 consecutive completions, so that I progress through harder drills over time.

#### Acceptance Criteria

1. WHEN the user completes Foundation and a category has 7 or more consecutive days at its current level THEN the System SHALL automatically advance that category to the next level
2. WHEN a category advances THEN the System SHALL reset that category's daysAtLevel counter to 0
3. WHEN multiple categories are eligible for advancement THEN the System SHALL advance all eligible categories in a single completion event
4. WHEN a category is already at level 3 THEN the System SHALL maintain level 3 without further advancement

### Requirement 2

**User Story:** As a user, I want level advancement to happen after the daysAtLevel counter is incremented, so that the 7th completion triggers advancement.

#### Acceptance Criteria

1. WHEN markComplete is called THEN the System SHALL first increment daysAtLevel for all categories
2. WHEN daysAtLevel has been incremented THEN the System SHALL check each category for advancement eligibility
3. WHEN checking advancement eligibility THEN the System SHALL use the newly incremented daysAtLevel value

### Requirement 3

**User Story:** As a user, I want to manually regress a category level, so that I can adjust if a level feels too difficult.

#### Acceptance Criteria

1. WHEN the user requests to regress a category THEN the System SHALL expose a way to trigger regressCategory
2. WHEN regressCategory is called THEN the System SHALL decrease that category's level by 1 (minimum level 1)
3. WHEN regressCategory is called THEN the System SHALL reset that category's daysAtLevel counter to 0

### Requirement 4

**User Story:** As a user, I want my Balance category advancement to require meeting duration targets, so that I only progress when I've actually improved my balance.

#### Acceptance Criteria

1. WHEN the user logs Balance performance THEN the System SHALL compare the logged duration against the level-specific target (L1/L2: 30s, L3: 45s per leg)
2. WHEN the logged duration for both legs meets or exceeds the target THEN the System SHALL count that day as a successful completion for Balance advancement
3. WHEN the logged duration for either leg is below the target THEN the System SHALL NOT count that day toward Balance advancement (daysAtLevel does not increment for Balance)
4. WHEN Balance has 7 successful completions at the current level THEN the System SHALL advance Balance to the next level

### Requirement 5

**User Story:** As a user, I want to log my carry weight, so that I can track my grip strength progress over time.

#### Acceptance Criteria

1. WHEN the user completes a Carries drill THEN the System SHALL optionally prompt for total weight carried (in pounds or kilograms)
2. WHEN the user enters carry weight THEN the System SHALL accept values from 0 to 500 pounds (or equivalent in kg)
3. WHEN recording carry performance THEN the System SHALL persist the weight and date to local storage immediately
4. WHEN displaying carry history THEN the System SHALL show weight trends over time

### Requirement 6

**User Story:** As a user, I want my Carries category advancement to consider logged weight, so that I progress when I'm actually carrying heavier loads.

#### Acceptance Criteria

1. WHEN the user logs carry weight THEN the System SHALL compare the logged weight against the previous level's baseline (if available)
2. WHEN the user has logged carry weight for 7 days at the current level THEN the System SHALL check if the average weight meets progression criteria
3. WHEN the user has NOT logged carry weight THEN the System SHALL advance Carries based on completion count alone (7 days)
4. WHEN advancing from L2 to L3 THEN the System SHALL verify the user has increased weight by at least 20% from their L1 baseline (if logged)
