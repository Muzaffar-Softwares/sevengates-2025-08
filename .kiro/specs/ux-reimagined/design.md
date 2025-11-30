# Design Document

## Overview

This design document outlines the technical approach for reimagining the SevenGates user experience. The redesign focuses on three core pillars:

1. **Consistency**: Unified design system application across all screens and interactions
2. **Context**: Progressive disclosure with clear explanations at every decision point
3. **Connection**: Visible feedback loops that tie user actions to outcomes

The design maintains the existing domain architecture (Gate Engine, RecommendationService, etc.) while transforming the presentation layer to create a cohesive, persona-aware experience that builds trust and reinforces longevity outcomes.

## Architecture

### High-Level Structure

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  Onboarding  │  │    Today     │  │   Session    │  │
│  │   Screens    │  │   Dashboard  │  │   Logging    │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│           │                │                │            │
│           └────────────────┴────────────────┘            │
│                          │                               │
│              ┌───────────▼──────────┐                    │
│              │  Seven Design System │                    │
│              │  - SevenButton       │                    │
│              │  - SevenCard         │                    │
│              │  - SevenChip         │                    │
│              │  - SevenSlider       │                    │
│              │  - SevenAccordion    │                    │
│              └──────────────────────┘                    │
└─────────────────────────────────────────────────────────┘
                          │
┌─────────────────────────▼─────────────────────────────┐
│                   Domain Layer                         │
│  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐ │
│  │ Gate Engine  │  │ Recommenda-  │  │   Persona   │ │
│  │              │  │ tion Service │  │  Classifier │ │
│  └──────────────┘  └──────────────┘  └─────────────┘ │
└────────────────────────────────────────────────────────┘
                          │
┌─────────────────────────▼─────────────────────────────┐
│                    Data Layer                          │
│  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐ │
│  │     Room     │  │  Preferences │  │   Content   │ │
│  │   Database   │  │   DataStore  │  │  Repository │ │
│  └──────────────┘  └──────────────┘  └─────────────┘ │
└────────────────────────────────────────────────────────┘
```

### Component Hierarchy

The redesign introduces a strict component hierarchy to ensure consistency:

**Level 1: Atomic Components** (Seven Design System)
- SevenButton (primary, secondary, outlined variants)
- SevenCard (standard, elevated, outlined variants)
- SevenChip (filter, input, suggestion variants)
- SevenSlider (continuous, discrete, with labels)
- SevenBadge (status indicators with icons)
- SevenTooltip (inline help)

**Level 2: Composite Components**
- ReadinessCard (combines badges, expandable content, CTAs)
- SessionCard (combines title, metadata, action buttons)
- ProgressRing (movement snacks visualization)
- SetAccordion (collapsible set logging interface)
- WeekScorecard (metrics, trends, recommendations)

**Level 3: Screen Components**
- OnboardingFlow (hero, persona selection, calibration)
- TodayDashboard (readiness, session, snacks, daily log)
- SessionLogger (exercise list, set entry, RPE, save)
- WeeklyReview (scorecard, adjustments, coach notes)

## Components and Interfaces

### Seven Design System Extensions

#### SevenChip
```kotlin
@Composable
fun SevenChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null
)
```

**Purpose**: Provides mutually exclusive selection for session length, equipment options, and persona selection.

**Variants**:
- Filter chip: For selection sets (session duration)
- Input chip: For equipment configuration
- Suggestion chip: For recommended defaults

#### SevenSlider
```kotlin
@Composable
fun SevenSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    label: String? = null,
    valueLabel: @Composable ((Float) -> String)? = null,
    anchorLabels: Map<Float, String> = emptyMap()
)
```

**Purpose**: Replaces Material Slider with labeled variant for RPE, sleep duration, and other continuous inputs.

**Features**:
- Numeric value display above thumb
- Anchor labels at key points (e.g., RPE 1="Very easy", 5="Hard", 10="Max effort")
- Consistent styling with Seven Design System tokens

#### SevenAccordion
```kotlin
@Composable
fun SevenAccordion(
    title: String,
    expanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    badge: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
)
```

**Purpose**: Reduces scroll fatigue in session logging by collapsing multi-set exercises.

**Features**:
- Smooth expand/collapse animation
- Optional badge for set completion status
- Maintains state across configuration changes

#### SevenBadge
```kotlin
@Composable
fun SevenBadge(
    text: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
)
```

**Purpose**: Provides color-coded status indicators for readiness factors, safety warnings, and progress markers.

**Variants**:
- Green: Positive signals (good sleep, low ACWR)
- Yellow: Caution signals (moderate fatigue, approaching limits)
- Red: Warning signals (high ACWR, pain reported)

#### SevenTooltip
```kotlin
@Composable
fun SevenTooltip(
    text: String,
    modifier: Modifier = Modifier,
    onLearnMore: (() -> Unit)? = null
)
```

**Purpose**: Provides inline help without navigation disruption.

**Features**:
- Plain language content (11+ readability)
- Optional "Learn more" link
- Dismissible on outside tap

### Composite Components

#### ReadinessCard
```kotlin
@Composable
fun ReadinessCard(
    state: ReadinessState,
    factors: List<ReadinessFactor>,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
)

data class ReadinessFactor(
    val name: String,
    val icon: ImageVector,
    val status: ReadinessStatus,
    val description: String
)

enum class ReadinessStatus { GREEN, YELLOW, RED }
```

**Purpose**: Communicates readiness with visual hierarchy and progressive disclosure.

**Layout**:
- Top: Large readiness state badge (Green/Yellow/Red)
- Middle: Top 3 contributing factors with icons and status colors
- Bottom: "Show more" affordance when >3 factors
- Expanded: Full factor list with plain-language explanations

#### SessionCard
```kotlin
@Composable
fun SessionCard(
    session: RecommendedSession,
    readinessState: ReadinessState,
    onStart: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier
)

data class RecommendedSession(
    val gateName: String,
    val duration: Duration,
    val equipment: List<String>,
    val autoTrimmed: Boolean,
    val rationaleAvailable: Boolean
)
```

**Purpose**: Presents session with dynamic labeling and contextual actions.

**Layout**:
- Title: Gate-specific name (e.g., "Zone 2 Ride", "Strength Session")
- Metadata: Duration, equipment, trim badges
- Primary CTA: "Start [Gate Name]" with filled button
- Secondary CTA: "Swap session" (outlined, visible when Yellow/Red)
- Rationale drawer: Expandable Gate Engine explanation

#### SnackTimeline
```kotlin
@Composable
fun SnackTimeline(
    wakeTime: LocalTime,
    bedTime: LocalTime,
    currentTime: LocalTime,
    snacks: List<SnackMarker>,
    modifier: Modifier = Modifier,
    onSnackTap: (SnackMarker) -> Unit = {}
)

data class SnackMarker(
    val scheduledTime: LocalTime,
    val completedTime: LocalTime?,
    val isCompleted: Boolean
)
```

**Purpose**: Visualizes movement snack distribution across waking hours with clear temporal context.

**Layout**:
- Horizontal timeline bar spanning wake time to bedtime
- Time labels at start (wake) and end (bedtime) of timeline
- Filled circle indicators for completed snacks at their logged timestamps
- Unfilled/outlined circle indicators for scheduled but incomplete snacks
- Vertical "now" marker showing current time position (when within waking hours)
- Numerical summary below: "X/Y completed"
- Full-width CTA below: "Log movement snack"

**Visual Design**:
- Timeline track: Subtle background color (SevenColors.surfaceVariant)
- Completed markers: Filled circles in SevenColors.primary
- Pending markers: Outlined circles in SevenColors.outline
- Current time marker: Vertical line in SevenColors.tertiary with subtle glow
- Wake/bed labels: SevenText.caption style

#### SetAccordion
```kotlin
@Composable
fun SetAccordion(
    exercise: Exercise,
    sets: List<SetLog>,
    onSetUpdate: (Int, SetLog) -> Unit,
    modifier: Modifier = Modifier
)

data class SetLog(
    val reps: Int,
    val weight: Float,
    val rpe: Int,
    val deviationFromTarget: Int
)
```

**Purpose**: Reduces logging fatigue by collapsing sets with inline validation.

**Layout**:
- Header: Exercise name, target reps/weight
- Expanded: Set rows with steppers and deviation highlighting
- Validation: Yellow highlight when deviation >2 from target

### Screen Components

#### OnboardingFlow

**Screens**:
1. Hero (value proposition, time commitment, progress indicator)
2. Persona Selection (cards with motivation-aligned copy)
3. Session Length (chip selector with recommendations)
4. Equipment Configuration (icons, descriptions, progressive disclosure)
5. Safety Baseline (empathetic language, consequence explanations)
6. Calibration (talk test, RPE, mobility check)
7. Today Preview (personalized dashboard before commitment)

**State Management**:
```kotlin
data class OnboardingState(
    val currentStep: Int,
    val totalSteps: Int,
    val persona: Persona?,
    val sessionLength: Duration?,
    val equipment: Set<Equipment>,
    val safetyFlags: Set<SafetyFlag>,
    val calibrationComplete: Boolean
)
```

**Navigation**:
- Linear flow with back navigation
- Progress indicator always visible
- Skip options for optional steps (e.g., equipment details)

#### TodayDashboard

**Sections**:
1. Readiness Card (expandable, top 3 factors)
2. Session Card (dynamic CTA, swap option)
3. Movement Snacks (timeline visualization, full-width CTA)
4. Daily Log (Seven Design System components)

**State Management**:
```kotlin
data class TodayState(
    val readiness: ReadinessState,
    val factors: List<ReadinessFactor>,
    val session: RecommendedSession,
    val snacks: SnackProgress,
    val dailyLog: DailyLogData
)

data class SnackProgress(
    val wakeTime: LocalTime,
    val bedTime: LocalTime,
    val snacks: List<SnackMarker>,
    val completed: Int,
    val total: Int
)
```

**Interactions**:
- Pull-to-refresh for readiness recalculation
- Tap readiness card to expand factors
- Tap session card to view details/rationale
- Tap timeline markers to view snack details

#### SessionLogger

**Sections**:
1. Exercise List (accordions for multi-set exercises)
2. Set Entry (steppers with accessibility, direct input option)
3. RPE Slider (anchor labels, impact explanation)
4. Action Bar (primary "Save", secondary actions)

**State Management**:
```kotlin
data class SessionLogState(
    val exercises: List<ExerciseLog>,
    val currentExercise: Int,
    val overallRpe: Int,
    val autoTrimApplied: Boolean,
    val deviations: List<Deviation>
)

data class ExerciseLog(
    val exercise: Exercise,
    val sets: List<SetLog>,
    val expanded: Boolean
)

data class Deviation(
    val exerciseId: String,
    val setIndex: Int,
    val type: DeviationType,
    val magnitude: Int
)

enum class DeviationType { REPS, WEIGHT, RPE }
```

**Validation**:
- Inline highlighting for deviations >2 from target
- Coaching tooltips on significant deviations
- Confirmation dialog if multiple large deviations

#### WeeklyReview

**Sections**:
1. Compliance Badge (percentage, streak)
2. Readiness Trend (Green/Yellow/Red runs)
3. Gate-Specific Metrics (persona-tailored KPIs)
4. Recommendations (next focus areas)
5. Coach Note Preview

**State Management**:
```kotlin
data class WeeklyReviewState(
    val compliance: Float,
    val readinessStreak: List<ReadinessStatus>,
    val metrics: Map<Gate, MetricDelta>,
    val recommendations: List<Recommendation>,
    val coachNote: String
)

data class MetricDelta(
    val current: Float,
    val previous: Float,
    val trend: Trend
)

enum class Trend { UP, DOWN, STABLE }
```

**Persona Adaptation**:
- Performance Seeker: VO₂ delta, ACWR trend, compliance badge
- Active Older Adult: Mobility streak, tendon comfort, independence indicators
- Longevity Enthusiast: Experiment deltas, readiness correlation, data insights

## Data Models

### Persona Classification

```kotlin
enum class Persona {
    PERFORMANCE_SEEKER,
    ACTIVE_OLDER_ADULT,
    LONGEVITY_ENTHUSIAST
}

data class PersonaProfile(
    val persona: Persona,
    val selectedAt: Instant,
    val copyVariant: CopyVariant,
    val calibrationDefaults: CalibrationDefaults
)

data class CopyVariant(
    val onboardingTone: String,
    val sessionTone: String,
    val safetyTone: String,
    val reinforcementTone: String
)

data class CalibrationDefaults(
    val quickLookEnabled: Boolean,
    val experimentModeAvailable: Boolean,
    val safetyBiasLevel: SafetyBias,
    val touchTargetSize: Dp
)

enum class SafetyBias { CONSERVATIVE, BALANCED, PROGRESSIVE }
```

### Content Repository

```kotlin
interface ContentRepository {
    fun getOnboardingCopy(persona: Persona, step: OnboardingStep): String
    fun getReadinessExplanation(factor: ReadinessFactor, persona: Persona): String
    fun getSafetyMessage(flag: SafetyFlag, persona: Persona): SafetyMessage
    fun getCoachNote(context: CoachNoteContext, persona: Persona): String
}

data class SafetyMessage(
    val warning: String,
    val rationale: String,
    val alternatives: List<Alternative>
)

data class Alternative(
    val name: String,
    val description: String,
    val action: () -> Unit
)
```

### UI State Models

```kotlin
// Readiness
data class ReadinessUiState(
    val state: ReadinessState,
    val factors: List<ReadinessFactor>,
    val expanded: Boolean,
    val lastUpdated: Instant
)

// Session
data class SessionUiState(
    val session: RecommendedSession,
    val readinessState: ReadinessState,
    val swapAvailable: Boolean,
    val rationaleExpanded: Boolean
)

// Movement Snacks
data class SnackUiState(
    val wakeTime: LocalTime,
    val bedTime: LocalTime,
    val currentTime: LocalTime,
    val snacks: List<SnackMarker>,
    val completed: Int,
    val total: Int
)

data class SnackCompletion(
    val scheduledTime: LocalTime,
    val completedTime: LocalTime
)

// Daily Log
data class DailyLogUiState(
    val sleepHours: Float,
    val proteinLogged: Boolean,
    val creatineLogged: Boolean,
    val painLevel: Int?
)
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Slider Value Display Consistency
*For any* slider value within the valid range, the displayed numeric label SHALL exactly match the current slider value.
**Validates: Requirements 2.4**

### Property 2: Dynamic CTA Label Reflects Gate Name
*For any* session type with a gate name, the session CTA button label SHALL contain that gate name.
**Validates: Requirements 3.1, 3.3**

### Property 3: Progressive Disclosure Factor Limit
*For any* readiness factor list with more than three items, the initial display SHALL show exactly three factors, and the "Show more" affordance SHALL be visible.
**Validates: Requirements 4.1, 4.2**

### Property 4: Factor Expansion Completeness
*For any* readiness factor list, after expansion, all factors SHALL be visible and the count of displayed factors SHALL equal the total factor count.
**Validates: Requirements 4.3**

### Property 5: Readiness Status Color Mapping
*For any* readiness status (GREEN, YELLOW, RED), the corresponding chip color SHALL match the defined color mapping in the design system.
**Validates: Requirements 4.5**

### Property 6: Timeline Marker Position Bounds
*For any* snack marker timestamp, the marker position on the timeline SHALL be bounded between the wake time (0%) and bedtime (100%) positions.
**Validates: Requirements 5.1, 5.2, 5.3**

### Property 7: Snack Completion State Transition
*For any* snack completion event, the corresponding timeline marker SHALL transition from unfilled to filled state, and the completed count SHALL increment by exactly one.
**Validates: Requirements 5.4, 5.6**

### Property 8: Current Time Marker Visibility
*For any* current time within waking hours (between wake time and bedtime), the current time marker SHALL be visible on the timeline at the correct proportional position.
**Validates: Requirements 5.5**

### Property 9: Rep Deviation Highlighting Threshold
*For any* rep value that deviates more than two units from the target, a visual deviation indicator SHALL be displayed.
**Validates: Requirements 6.1**

### Property 10: Weight Deviation Feedback Threshold
*For any* weight value that deviates more than 10% from the target, coaching feedback SHALL be displayed.
**Validates: Requirements 6.2**

### Property 11: Persona Preference Round-Trip
*For any* persona selection, storing and then retrieving the persona from preferences SHALL return the same persona value.
**Validates: Requirements 8.2**

### Property 12: Persona-Specific Copy Selection
*For any* persona type, the ContentRepository SHALL return copy variants that match the persona's defined tone characteristics.
**Validates: Requirements 8.3, 8.4, 8.5**

### Property 13: Touch Target Minimum Size
*For any* interactive element in the UI, the touch target size SHALL be at least 48dp in both width and height.
**Validates: Requirements 9.4, 2.5**

### Property 14: Stepper Long-Press Acceleration
*For any* long-press interaction on a stepper control exceeding 500ms, the value change rate SHALL increase compared to single-tap rate.
**Validates: Requirements 9.2**

### Property 15: Weekly Time Commitment Calculation
*For any* selected session duration, the displayed weekly time commitment SHALL equal the session duration multiplied by the recommended weekly frequency.
**Validates: Requirements 11.5**

### Property 16: Tooltip Dismissal on Outside Tap
*For any* visible tooltip, tapping outside its bounds SHALL dismiss the tooltip.
**Validates: Requirements 12.5, 15.5**

### Property 17: Gate Tile Expansion Toggle
*For any* gate tile in WeekScorecard, tapping SHALL toggle between collapsed and expanded states, with expanded state showing "What you did" and "What's next" sections.
**Validates: Requirements 7.2**

## Error Handling

### Validation Errors

**Set Logging Deviations**:
- Magnitude >2 from target: Yellow highlight + coaching tooltip
- Magnitude >5 from target: Red highlight + confirmation dialog
- Multiple large deviations: Summary dialog before save

**Onboarding Validation**:
- Missing required fields: Inline error messages
- Safety flag conflicts: Blocking modal with explanation
- Calibration failures: Retry with guidance

### Network Errors

**Offline Mode**:
- Display offline banner (consistent with existing edge recovery spec)
- Queue writes for sync
- Show last-synced timestamp on readiness card

**Sync Failures**:
- Retry with exponential backoff
- Surface conflict resolution UI when needed
- Maintain optimistic UI updates

### State Recovery

**App Crashes**:
- Persist onboarding progress to DataStore
- Resume session logging at last saved set
- Restore expanded/collapsed accordion states

**Configuration Changes**:
- Preserve scroll position
- Maintain expanded readiness factors
- Keep rationale drawer state

## Testing Strategy

### Unit Tests

**Component Tests**:
- SevenChip selection behavior
- SevenSlider value updates and anchor labels
- SevenAccordion expand/collapse animations
- SevenBadge color mapping for readiness states
- SnackTimeline marker positioning and state transitions

**ViewModel Tests**:
- OnboardingViewModel state transitions
- TodayViewModel readiness factor filtering
- SessionLogViewModel deviation detection
- WeeklyReviewViewModel metric calculations

**Content Repository Tests**:
- Persona-specific copy selection
- Safety message generation with alternatives
- Coach note context evaluation

### Integration Tests (Robolectric)

**Flow Tests**:
- Complete onboarding flow with persona selection
- Readiness card expansion and factor display
- Session logging with accordion interactions
- Weekly review with trend calculations

**State Management Tests**:
- Onboarding state persistence across configuration changes
- Session log state recovery after crash
- Daily log updates triggering readiness recalculation

### UI Tests (Instrumented)

**Accessibility Tests**:
- Touch target sizes (48dp minimum)
- Content descriptions on all interactive elements
- Screen reader navigation order
- Color contrast ratios (WCAG AA)

**Visual Regression Tests** (Paparazzi):
- Seven Design System component variants
- Readiness card states (Green/Yellow/Red)
- Session card with/without trim badges
- Weekly review persona variants
- SnackTimeline with various completion states and current time positions

**End-to-End Tests**:
- New user onboarding to first session
- Daily session logging with deviations
- Weekly review with recommendations
- Persona-specific copy verification

### Manual Testing Checklist

**Persona Flows**:
- Performance Seeker: Credibility signals, data emphasis
- Active Older Adult: Reassurance copy, large touch targets
- Longevity Enthusiast: Experiment toggles, rationale drawers

**Edge Cases**:
- Onboarding abandonment and resume
- Readiness recalculation with stale data
- Session logging with network interruption
- Weekly review with incomplete data

**Accessibility**:
- TalkBack navigation
- Large text scaling
- High contrast mode
- Switch control navigation

## Migration Strategy

### Phase 1: Design System Foundation
- Implement new Seven Design System components
- Create component showcase/catalog
- Establish design tokens and theming
- Write component unit tests

### Phase 2: Onboarding Redesign
- Implement hero screen with progress indicator
- Add persona selection with chip interface
- Enhance equipment configuration with progressive disclosure
- Integrate calibration with preview

### Phase 3: Today Dashboard Enhancement
- Redesign readiness card with badges and expansion
- Update session card with dynamic CTAs
- Implement SnackTimeline for movement snack visualization across waking hours
- Migrate daily log to Seven Design System

### Phase 4: Session Logging Improvement
- Implement accordion interface for multi-set exercises
- Add inline deviation highlighting
- Enhance RPE slider with anchor labels
- Improve action bar hierarchy

### Phase 5: Weekly Review Transformation
- Add trend indicators and comparisons
- Implement persona-specific KPI surfacing
- Create expandable unlock criteria
- Integrate coach note preview

### Phase 6: Polish and Optimization
- Accessibility audit and fixes
- Performance optimization
- Visual regression test coverage
- User acceptance testing

## Performance Considerations

### Rendering Optimization
- Lazy loading for accordion content
- Virtualized lists for exercise history
- Debounced slider updates
- Memoized persona copy lookups

### State Management
- Minimal recomposition scopes
- Derived state for computed values
- Flow-based reactive updates
- Efficient Room queries with proper indexing

### Animation Performance
- Hardware-accelerated transitions
- Reduced motion support
- Smooth 60fps accordion animations
- Optimized timeline marker rendering

## Accessibility Requirements

### Touch Targets
- Minimum 48dp for all interactive elements
- Adequate spacing between adjacent targets
- Larger targets (56dp) for Active Older Adult persona

### Content Descriptions
- All icons and image buttons
- Stepper increment/decrement controls
- Badge status indicators
- Timeline markers and current time indicator

### Screen Reader Support
- Logical navigation order
- Grouped related content
- Announced state changes
- Descriptive labels for all inputs

### Visual Accessibility
- WCAG AA contrast ratios (4.5:1 text, 3:1 UI)
- Color not sole indicator of state
- Adjustable text size support
- High contrast mode compatibility

## Open Questions

1. Should we implement haptic feedback for all stepper interactions or only on long-press acceleration?
2. What is the optimal threshold for "Show more" on readiness factors (3, 4, or 5 items)?
3. Should persona selection be editable post-onboarding, or locked after initial choice?
4. What is the preferred escalation channel for safety warnings (in-app modal, notification, or email)?
5. Should we implement voice cues for Active Older Adult persona in MVP or defer to future iteration?
