# Requirements Document

## Introduction

The Foundation feature provides a daily stability routine (~7-10 minutes, 7x/week) labeled "The Foundation" that serves as the base layer supporting all training. Based on Peter Attia's "Gospel of Stability" from Outlive Chapter 13, it covers seven movement categories (Breathing, Balance, Feet/Toes, Spine, Scapular, Carries, Hip-Hinge) with category-specific progression models. Each category progresses independently through three levels based on natural training adaptations (position complexity, duration, sensory challenge, motor control, load, eccentric control).

## Glossary

- **Foundation**: The daily stability routine block that appears in every session
- **FoundationCategory**: One of seven movement categories (BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE)
- **FoundationDrill**: A specific exercise within a category at a given level (1-3)
- **FoundationProgress**: User's current level per category and consecutive completion streak
- **ProgressionType**: The adaptation model for a category (POSITION, DURATION, SENSORY, CONTROL, LOAD, ECCENTRIC)
- **Streak**: Count of consecutive days the user completed the Foundation block
- **Daily Prescription**: The set of 7 drills (one from each category) selected for a given day

## Requirements

### Requirement 1

**User Story:** As a user, I want to see my daily Foundation drills, so that I can complete my stability routine each day.

#### Acceptance Criteria

1. WHEN the user views the Today screen THEN the System SHALL display a Foundation block containing exactly 7 drills (one per category)
2. WHEN displaying the Foundation block THEN the System SHALL include drills in the following order: BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE
3. WHEN displaying the Foundation block THEN the System SHALL show the drill at the user's current level for each category

### Requirement 2

**User Story:** As a user, I want to see detailed step-by-step instructions for each drill, so that I can perform each exercise correctly and safely.

#### Acceptance Criteria

1. WHEN displaying a drill THEN the System SHALL show the drill name, level indicator, and prescription (e.g., "30s each side", "5 breath cycles")
2. WHEN the user taps a drill THEN the System SHALL expand to display the step-by-step coaching cues for that drill
3. WHEN displaying coaching cues THEN the System SHALL present them as a numbered list in execution order
4. WHEN displaying coaching cues THEN the System SHALL include body positioning, movement execution, and breathing guidance where applicable

### Requirement 3

**User Story:** As a user, I want to log my balance drill performance, so that I can track my stability progress over time.

#### Acceptance Criteria

1. WHEN the user completes a Balance drill THEN the System SHALL prompt for duration held (in seconds) for each leg (left and right)
2. WHEN the user enters balance duration THEN the System SHALL accept values from 0 seconds to 5 minutes per leg
3. WHEN recording balance performance THEN the System SHALL persist the left leg duration, right leg duration, and date to local storage immediately
4. WHEN displaying balance history THEN the System SHALL show duration trends per leg over time

### Requirement 4

**User Story:** As a user, I want to mark the Foundation block complete, so that my progress is tracked.

#### Acceptance Criteria

1. WHEN the user taps "Complete Foundation" THEN the System SHALL record the completion with the current date
2. WHEN recording completion THEN the System SHALL persist the completion date to local storage immediately
3. WHEN the Foundation is completed THEN the System SHALL update the UI to show completed state

### Requirement 5

**User Story:** As a user, I want my Foundation streak tracked, so that I can see my consistency.

#### Acceptance Criteria

1. WHEN the user completes Foundation on consecutive days THEN the System SHALL increment the streak count by 1
2. WHEN the user misses a day (no completion recorded for the previous calendar day) THEN the System SHALL reset the streak count to 0
3. WHEN displaying the Foundation block THEN the System SHALL show the current streak count

### Requirement 6

**User Story:** As a user, I want to progress through drill levels, so that I can build stability over time.

#### Acceptance Criteria

1. WHEN the user completes Foundation for 7 consecutive days at a given level for a category THEN the System SHALL advance that category to the next level (max level 3)
2. WHEN advancing a category level THEN the System SHALL persist the new level to local storage immediately
3. WHEN a category is already at level 3 THEN the System SHALL maintain level 3 without further advancement
4. WHEN displaying a drill THEN the System SHALL show the drill corresponding to the user's current level for that category

### Requirement 7

**User Story:** As a user, I want to regress a category level, so that I can adjust if a level feels too difficult.

#### Acceptance Criteria

1. WHEN the user requests to regress a category THEN the System SHALL decrease that category's level by 1 (minimum level 1)
2. WHEN regressing a category THEN the System SHALL reset the streak count for that category's advancement tracking to 0
3. WHEN a category is already at level 1 THEN the System SHALL maintain level 1 without further regression

### Requirement 8

**User Story:** As a user, I want the Foundation block to appear in my session flow, so that I complete it as part of my training.

#### Acceptance Criteria

1. WHEN the user starts a session THEN the System SHALL display the Foundation block before other session content
2. WHEN the Foundation block is displayed in session THEN the System SHALL use the same drill selection as the Today screen for that day

### Requirement 9

**User Story:** As a user, I want to see motivational copy, so that I understand the value of the Foundation routine.

#### Acceptance Criteria

1. WHEN displaying the Foundation block header THEN the System SHALL show the title "THE FOUNDATION"
2. WHEN displaying the Foundation block THEN the System SHALL show a tagline selected from a pool of motivational quotes
3. WHEN selecting a tagline THEN the System SHALL rotate through the available quotes based on the day of the week
4. WHEN the pool of taglines is exhausted THEN the System SHALL cycle back to the beginning of the pool
