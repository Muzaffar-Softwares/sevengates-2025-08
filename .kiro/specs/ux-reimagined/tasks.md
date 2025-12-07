# Implementation Plan

- [x] 1. Set up Seven Design System foundation
  - Create design token definitions for colors, typography, spacing, and elevation
  - Implement theme provider with persona-aware variants
  - Set up component preview/showcase infrastructure
  - _Requirements: 2.1, 2.3_

- [x] 1.1 Write failing tests for SevenChip component
  - Write test for selection state changes (verify it fails)
  - Write test for click callbacks (verify it fails)
  - Write test for enabled/disabled states (verify it fails)
  - Write test for leading icon rendering (verify it fails)
  - _Requirements: 2.2, 13.1_

- [x] 1.2 Implement SevenChip to pass tests
  - Write SevenChip composable with filter, input, and suggestion variants
  - Add selection state management and click handling
  - Implement leading icon support
  - Verify all tests pass
  - _Requirements: 2.2, 13.1_

- [x] 1.3 Write failing tests for SevenSlider component
  - Write test for value updates and range constraints (verify it fails)
  - Write test for anchor label positioning (verify it fails)
  - Write test for label formatting callbacks (verify it fails)
  - Write test for continuous and discrete variants (verify it fails)
  - _Requirements: 2.4, 6.4, 9.2_

- [x] 1.4 Implement SevenSlider to pass tests
  - Write SevenSlider composable with value label display
  - Add anchor label support at key points
  - Implement continuous and discrete variants
  - Verify all tests pass
  - _Requirements: 2.4, 6.4, 9.2_

- [ ]* 1.4.1 Write property test for slider value display consistency
  - **Property 1: Slider Value Display Consistency**
  - For any slider value within range, displayed label matches value
  - **Validates: Requirements 2.4**

- [x] 1.5 Write failing tests for SevenAccordion component
  - Write test for expand/collapse state transitions (verify it fails)
  - Write test for animation completion (verify it fails)
  - Write test for badge rendering (verify it fails)
  - Write test for state preservation across configuration changes (verify it fails)
  - _Requirements: 6.1_

- [x] 1.6 Implement SevenAccordion to pass tests
  - Write SevenAccordion composable with expand/collapse animation
  - Add badge support for status indicators
  - Implement state preservation across configuration changes
  - Verify all tests pass
  - _Requirements: 6.1_

- [x] 1.7 Write failing tests for SevenBadge component
  - Write test for color mapping for readiness states (verify it fails)
  - Write test for icon rendering (verify it fails)
  - Write test for click callbacks (verify it fails)
  - _Requirements: 3.1, 3.4_

- [x] 1.8 Implement SevenBadge to pass tests
  - Write SevenBadge composable with icon and color variants
  - Add Green/Yellow/Red status color mapping
  - Implement optional click handling
  - Verify all tests pass
  - _Requirements: 3.1, 3.4_

- [x] 1.9 Write failing tests for SevenTooltip component
  - Write test for dismissal on outside tap (verify it fails)
  - Write test for "Learn more" callback (verify it fails)
  - Write test for content rendering (verify it fails)
  - _Requirements: 14.1, 14.2, 14.5_

- [x] 1.10 Implement SevenTooltip to pass tests
  - Write SevenTooltip composable with dismissible behavior
  - Add optional "Learn more" link support
  - Implement outside-tap dismissal
  - Verify all tests pass
  - _Requirements: 14.1, 14.2, 14.5_

- [x] 1.11 Checkpoint - Design System Components Complete
  - Ensure all design system component tests pass
  - Verify components follow Seven Design System styling
  - Ask the user if questions arise

- [x] 2. Write failing tests for persona classification system
  - Write test for Persona enum values (verify it fails)
  - Write test for PersonaProfile data model validation (verify it fails)
  - Write test for PersonaClassifier selection logic (verify it fails)
  - Write test for CopyVariant and CalibrationDefaults models (verify it fails)
  - _Requirements: 8.1_

- [x] 2.1 Implement persona classification system to pass tests
  - Create Persona enum and PersonaProfile data model
  - Implement PersonaClassifier with selection logic
  - Create CopyVariant and CalibrationDefaults models
  - Verify all tests pass
  - _Requirements: 8.1_

- [x] 2.2 Write failing tests for ContentRepository
  - Write test for persona-specific copy selection (verify it fails)
  - Write test for safety message generation with alternatives (verify it fails)
  - Write test for coach note context evaluation (verify it fails)
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5_

- [x] 2.3 Implement ContentRepository to pass tests
  - Create ContentRepository interface for persona-aware copy
  - Implement in-memory content provider with persona variants
  - Add methods for onboarding, readiness, safety, and coach note copy
  - Verify all tests pass
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5_

- [x] 2.4 Write failing tests for persona persistence
  - Write test for PersonaProfile Room entity (verify it fails)
  - Write test for DataStore preference storage (verify it fails)
  - Write test for migration from existing user data (verify it fails)
  - _Requirements: 8.1_

- [x] 2.5 Implement persona persistence to pass tests
  - Add PersonaProfile to Room database
  - Create DataStore preference for quick persona lookup
  - Implement migration from existing user data
  - Verify all tests pass
  - _Requirements: 8.1_

- [ ]* 2.5.1 Write property tests for persona system
  - **Property 11: Persona Preference Round-Trip**
  - **Property 12: Persona-Specific Copy Selection**
  - For any persona, store/retrieve returns same value
  - **Validates: Requirements 8.2, 8.3, 8.4, 8.5**

- [x] 2.6 Checkpoint - Persona System Complete
  - Ensure all persona system tests pass
  - Verify persona classification logic works correctly
  - Ask the user if questions arise

- [x] 3. Write failing tests for ReadinessCard enhancements
  - Write test for "Show more" button display when >3 factors (verify it fails)
  - Write test for expand/collapse behavior (verify it fails)
  - Write test for "Show less" button after expansion (verify it fails)
  - Write test for maintaining existing color-coded chip styling (verify it fails)
  - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

- [x] 3.1 Implement ReadinessCard enhancements to pass tests
  - Add "Show more" button when more than 3 readiness factors exist
  - Implement expand/collapse functionality
  - Change affordance to "Show less" after expansion
  - Maintain existing color-coded chip styling with monograms and tints
  - Verify all tests pass
  - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5_

- [x] 3.2 Write property tests for ReadinessCard progressive disclosure
  - **Property 3: Progressive Disclosure Factor Limit**
  - **Property 4: Factor Expansion Completeness**
  - **Property 5: Readiness Status Color Mapping**
  - **Validates: Requirements 4.1, 4.2, 4.3, 4.5**

- [x] 4. Write failing tests for SessionCard dynamic CTA labeling
  - Write test for gate-specific CTA label (verify it fails)
  - Write test for replacing hardcoded "Start strength session" (verify it fails)
  - Write test for CTA label updates with different session types (verify it fails)
  - Write test for maintaining existing secondary action support (verify it fails)
  - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5_

- [x] 4.1 Implement SessionCard dynamic CTA labeling to pass tests
  - Replace hardcoded "Start strength session" with dynamic gate name
  - Update CTA label based on session type from preview
  - Maintain existing secondary action support for swap functionality
  - Preserve existing readiness badge and bullet point display
  - Verify all tests pass
  - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5_

- [ ]* 4.1.1 Write property test for dynamic CTA labeling
  - **Property 2: Dynamic CTA Label Reflects Gate Name**
  - For any session type, CTA label contains gate name
  - **Validates: Requirements 3.1, 3.3**

- [x] 4.2 Write failing tests for SessionCard bullet enhancements
  - Write test for estimated duration in bullet points (verify it fails)
  - Write test for required equipment display (verify it fails)
  - Write test for maintaining existing bullet formatting (verify it fails)
  - _Requirements: 14.1, 14.2, 14.3, 14.4, 14.5_

- [x] 4.3 Implement SessionCard bullet enhancements to pass tests
  - Add estimated duration to session preview bullets
  - Display required equipment in bullet points
  - Maintain existing bullet point list formatting
  - Preserve existing readiness badge display
  - Verify all tests pass
  - _Requirements: 14.1, 14.2, 14.3, 14.4, 14.5_

- [x] 5. Write failing tests for SnackTimeline movement snack visualization
  - Write test for horizontal timeline display from wake time to bedtime (verify it fails)
  - Write test for filled markers at completed snack timestamps (verify it fails)
  - Write test for unfilled markers at scheduled but incomplete snack timestamps (verify it fails)
  - Write test for current time marker visibility during waking hours (verify it fails)
  - Write test for marker state transition on snack completion (verify it fails)
  - Write test for maintaining numerical display alongside timeline (verify it fails)
  - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7_

- [x] 5.1 Implement SnackTimeline movement snack visualization to pass tests
  - Create SnackTimeline composable with horizontal timeline from wake to bedtime
  - Add filled circle markers for completed snacks at logged timestamps
  - Add unfilled/outlined circle markers for scheduled but incomplete snacks
  - Implement current time marker (vertical line) when within waking hours
  - Maintain numerical summary display (X/Y completed) alongside timeline
  - Preserve existing full-width button for scheduling snacks
  - Verify all tests pass
  - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7_

- [ ]* 5.2 Write property tests for SnackTimeline
  - **Property 6: Timeline Marker Position Bounds**
  - **Property 7: Snack Completion State Transition**
  - **Property 8: Current Time Marker Visibility**
  - For any snack marker, position bounded between wake (0%) and bedtime (100%)
  - For any completion event, marker transitions unfilled→filled and count increments
  - For any current time within waking hours, now marker is visible at correct position
  - **Validates: Requirements 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7**

- [x] 6. Write failing tests for TodayDashboard integration
  - Write test for ReadinessCard expansion integration (verify it fails)
  - Write test for SessionCard dynamic CTA integration (verify it fails)
  - Write test for SnackTimeline visualization integration (verify it fails)
  - Write test for DailyLogCard Seven Design System integration (verify it fails)
  - _Requirements: 3.1, 4.1, 5.1, 2.1_

- [x] 6.1 Implement TodayDashboard integration to pass tests
  - Verify ReadinessCard expansion works in dashboard context
  - Verify SessionCard dynamic CTA displays correctly
  - Verify SnackTimeline visualization renders properly with wake/bed times
  - Verify DailyLogCard uses Seven Design System components
  - Verify all tests pass
  - _Requirements: 3.1, 4.1, 5.1, 2.1_

- [x] 6.2 Write failing tests for DailyLogScreen migration
  - Write test for SevenSlider usage replacing Material Slider (verify it fails)
  - Write test for numeric value display above sleep slider (verify it fails)
  - Write test for consistent padding and typography (verify it fails)
  - Write test for checkbox interactions with Seven Design System styling (verify it fails)
  - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

- [x] 6.3 Implement DailyLogScreen migration to pass tests
  - Replace Material Checkbox with Seven Design System equivalent
  - Replace Material Slider with SevenSlider
  - Add numeric value display prominently above sleep slider
  - Apply consistent padding matching SevenCard standards
  - Verify all tests pass
  - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

- [x] 6.4 Checkpoint - Today Dashboard Complete
  - Ensure all Today dashboard tests pass
  - Verify all components integrate correctly
  - Ask the user if questions arise

- [x] 7. Write failing tests for SetAccordion composite component
  - Write test for ExerciseLog and SetLog data models (verify it fails)
  - Write test for deviation detection logic (verify it fails)
  - Write test for highlighting thresholds (verify it fails)
  - Write test for tooltip display conditions (verify it fails)
  - _Requirements: 6.1, 6.2_

- [x] 7.1 Implement SetAccordion to pass tests
  - Create ExerciseLog and SetLog data models
  - Implement SetAccordion composable with collapsible sets
  - Add inline deviation highlighting (>2 from target)
  - Implement coaching tooltips for significant deviations
  - Verify all tests pass
  - _Requirements: 6.1, 6.2_

- [ ]* 7.1.1 Write property tests for deviation thresholds
  - **Property 9: Rep Deviation Highlighting Threshold**
  - **Property 10: Weight Deviation Feedback Threshold**
  - For any deviation > threshold, feedback is shown
  - **Validates: Requirements 6.1, 6.2**

- [x] 7.2 Write failing tests for stepper accessibility enhancements
  - Write test for content description presence (verify it fails)
  - Write test for touch target sizes (verify it fails)
  - Write test for long-press acceleration behavior (verify it fails)
  - Write test for direct numeric input (verify it fails)
  - _Requirements: 9.1, 9.2, 9.3, 9.4_

- [x] 7.3 Implement stepper accessibility enhancements to pass tests
  - Add content descriptions to increment/decrement buttons
  - Implement long-press acceleration
  - Add optional direct numeric input
  - Ensure 48dp minimum touch targets
  - Verify all tests pass
  - _Requirements: 9.1, 9.2, 9.3, 9.4_

- [ ]* 7.3.1 Write property tests for accessibility requirements
  - **Property 13: Touch Target Minimum Size**
  - **Property 14: Stepper Long-Press Acceleration**
  - For all interactive elements, touch targets >= 48dp
  - **Validates: Requirements 9.2, 9.4, 2.5**

- [x] 7.4 Write failing tests for stepper haptic feedback
  - Write test for haptic feedback on value changes (verify it fails)
  - Write test for stronger feedback on long-press (verify it fails)
  - _Requirements: 9.5_

- [x] 7.5 Implement stepper haptic feedback to pass tests
  - Add haptic feedback on value changes
  - Implement stronger feedback on long-press
  - Test across different devices
  - Verify all tests pass
  - _Requirements: 9.5_

- [x] 8. Write failing tests for SessionLogger screen
  - Write test for SessionLogState data model (verify it fails)
  - Write test for SessionLogViewModel deviation tracking (verify it fails)
  - Write test for accordion expand/collapse behavior (verify it fails)
  - Write test for deviation highlighting (verify it fails)
  - Write test for RPE slider anchor labels (verify it fails)
  - _Requirements: 6.1, 6.4_

- [x] 8.1 Implement SessionLogger to pass tests
  - Implement SessionLogState data model with exercise list
  - Create SessionLogViewModel with deviation tracking
  - Compose SessionLogger with SetAccordion components
  - Enhance RPE slider with anchor labels
  - Verify all tests pass
  - _Requirements: 6.1, 6.4_

- [x] 8.2 Write failing tests for action bar hierarchy
  - Write test for filled button styling on "Save session" (verify it fails)
  - Write test for outlined styling on secondary actions (verify it fails)
  - Write test for snack scheduling post-save flow (verify it fails)
  - _Requirements: 6.5_

- [x] 8.3 Implement action bar hierarchy to pass tests
  - Apply filled button styling to "Save session"
  - Apply outlined styling to secondary actions
  - Move snack scheduling to post-save suggestion
  - Verify all tests pass
  - _Requirements: 6.5_

- [x] 8.4 Write failing tests for RPE feedback loop
  - Write test for impact explanation display (verify it fails)
  - Write test for connection to next session prescription (verify it fails)
  - Write test for "Why this matters" tooltip (verify it fails)
  - _Requirements: 13.1, 13.2, 13.3_

- [x] 8.5 Implement RPE feedback loop to pass tests
  - Display impact explanation when RPE is adjusted
  - Show connection to next session prescription
  - Implement tooltip with "Why this matters"
  - Verify all tests pass
  - _Requirements: 13.1, 13.2, 13.3_

- [x] 8.6 Checkpoint - Session Logger Complete
  - Ensure all session logger tests pass
  - Verify deviation tracking and RPE feedback work correctly
  - Ask the user if questions arise

- [x] 9. Write failing tests for onboarding hero screen


  - Write test for value proposition display (verify it fails)
  - Write test for time commitment messaging (verify it fails)
  - Write test for "here's what happens next" paragraph (verify it fails)
  - Write test for progress indicator initialization (verify it fails)
  - _Requirements: 1.1, 1.2_

- [x] 9.1 Implement onboarding hero screen to pass tests

  - Add hero screen before existing configuration cards
  - Display longevity value proposition
  - Show estimated time commitment
  - Add "here's what happens next" explanation
  - Initialize progress indicator
  - Verify all tests pass
  - _Requirements: 1.1, 1.2_

- [x] 9.2 Write failing tests for Today preview screen in onboarding
  - Write test for personalized dashboard preview (verify it fails)
  - Write test for 24-week milestone markers (verify it fails)
  - Write test for safety badge display (verify it fails)
  - Write test for "Commit & Continue" CTA (verify it fails)
  - _Requirements: 1.3_

- [x] 9.3 Implement Today preview screen to pass tests
  - Display personalized Today dashboard preview after configuration
  - Show 24-week milestone markers
  - Add safety badge if applicable
  - Implement "Commit & Continue" CTA
  - Verify all tests pass
  - _Requirements: 1.3_

- [x] 9.4 Write failing tests for session length default recommendation

  - Write test for 30-minute default prefill (verify it fails)
  - Write test for recommendation display (verify it fails)
  - Write test for weekly time commitment calculation (verify it fails)
  - _Requirements: 11.1, 11.2, 11.5_

- [x] 9.5 Implement session length default recommendation to pass tests
  - Prefill 30-minute default in session length selector
  - Display recommendation clearly
  - Calculate and show weekly time commitment
  - Verify all tests pass
  - _Requirements: 11.1, 11.2, 11.5_

- [x] 9.5.1 Write property test for weekly time commitment calculation







  - **Property 15: Weekly Time Commitment Calculation**
  - For any session duration, weekly commitment = duration × frequency
  - **Validates: Requirements 11.5**

- [x] 9.6 Checkpoint - Onboarding Enhancements Complete
  - Ensure all onboarding enhancement tests pass
  - Verify hero screen and preview work correctly
  - Ask the user if questions arise



- [x] 10. Write failing tests for WeekScorecard inline expansion







  - Write test for gate tile inline expansion capability (verify it fails)
  - Write test for "What you did" and "What's next" sections (verify it fails)
  - Write test for maintaining existing progress indicators (verify it fails)
  - Write test for preserving PlyoBudgetCard with tooltip (verify it fails)
  - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_

- [x] 10.1 Implement WeekScorecard inline expansion to pass tests




  - Add inline expansion capability to gate tiles
  - Display "What you did" and "What's next" sections inline on tap
  - Maintain existing progress indicators and status badges
  - Preserve existing PlyoBudgetCard with progress bar and "Why it matters" tooltip
  - Continue to display recommended session information in expanded state
  - Verify all tests pass
  - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_

- [x] 10.1.1 Write property test for gate tile expansion






  - **Property 17: Gate Tile Expansion Toggle**
  - For any gate tile tap, state toggles and sections appear
  - **Validates: Requirements 7.2**


- [x] 11. Verify safety messaging implementation




  - Verify existing safety warnings maintain alternative action recommendations
  - Verify Plyo Budget exceeded shows low-impact plyometric substitutions
  - Verify safety messages use positive language from Copy.Cards.Safety
  - Verify existing safety guidance card with numbered alternatives
  - Verify existing reassurance copy emphasizes continued progress
  - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5_


- [x] 12. Verify RPE feedback loop implementation




  - Verify existing RPE logging displays explanatory text about impact
  - Verify existing "We will tune next session volume based on this" microcopy
  - Verify existing RPE slider with anchor labels and descriptive text
  - Verify RPE data flows to Gate Engine for readiness calculations
  - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5_


- [x] 13. Write failing tests for contextual help system




  - Write test for inline help icons on technical terms (verify it fails)
  - Write test for tooltip display on tap (verify it fails)
  - Write test for plain language tooltip content (verify it fails)
  - Write test for "Learn more" link to LearnScreen (verify it fails)
  - Write test for tooltip dismissal on outside tap (verify it fails)
  - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5_

- [x] 13.1 Implement contextual help system to pass tests


  - Add inline help icons for technical terms in readiness details and safety warnings
  - Display tooltip content on tap without navigation
  - Ensure tooltip content uses plain language matching Copy object style
  - Provide "Learn more" link to LearnScreen for detailed information
  - Implement tooltip dismissal on outside tap or explicit close
  - Verify all tests pass
  - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5_

- [x] 13.1.1 Write property test for tooltip dismissal



  - **Property 16: Tooltip Dismissal on Outside Tap**
  - For any visible tooltip, outside tap dismisses it
  - **Validates: Requirements 12.5, 15.5**

- [x] 13.2 Write failing tests for Gate Engine rationale drawer


  - Write test for expandable drawer on readiness detail chip tap (verify it fails)
  - Write test for Gate Engine rationale explanation (verify it fails)
  - Write test for plain-language factor explanations (verify it fails)
  - Write test for safety policy and deload cadence references (verify it fails)
  - Write test for drawer dismissal (verify it fails)
  - _Requirements: 15.1, 15.2, 15.3, 15.4, 15.5_

- [x] 13.3 Implement Gate Engine rationale drawer to pass tests


  - Add expandable drawer when user taps readiness detail chip
  - Display Gate Engine rationale for recommendations
  - Provide plain-language explanations of ACWR, sleep debt, and tendon load impacts
  - Include references to relevant safety policies and deload cadence
  - Implement drawer dismissal on outside tap or explicit close
  - Verify all tests pass
  - _Requirements: 15.1, 15.2, 15.3, 15.4, 15.5_

- [x] 13.4 Checkpoint - Contextual Help Complete


  - Ensure all contextual help tests pass
  - Verify tooltips and rationale drawer work correctly
  - Ask the user if questions arise

- [x] 14. Final integration and accessibility verification





  - Run complete test suite to verify all requirements are met
  - Verify accessibility features (touch targets, content descriptions, contrast)
  - Test complete user flows from onboarding through daily usage
  - Verify all Seven Design System components are properly integrated
  - Ask the user if questions arise
