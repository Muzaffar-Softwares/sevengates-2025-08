# Requirements Document

## Introduction

This specification addresses targeted UX improvements for the SevenGates application based on a comprehensive audit of the current implementation. While the Seven Design System is established and many components follow best practices, there are specific areas where consistency, persona-awareness, and contextual guidance can be enhanced. This spec focuses on closing identified gaps in the daily workflow, improving feedback loops, and ensuring the longevity value proposition is reinforced throughout the user journey.

## Glossary

- **SevenGates System**: The longevity-first training application that plans, gates, and tracks seven training domains
- **Gate Engine**: The readiness calculation system that determines training adjustments based on ACWR, sleep, and recovery signals
- **Readiness State**: A tri-state indicator (Green/Yellow/Red) representing user capacity for training
- **Movement Snack**: A 30-minute activity prompt encouraging non-exercise movement
- **Plyo Budget**: Weekly contact volume cap for plyometric exercises to prevent tendon overload
- **ACWR**: Acute-to-Chronic Workload Ratio used for injury risk assessment
- **Seven Design System**: The custom component library including SevenButton, SevenCard, and associated styling
- **Persona Overlay**: User classification (Performance Seeker, Active Older Adult, Longevity Enthusiast) that tailors copy and defaults
- **QuickLook Mode**: Condensed session summary emphasizing time-to-benefit
- **Coach Note**: Contextual guidance message generated based on user behavior and readiness patterns
- **WeekScorecard**: Weekly progress summary showing compliance, readiness trends, and gate-specific achievements

## Requirements

### Requirement 1: Onboarding Value Proposition

**User Story:** As a first-time user, I want to understand what SevenGates offers and what commitment is required before I start configuration, so that I can make an informed decision to proceed with confidence.

#### Acceptance Criteria

1. WHEN the User opens the SevenGates System for the first time, THE SevenGates System SHALL display a hero screen that presents the longevity value proposition and estimated time commitment before the configuration cards
2. THE SevenGates System SHALL display a "here's what happens next" paragraph explaining the onboarding flow and what the User will unlock
3. WHEN the User completes onboarding, THE SevenGates System SHALL display a preview of their personalized Today screen before final commitment
4. THE SevenGates System SHALL maintain the existing progress indicator showing current step and total remaining steps
5. THE SevenGates System SHALL preserve existing contextual explanations for equipment and safety settings

### Requirement 2: Daily Log Design System Consistency

**User Story:** As a user tracking daily health metrics, I want the logging interface to match the rest of the app's design language, so that the experience feels cohesive and professional.

#### Acceptance Criteria

1. THE SevenGates System SHALL replace Material Checkbox components in DailyLogScreen with Seven Design System equivalents
2. THE SevenGates System SHALL replace Material Slider components in DailyLogScreen with Seven Design System equivalents
3. THE SevenGates System SHALL apply SevenCard wrapping and consistent padding matching other Seven Design System cards
4. WHEN the User adjusts sleep duration, THE SevenGates System SHALL display the numeric value prominently using SevenText components
5. THE SevenGates System SHALL maintain existing accessibility features including content descriptions and touch target sizes

### Requirement 3: Dynamic Session CTA Labeling

**User Story:** As a user ready to train, I want the session button to tell me exactly what workout is recommended, so that I know what I'm committing to without opening additional screens.

#### Acceptance Criteria

1. WHEN the SevenGates System displays the session CTA in SessionPreviewCard, THE SevenGates System SHALL dynamically label the button with the specific gate name from the session preview
2. THE SevenGates System SHALL replace the hardcoded "Start strength session" text with gate-specific labels
3. WHEN the User views different session types, THE SevenGates System SHALL update the CTA label to match the session type
4. THE SevenGates System SHALL maintain existing secondary action support for swap functionality
5. THE SevenGates System SHALL preserve existing readiness badge and bullet point display

### Requirement 4: Readiness Detail Expansion Control

**User Story:** As a user reviewing readiness factors, I want a clear affordance to see additional details beyond the first three, so that I can access more information without overwhelming the initial view.

#### Acceptance Criteria

1. WHEN the SevenGates System displays readiness details and there are more than three factors, THE SevenGates System SHALL show only the first three initially
2. THE SevenGates System SHALL display a "Show more" button or chip when additional readiness factors exist
3. WHEN the User taps "Show more", THE SevenGates System SHALL expand to reveal all readiness factors
4. THE SevenGates System SHALL change the affordance to "Show less" after expansion
5. THE SevenGates System SHALL maintain existing color-coded chip styling with monograms and tints

### Requirement 5: Movement Snack Timeline Visualization

**User Story:** As a user managing daily activity, I want to see my movement snacks distributed across my waking hours on a timeline, so that I understand when I've moved and can identify gaps in my activity pattern.

#### Acceptance Criteria

1. THE SevenGates System SHALL display a horizontal timeline representing the User's waking hours from wake time to bedtime
2. THE SevenGates System SHALL mark completed movement snacks as filled indicators at their logged timestamps on the timeline
3. THE SevenGates System SHALL mark scheduled but incomplete movement snacks as unfilled indicators at their scheduled timestamps on the timeline
4. WHEN the User completes a movement snack, THE SevenGates System SHALL update the corresponding timeline indicator from unfilled to filled
5. THE SevenGates System SHALL display the current time position on the timeline when viewing during waking hours
6. THE SevenGates System SHALL maintain the existing numerical display of snack completion status alongside the timeline
7. THE SevenGates System SHALL preserve the existing full-width button for scheduling snacks

### Requirement 6: Session Logging Inline Validation

**User Story:** As a user logging a completed session, I want immediate feedback when my logged values differ significantly from targets, so that I can verify accuracy and understand programming adjustments.

#### Acceptance Criteria

1. WHEN the User enters rep values that deviate more than two units from the target, THE SevenGates System SHALL highlight the deviation with a visual indicator
2. WHEN the User enters weight values that deviate more than 10% from the target, THE SevenGates System SHALL display coaching feedback explaining the impact
3. THE SevenGates System SHALL maintain existing accordion interface for multi-set exercises
4. THE SevenGates System SHALL preserve existing RPE slider with anchor labels at 1, 5, and 10
5. THE SevenGates System SHALL continue to prioritize "Save session" action with filled button styling

### Requirement 7: WeekScorecard Inline Expansion

**User Story:** As a user reviewing weekly progress, I want to see unlock criteria and next steps without opening modals, so that I can quickly understand what to focus on next.

#### Acceptance Criteria

1. WHEN the User views the WeekScorecard, THE SevenGates System SHALL display gate tiles with inline expansion capability
2. WHEN the User taps a gate tile, THE SevenGates System SHALL expand to show "What you did" and "What's next" sections inline
3. THE SevenGates System SHALL maintain existing progress indicators and status badges
4. THE SevenGates System SHALL preserve existing PlyoBudgetCard with progress bar and "Why it matters" tooltip
5. THE SevenGates System SHALL continue to display recommended session information in expanded state

### Requirement 8: Persona-Aware Copy Infrastructure

**User Story:** As a user with specific training goals and constraints, I want the app to communicate in language that resonates with my motivations, so that I feel understood and supported.

#### Acceptance Criteria

1. THE SevenGates System SHALL create a persona classification mechanism during onboarding
2. THE SevenGates System SHALL store the selected Persona Overlay in user preferences
3. THE SevenGates System SHALL provide a Copy variant system that selects text based on Persona Overlay
4. WHEN the User is classified as Performance Seeker, THE SevenGates System SHALL surface credibility signals and data-backed rationale
5. WHERE the User is classified as Active Older Adult, THE SevenGates System SHALL use reassurance-first copy and emphasize safety defaults

### Requirement 9: Stepper Control Enhancement

**User Story:** As a user adjusting set parameters, I want multiple input methods and clear feedback, so that I can log efficiently regardless of my preference or accessibility needs.

#### Acceptance Criteria

1. THE SevenGates System SHALL maintain existing content descriptions for all increment and decrement buttons
2. WHEN the User long-presses stepper controls, THE SevenGates System SHALL accelerate value changes
3. THE SevenGates System SHALL offer optional direct numeric input as an alternative to steppers
4. THE SevenGates System SHALL preserve existing 48dp minimum touch target sizes
5. WHEN the User interacts with steppers, THE SevenGates System SHALL provide haptic feedback on value changes

### Requirement 10: Safety Messaging Enhancement

**User Story:** As a user encountering safety restrictions, I want to understand why limits exist and what I can do instead, so that I don't feel blocked from training.

#### Acceptance Criteria

1. WHEN the SevenGates System displays safety warnings in WeekScorecard, THE SevenGates System SHALL maintain existing alternative action recommendations
2. WHERE Plyo Budget is exceeded, THE SevenGates System SHALL preserve existing low-impact plyometric substitution suggestions
3. THE SevenGates System SHALL continue to frame safety messages using positive language from Copy.Cards.Safety
4. THE SevenGates System SHALL maintain existing safety guidance card with numbered alternatives
5. THE SevenGates System SHALL preserve existing reassurance copy that emphasizes continued progress

### Requirement 11: Onboarding Recommendation Defaults

**User Story:** As a user choosing session duration during onboarding, I want to see a recommended default with clear tradeoffs, so that I can select the option that fits my schedule and goals.

#### Acceptance Criteria

1. THE SevenGates System SHALL maintain existing SegmentedButton controls for session length selection
2. WHEN the User views session length options, THE SevenGates System SHALL prefill a default recommendation of 30 minutes
3. THE SevenGates System SHALL preserve existing microcopy explaining tradeoffs in sessionTip
4. THE SevenGates System SHALL continue to visually distinguish the selected option using Material3 SegmentedButton styling
5. THE SevenGates System SHALL display estimated weekly time commitment based on selected duration

### Requirement 12: Contextual Help System

**User Story:** As a user encountering unfamiliar concepts, I want access to explanations without leaving my current context, so that I can learn while maintaining flow.

#### Acceptance Criteria

1. WHEN the User encounters technical terms in readiness details or safety warnings, THE SevenGates System SHALL provide inline help icons
2. THE SevenGates System SHALL display tooltip content on tap without navigating away from the current screen
3. THE SevenGates System SHALL ensure tooltip content uses plain language matching existing Copy object style
4. WHERE tooltips contain detailed information, THE SevenGates System SHALL provide a "Learn more" link to LearnScreen content
5. THE SevenGates System SHALL dismiss tooltips on outside tap or explicit close action

### Requirement 13: RPE Feedback Loop

**User Story:** As a user logging RPE, I want to understand how my rating affects future recommendations, so that I see the value in accurate logging.

#### Acceptance Criteria

1. WHEN the User logs RPE values in LogSessionScreen, THE SevenGates System SHALL display existing explanatory text about impact on next session
2. THE SevenGates System SHALL maintain existing "We will tune next session volume based on this" microcopy
3. THE SevenGates System SHALL preserve existing RPE slider with anchor labels and descriptive text
4. THE SevenGates System SHALL continue to display current RPE value prominently
5. THE SevenGates System SHALL ensure RPE data flows to Gate Engine for readiness calculations

### Requirement 14: Session Preview Bullet Enhancement

**User Story:** As a user reviewing my recommended session, I want to see estimated duration and equipment requirements clearly, so that I can prepare appropriately.

#### Acceptance Criteria

1. WHEN the SevenGates System displays SessionPreviewCard, THE SevenGates System SHALL include estimated duration in bullet points
2. THE SevenGates System SHALL display required equipment in session preview bullets
3. THE SevenGates System SHALL maintain existing bullet point list formatting
4. THE SevenGates System SHALL preserve existing readiness badge display
5. THE SevenGates System SHALL continue to show swap filter chips when applicable

### Requirement 15: Gate Engine Rationale Drawer

**User Story:** As a user curious about programming decisions, I want to access detailed rationale for Gate Engine recommendations, so that I can understand the logic behind adjustments.

#### Acceptance Criteria

1. WHEN the User taps a readiness detail chip, THE SevenGates System SHALL display an expandable drawer with Gate Engine rationale
2. THE SevenGates System SHALL explain how specific factors contributed to the readiness calculation
3. THE SevenGates System SHALL provide plain-language explanations of ACWR, sleep debt, and tendon load impacts
4. THE SevenGates System SHALL include references to relevant safety policies and deload cadence
5. THE SevenGates System SHALL dismiss the rationale drawer on outside tap or explicit close action



