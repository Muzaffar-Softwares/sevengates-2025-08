# Implementation Plan

- [-] 1. Set up Seven Design System foundation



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

- [ ] 1.7 Write failing tests for SevenBadge component
  - Write test for color mapping for readiness states (verify it fails)
  - Write test for icon rendering (verify it fails)
  - Write test for click callbacks (verify it fails)
  - _Requirements: 3.1, 3.4_

- [ ] 1.8 Implement SevenBadge to pass tests
  - Write SevenBadge composable with icon and color variants
  - Add Green/Yellow/Red status color mapping
  - Implement optional click handling
  - Verify all tests pass
  - _Requirements: 3.1, 3.4_

- [ ] 1.9 Write failing tests for SevenTooltip component
  - Write test for dismissal on outside tap (verify it fails)
  - Write test for "Learn more" callback (verify it fails)
  - Write test for content rendering (verify it fails)
  - _Requirements: 14.1, 14.2, 14.5_

- [ ] 1.10 Implement SevenTooltip to pass tests
  - Write SevenTooltip composable with dismissible behavior
  - Add optional "Learn more" link support
  - Implement outside-tap dismissal
  - Verify all tests pass
  - _Requirements: 14.1, 14.2, 14.5_

- [ ] 2. Write failing tests for persona classification system
  - Write test for Persona enum values (verify it fails)
  - Write test for PersonaProfile data model validation (verify it fails)
  - Write test for PersonaClassifier selection logic (verify it fails)
  - Write test for CopyVariant and CalibrationDefaults models (verify it fails)
  - _Requirements: 8.1_

- [ ] 2.1 Implement persona classification system to pass tests
  - Create Persona enum and PersonaProfile data model
  - Implement PersonaClassifier with selection logic
  - Create CopyVariant and CalibrationDefaults models
  - Verify all tests pass
  - _Requirements: 8.1_

- [ ] 2.2 Write failing tests for ContentRepository
  - Write test for persona-specific copy selection (verify it fails)
  - Write test for safety message generation with alternatives (verify it fails)
  - Write test for coach note context evaluation (verify it fails)
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5_

- [ ] 2.3 Implement ContentRepository to pass tests
  - Create ContentRepository interface for persona-aware copy
  - Implement in-memory content provider with persona variants
  - Add methods for onboarding, readiness, safety, and coach note copy
  - Verify all tests pass
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5_

- [ ] 2.4 Write failing tests for persona persistence
  - Write test for PersonaProfile Room entity (verify it fails)
  - Write test for DataStore preference storage (verify it fails)
  - Write test for migration from existing user data (verify it fails)
  - _Requirements: 8.1_

- [ ] 2.5 Implement persona persistence to pass tests
  - Add PersonaProfile to Room database
  - Create DataStore preference for quick persona lookup
  - Implement migration from existing user data
  - Verify all tests pass
  - _Requirements: 8.1_

- [ ] 3. Write failing tests for ReadinessCard composite component
  - Write test for ReadinessFactor data model (verify it fails)
  - Write test for factor filtering and display (verify it fails)
  - Write test for expand/collapse behavior (verify it fails)
  - Write test for "Show more" threshold logic (verify it fails)
  - _Requirements: 3.1, 3.2, 3.5_

- [ ] 3.1 Implement ReadinessCard to pass tests
  - Create ReadinessFactor data model with icon, status, and description
  - Implement ReadinessCard composable with badge display
  - Add expandable section for full factor list
  - Implement "Show more" affordance for >3 factors
  - Verify all tests pass
  - _Requirements: 3.1, 3.2, 3.5_

- [ ] 3.2 Write failing tests for ReadinessCard Gate Engine integration
  - Write test for Gate Engine factor mapping (verify it fails)
  - Write test for persona-aware explanation text (verify it fails)
  - Write test for readiness calculation connection (verify it fails)
  - _Requirements: 3.2, 3.3_

- [ ] 3.3 Implement ReadinessCard Gate Engine integration to pass tests
  - Connect ReadinessCard to existing Gate Engine readiness calculation
  - Map Gate Engine factors to ReadinessFactor model
  - Implement persona-aware explanation text
  - Verify all tests pass
  - _Requirements: 3.2, 3.3_

- [ ] 4. Write failing tests for SessionCard composite component
  - Write test for RecommendedSession data model (verify it fails)
  - Write test for dynamic CTA text generation (verify it fails)
  - Write test for swap button visibility logic (verify it fails)
  - Write test for rationale drawer expansion (verify it fails)
  - _Requirements: 4.1, 4.2, 4.5_

- [ ] 4.1 Implement SessionCard to pass tests
  - Create RecommendedSession data model with gate name and metadata
  - Implement SessionCard composable with dynamic CTA labeling
  - Add swap button visibility based on readiness state
  - Implement rationale drawer for Gate Engine explanation
  - Verify all tests pass
  - _Requirements: 4.1, 4.2, 4.5_

- [ ] 4.2 Write failing tests for SessionCard RecommendationService integration
  - Write test for RecommendationService connection (verify it fails)
  - Write test for auto-trim badge display (verify it fails)
  - Write test for duration and equipment metadata display (verify it fails)
  - _Requirements: 4.3, 4.4_

- [ ] 4.3 Implement SessionCard RecommendationService integration to pass tests
  - Connect SessionCard to existing RecommendationService
  - Implement auto-trim badge display
  - Add duration and equipment metadata display
  - Verify all tests pass
  - _Requirements: 4.3, 4.4_

- [ ] 5. Write failing tests for ProgressRing composite component
  - Write test for SnackProgress data model (verify it fails)
  - Write test for progress calculation and rendering (verify it fails)
  - Write test for completion text formatting (verify it fails)
  - Write test for CTA click handling (verify it fails)
  - _Requirements: 5.1, 5.2, 5.3_

- [ ] 5.1 Implement ProgressRing to pass tests
  - Create SnackProgress data model with completion tracking
  - Implement ProgressRing composable with circular indicator
  - Add center text showing "X/Y completed"
  - Implement full-width CTA below ring
  - Verify all tests pass
  - _Requirements: 5.1, 5.2, 5.3_

- [ ] 5.2 Write failing tests for ProgressRing movement snack integration
  - Write test for snack tracking connection (verify it fails)
  - Write test for ETA calculation for next snack (verify it fails)
  - Write test for immediate update on snack completion (verify it fails)
  - _Requirements: 5.4, 5.5_

- [ ] 5.3 Implement ProgressRing movement snack integration to pass tests
  - Connect ProgressRing to existing snack tracking
  - Implement ETA calculation for next snack
  - Add immediate update on snack completion
  - Verify all tests pass
  - _Requirements: 5.4, 5.5_

- [ ] 6. Write failing tests for TodayDashboard screen
  - Write test for TodayState data model (verify it fails)
  - Write test for TodayViewModel state management (verify it fails)
  - Write test for pull-to-refresh readiness recalculation (verify it fails)
  - Write test for section interactions (verify it fails)
  - Write test for state updates across components (verify it fails)
  - _Requirements: 3.1, 4.1, 5.1, 9.1_

- [ ] 6.1 Implement TodayDashboard to pass tests
  - Implement TodayState data model with all section states
  - Create TodayViewModel with state management
  - Compose TodayDashboard with ReadinessCard, SessionCard, ProgressRing
  - Integrate DailyLogCard with Seven Design System components
  - Verify all tests pass
  - _Requirements: 3.1, 4.1, 5.1, 9.1_

- [ ] 6.2 Write failing tests for DailyLogScreen migration
  - Write test for SevenCard usage (verify it fails)
  - Write test for SevenSlider usage (verify it fails)
  - Write test for numeric value display above sleep slider (verify it fails)
  - Write test for consistent padding and typography (verify it fails)
  - Write test for checkbox interactions (verify it fails)
  - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5_

- [ ] 6.3 Implement DailyLogScreen migration to pass tests
  - Replace Material Card with SevenCard
  - Replace Material Slider with SevenSlider
  - Add numeric value display above sleep slider
  - Apply consistent padding and typography
  - Verify all tests pass
  - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5_

- [ ] 7. Write failing tests for SetAccordion composite component
  - Write test for ExerciseLog and SetLog data models (verify it fails)
  - Write test for deviation detection logic (verify it fails)
  - Write test for highlighting thresholds (verify it fails)
  - Write test for tooltip display conditions (verify it fails)
  - _Requirements: 6.1, 6.2_

- [ ] 7.1 Implement SetAccordion to pass tests
  - Create ExerciseLog and SetLog data models
  - Implement SetAccordion composable with collapsible sets
  - Add inline deviation highlighting (>2 from target)
  - Implement coaching tooltips for significant deviations
  - Verify all tests pass
  - _Requirements: 6.1, 6.2_

- [ ] 7.2 Write failing tests for stepper accessibility enhancements
  - Write test for content description presence (verify it fails)
  - Write test for touch target sizes (verify it fails)
  - Write test for long-press acceleration behavior (verify it fails)
  - Write test for direct numeric input (verify it fails)
  - _Requirements: 10.1, 10.2, 10.3, 10.4_

- [ ] 7.3 Implement stepper accessibility enhancements to pass tests
  - Add content descriptions to increment/decrement buttons
  - Implement long-press acceleration
  - Add optional direct numeric input
  - Ensure 48dp minimum touch targets
  - Verify all tests pass
  - _Requirements: 10.1, 10.2, 10.3, 10.4_

- [ ] 7.4 Write failing tests for stepper haptic feedback
  - Write test for haptic feedback on value changes (verify it fails)
  - Write test for stronger feedback on long-press (verify it fails)
  - _Requirements: 10.5_

- [ ] 7.5 Implement stepper haptic feedback to pass tests
  - Add haptic feedback on value changes
  - Implement stronger feedback on long-press
  - Test across different devices
  - Verify all tests pass
  - _Requirements: 10.5_

- [ ] 8. Write failing tests for SessionLogger screen
  - Write test for SessionLogState data model (verify it fails)
  - Write test for SessionLogViewModel deviation tracking (verify it fails)
  - Write test for accordion expand/collapse behavior (verify it fails)
  - Write test for deviation highlighting (verify it fails)
  - Write test for RPE slider anchor labels (verify it fails)
  - _Requirements: 6.1, 6.4_

- [ ] 8.1 Implement SessionLogger to pass tests
  - Implement SessionLogState data model with exercise list
  - Create SessionLogViewModel with deviation tracking
  - Compose SessionLogger with SetAccordion components
  - Enhance RPE slider with anchor labels
  - Verify all tests pass
  - _Requirements: 6.1, 6.4_

- [ ] 8.2 Write failing tests for action bar hierarchy
  - Write test for filled button styling on "Save session" (verify it fails)
  - Write test for outlined styling on secondary actions (verify it fails)
  - Write test for snack scheduling post-save flow (verify it fails)
  - _Requirements: 6.5_

- [ ] 8.3 Implement action bar hierarchy to pass tests
  - Apply filled button styling to "Save session"
  - Apply outlined styling to secondary actions
  - Move snack scheduling to post-save suggestion
  - Verify all tests pass
  - _Requirements: 6.5_

- [ ] 8.4 Write failing tests for RPE feedback loop
  - Write test for impact explanation display (verify it fails)
  - Write test for connection to next session prescription (verify it fails)
  - Write test for "Why this matters" tooltip (verify it fails)
  - _Requirements: 15.1, 15.2_

- [ ] 8.5 Implement RPE feedback loop to pass tests
  - Display impact explanation when RPE is adjusted
  - Show connection to next session prescription
  - Implement tooltip with "Why this matters"
  - Verify all tests pass
  - _Requirements: 15.1, 15.2_

- [ ] 9. Write failing tests for OnboardingFlow foundation
  - Write test for OnboardingState data model (verify it fails)
  - Write test for OnboardingViewModel state management (verify it fails)
  - Write test for hero screen with progress indicator (verify it fails)
  - _Requirements: 1.1, 1.2_

- [ ] 9.1 Implement OnboardingFlow foundation to pass tests
  - Create OnboardingState data model with step tracking
  - Implement OnboardingViewModel with state management
  - Build hero screen with value proposition and progress indicator
  - Verify all tests pass
  - _Requirements: 1.1, 1.2_

- [ ] 9.2 Write failing tests for persona selection screen
  - Write test for persona card rendering (verify it fails)
  - Write test for SevenChip selection interface (verify it fails)
  - Write test for inline confirmation of chosen persona (verify it fails)
  - _Requirements: 8.1_

- [ ] 9.3 Implement persona selection screen to pass tests
  - Implement persona cards with motivation-aligned copy
  - Use SevenChip for selection interface
  - Add inline confirmation of chosen persona
  - Verify all tests pass
  - _Requirements: 8.1_

- [ ] 9.4 Write failing tests for session length selection screen
  - Write test for recommendation logic (verify it fails)
  - Write test for chip selection behavior (verify it fails)
  - Write test for time commitment updates (verify it fails)
  - Write test for microcopy explaining tradeoffs (verify it fails)
  - _Requirements: 13.1, 13.2, 13.3, 13.5_

- [ ] 9.5 Implement session length selection screen to pass tests
  - Use SevenChip for mutually exclusive duration options
  - Prefill recommendation based on persona
  - Add microcopy explaining tradeoffs
  - Verify all tests pass
  - _Requirements: 13.1, 13.2, 13.3, 13.5_

- [ ] 9.6 Write failing tests for equipment configuration screen
  - Write test for consequence display logic (verify it fails)
  - Write test for progressive disclosure behavior (verify it fails)
  - Write test for immediate feedback on selection (verify it fails)
  - _Requirements: 12.1, 12.2, 12.3, 12.4_

- [ ] 9.7 Implement equipment configuration screen to pass tests
  - Add icons and descriptions for each equipment option
  - Implement progressive disclosure with "More gear" affordance
  - Surface programming consequences for selections
  - Verify all tests pass
  - _Requirements: 12.1, 12.2, 12.3, 12.4_

- [ ] 9.8 Write failing tests for safety baseline screen
  - Write test for empathetic language in caution toggle (verify it fails)
  - Write test for inline help explaining impact (verify it fails)
  - Write test for consequence explanations with tooltips (verify it fails)
  - _Requirements: 1.4, 14.1_

- [ ] 9.9 Implement safety baseline screen to pass tests
  - Enhance caution toggle with empathetic language
  - Add inline help explaining impact on programming
  - Implement consequence explanations with tooltips
  - Verify all tests pass
  - _Requirements: 1.4, 14.1_

- [ ] 9.10 Write failing tests for calibration screen
  - Write test for talk test integration (verify it fails)
  - Write test for RPE calibration (verify it fails)
  - Write test for optional mobility check (verify it fails)
  - Write test for readiness summary with color-coded badge (verify it fails)
  - _Requirements: 1.5_

- [ ] 9.11 Implement calibration screen to pass tests
  - Integrate existing talk test and RPE calibration
  - Add optional mobility check
  - Display readiness summary with color-coded badge
  - Verify all tests pass
  - _Requirements: 1.5_

- [ ] 9.12 Write failing tests for Today preview screen
  - Write test for personalized dashboard preview (verify it fails)
  - Write test for 24-week milestone markers (verify it fails)
  - Write test for safety badge display (verify it fails)
  - Write test for "Commit & Continue" CTA (verify it fails)
  - _Requirements: 1.5_

- [ ] 9.13 Implement Today preview screen to pass tests
  - Display personalized Today dashboard preview
  - Show 24-week milestone markers
  - Add safety badge if applicable
  - Implement "Commit & Continue" CTA
  - Verify all tests pass
  - _Requirements: 1.5_

- [ ] 9.14 Write end-to-end tests for complete onboarding flow
  - Write test for complete flow from hero to commitment (verify it fails)
  - Write test for state persistence across configuration changes (verify it fails)
  - Write test for persona-specific copy variants (verify it fails)
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5_

- [ ] 9.15 Implement fixes to pass end-to-end onboarding tests
  - Fix any integration issues discovered in E2E tests
  - Ensure state persistence works correctly
  - Verify persona-specific copy displays properly
  - Verify all E2E tests pass
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5_

- [ ] 10. Write failing tests for WeeklyReview screen foundation
  - Write test for WeeklyReviewState data model (verify it fails)
  - Write test for WeeklyReviewViewModel trend calculations (verify it fails)
  - Write test for compliance badge display (verify it fails)
  - Write test for readiness streak display (verify it fails)
  - _Requirements: 7.1_

- [ ] 10.1 Implement WeeklyReview screen foundation to pass tests
  - Implement WeeklyReviewState data model with metrics
  - Create WeeklyReviewViewModel with trend calculations
  - Display compliance badge and readiness streak
  - Verify all tests pass
  - _Requirements: 7.1_

- [ ] 10.2 Write failing tests for metric calculations
  - Write test for trend detection logic (verify it fails)
  - Write test for persona-specific KPI selection (verify it fails)
  - Write test for comparison calculations (verify it fails)
  - _Requirements: 7.1, 7.2_

- [ ] 10.3 Implement metric calculations to pass tests
  - Implement trend detection logic
  - Add persona-specific KPI selection
  - Implement comparison calculations
  - Verify all tests pass
  - _Requirements: 7.1, 7.2_

- [ ] 10.4 Write failing tests for gate-specific metrics display
  - Write test for persona-tailored KPI surfacing (verify it fails)
  - Write test for trend indicators with comparisons (verify it fails)
  - Write test for plain-language impact explanations (verify it fails)
  - _Requirements: 7.2, 8.2, 8.3, 8.4_

- [ ] 10.5 Implement gate-specific metrics display to pass tests
  - Add persona-tailored KPI surfacing
  - Display trend indicators with comparisons
  - Implement plain-language impact explanations
  - Verify all tests pass
  - _Requirements: 7.2, 8.2, 8.3, 8.4_

- [ ] 10.6 Write failing tests for unlock criteria display
  - Write test for expandable rows (verify it fails)
  - Write test for "What you did" vs "What's next" display (verify it fails)
  - Write test for progress indicators for partial completion (verify it fails)
  - _Requirements: 7.3_

- [ ] 10.7 Implement unlock criteria display to pass tests
  - Create expandable rows for unlock criteria
  - Show "What you did" vs "What's next"
  - Add progress indicators for partial completion
  - Verify all tests pass
  - _Requirements: 7.3_

- [ ] 10.8 Write failing tests for Plyo Budget visualization
  - Write test for progress bar display (verify it fails)
  - Write test for "Why it matters" tooltip (verify it fails)
  - Write test for connection to readiness signals (verify it fails)
  - _Requirements: 7.4_

- [ ] 10.9 Implement Plyo Budget visualization to pass tests
  - Add progress bar for weekly contact volume
  - Implement "Why it matters" tooltip
  - Connect to readiness signals when exceeded
  - Verify all tests pass
  - _Requirements: 7.4_

- [ ] 10.10 Write failing tests for recommended next focus
  - Write test for recommendation generation logic (verify it fails)
  - Write test for actionable next steps display (verify it fails)
  - Write test for Coach Note preview integration (verify it fails)
  - _Requirements: 7.5_

- [ ] 10.11 Implement recommended next focus to pass tests
  - Generate recommendations based on compliance and readiness
  - Display actionable next steps
  - Integrate with Coach Note preview
  - Verify all tests pass
  - _Requirements: 7.5_

- [ ] 10.12 Write integration tests for complete WeeklyReview
  - Write test for persona-specific content variants (verify it fails)
  - Write test for end-to-end trend calculations (verify it fails)
  - Write test for recommendation generation flow (verify it fails)
  - _Requirements: 7.1, 7.2, 7.5_

- [ ] 10.13 Implement fixes to pass WeeklyReview integration tests
  - Fix any integration issues discovered
  - Ensure persona variants display correctly
  - Verify all integration tests pass
  - _Requirements: 7.1, 7.2, 7.5_

- [ ] 11. Write failing tests for safety messaging foundation
  - Write test for SafetyMessage data model (verify it fails)
  - Write test for alternative generation logic (verify it fails)
  - Write test for persona-specific framing (verify it fails)
  - Write test for automatic swap population (verify it fails)
  - _Requirements: 11.1, 11.5_

- [ ] 11.1 Implement safety messaging foundation to pass tests
  - Create SafetyMessage data model with alternatives
  - Enhance safety warnings with recommended actions
  - Implement automatic swap population for forbidden exercises
  - Verify all tests pass
  - _Requirements: 11.1, 11.5_

- [ ] 11.2 Write failing tests for Plyo Budget alternative suggestions
  - Write test for low-impact plyometric substitution suggestions (verify it fails)
  - Write test for alternatives display in safety modal (verify it fails)
  - Write test for one-tap swap to alternative (verify it fails)
  - _Requirements: 11.2_

- [ ] 11.3 Implement Plyo Budget alternative suggestions to pass tests
  - Suggest low-impact plyometric substitutions when budget exceeded
  - Display alternatives in safety modal
  - Implement one-tap swap to alternative
  - Verify all tests pass
  - _Requirements: 11.2_

- [ ] 11.4 Write failing tests for tendon load alternative suggestions
  - Write test for recovery rationale explanation (verify it fails)
  - Write test for isometric alternatives presentation (verify it fails)
  - Write test for positive language framing (verify it fails)
  - _Requirements: 11.3, 11.4_

- [ ] 11.5 Implement tendon load alternative suggestions to pass tests
  - Explain recovery rationale for tendon warnings
  - Present isometric alternatives
  - Frame messages using positive language
  - Verify all tests pass
  - _Requirements: 11.3, 11.4_

- [ ] 12. Write failing tests for RPE feedback loop connections
  - Write test for impact explanations display (verify it fails)
  - Write test for connection to Gate Engine adjustments (verify it fails)
  - Write test for immediate readiness projection updates (verify it fails)
  - _Requirements: 15.1, 15.2, 15.3_

- [ ] 12.1 Implement RPE feedback loop connections to pass tests
  - Add impact explanations for RPE logging
  - Show connection between logged data and Gate Engine adjustments
  - Display immediate readiness projection updates
  - Verify all tests pass
  - _Requirements: 15.1, 15.2, 15.3_

- [ ] 12.2 Write failing tests for compliance pattern explanations
  - Write test for weekly compliance influence display (verify it fails)
  - Write test for Coach Note generation connection (verify it fails)
  - Write test for visual indicators of pattern impact (verify it fails)
  - _Requirements: 15.4_

- [ ] 12.3 Implement compliance pattern explanations to pass tests
  - Show how weekly compliance influences recommendations
  - Display connection to Coach Note generation
  - Add visual indicators of pattern impact
  - Verify all tests pass
  - _Requirements: 15.4_

- [ ] 12.4 Write failing tests for pain logging response
  - Write test for safety response description (verify it fails)
  - Write test for recovery timeline display (verify it fails)
  - Write test for adjusted session plan display (verify it fails)
  - _Requirements: 15.5_

- [ ] 12.5 Implement pain logging response to pass tests
  - Describe safety response when pain is logged
  - Display recovery timeline
  - Show adjusted session plan
  - Verify all tests pass
  - _Requirements: 15.5_

- [ ] 12.6 Write integration tests for complete feedback loops
  - Write test for RPE impact display flow (verify it fails)
  - Write test for readiness projection update flow (verify it fails)
  - Write test for pain logging response flow (verify it fails)
  - _Requirements: 15.1, 15.3, 15.5_

- [ ] 12.7 Implement fixes to pass feedback loop integration tests
  - Fix any integration issues discovered
  - Ensure all feedback connections work end-to-end
  - Verify all integration tests pass
  - _Requirements: 15.1, 15.3, 15.5_

- [ ] 13. Write failing accessibility tests
  - Write test for touch target sizes across all screens (verify it fails)
  - Write test for content description presence (verify it fails)
  - Write test for screen reader navigation order (verify it fails)
  - Write test for WCAG AA contrast ratios (verify it fails)
  - Write test for high contrast mode compatibility (verify it fails)
  - _Requirements: 2.5_

- [ ] 13.1 Implement accessibility fixes to pass tests
  - Verify all touch targets meet 48dp minimum (56dp for Active Older Adult)
  - Add content descriptions to all interactive elements
  - Fix screen reader navigation order issues
  - Verify WCAG AA contrast ratios
  - Verify all accessibility tests pass
  - _Requirements: 2.5_

- [ ] 13.2 Manual TalkBack testing
  - Navigate complete onboarding flow with TalkBack
  - Test Today dashboard interactions with TalkBack
  - Test session logging workflow with TalkBack
  - Test weekly review navigation with TalkBack
  - Document any issues found
  - _Requirements: 2.5_

- [ ] 13.3 Fix issues found in TalkBack testing
  - Address any navigation issues discovered
  - Fix any missing or incorrect announcements
  - Verify fixes with TalkBack re-test
  - _Requirements: 2.5_

- [ ] 13.4 Manual large text scaling testing
  - Verify layout at 200% text size
  - Test component overflow handling
  - Verify readability at all scales
  - Document any issues found
  - _Requirements: 2.5_

- [ ] 13.5 Fix issues found in large text scaling testing
  - Address any layout overflow issues
  - Fix any readability problems
  - Verify fixes with large text re-test
  - _Requirements: 2.5_

- [ ] 14. Write failing performance tests
  - Write test for accordion animation frame rate (verify it fails if <60fps)
  - Write test for slider update latency (verify it fails if >16ms)
  - Write test for recomposition counts (verify it fails if excessive)
  - Write test for 60fps target across screens (verify it fails)
  - _Requirements: All_

- [ ] 14.1 Implement performance optimizations to pass tests
  - Implement lazy loading for accordion content
  - Add debouncing to slider updates
  - Optimize persona copy lookups with memoization
  - Profile and optimize recomposition scopes
  - Verify all performance tests pass
  - _Requirements: All_

- [ ] 15. Set up Paparazzi for visual regression testing
  - Add Paparazzi dependency to project
  - Configure Paparazzi for component snapshots
  - Set up snapshot directory structure
  - _Requirements: All_

- [ ] 15.1 Generate baseline component snapshots
  - Snapshot SevenChip variants (filter, input, suggestion)
  - Snapshot SevenSlider with anchor labels
  - Snapshot SevenAccordion states (collapsed, expanded)
  - Snapshot SevenBadge colors (Green, Yellow, Red)
  - Snapshot SevenTooltip states
  - _Requirements: 2.1, 2.2, 2.3, 2.4_

- [ ] 15.2 Generate baseline screen snapshots
  - Snapshot all onboarding screens
  - Snapshot Today dashboard variants (Green/Yellow/Red readiness)
  - Snapshot session logger states
  - Snapshot weekly review persona variants
  - _Requirements: All_

- [ ] 15.3 Verify visual regression tests in CI
  - Ensure Paparazzi runs in CI pipeline
  - Verify snapshot comparison works correctly
  - Document snapshot update process
  - _Requirements: All_

- [ ] 16. Prepare user acceptance testing plan
  - Define test scenarios for each persona
  - Create moderated session scripts
  - Set up feedback collection mechanisms
  - Recruit participants for each persona type
  - _Requirements: All_

- [ ] 16.1 Conduct UAT with Performance Seeker persona
  - Run moderated sessions (3-5 participants)
  - Observe onboarding, daily session, and weekly review flows
  - Collect task success rates and hesitation points
  - Record qualitative feedback quotes
  - _Requirements: All_

- [ ] 16.2 Conduct UAT with Active Older Adult persona
  - Run moderated sessions (3-5 participants)
  - Observe onboarding, daily session, and weekly review flows
  - Collect task success rates and hesitation points
  - Record qualitative feedback quotes
  - _Requirements: All_

- [ ] 16.3 Conduct UAT with Longevity Enthusiast persona
  - Run moderated sessions (3-5 participants)
  - Observe onboarding, daily session, and weekly review flows
  - Collect task success rates and hesitation points
  - Record qualitative feedback quotes
  - _Requirements: All_

- [ ] 16.4 Analyze and document UAT findings
  - Compile task success rates across all personas
  - Identify common hesitation points
  - Categorize qualitative feedback themes
  - Prioritize iteration backlog based on severity and frequency
  - _Requirements: All_

- [ ] 16.5 Implement critical UAT fixes
  - Address high-priority issues discovered in UAT
  - Re-test fixes with subset of participants if needed
  - Update documentation based on findings
  - _Requirements: All_
