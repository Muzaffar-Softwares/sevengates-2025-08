# Design Document: Movement Snack Alarm & Timeline

## Overview

This design transforms the Movement Snack feature from a notification-based system to an alarm-based system with a vertical timeline UI. The key changes are:

1. **Alarm Activity**: Replace WorkManager notifications with AlarmManager-triggered full-screen alarm activity
2. **Vertical Timeline UI**: Replace circular progress ring with a collapsible vertical timeline
3. **Enhanced Interaction**: Two-phase button flow (Silent → Done/Snooze/Dismiss)
4. **Vibration Support**: Configurable alarm modes (Sound+Vibrate, Sound only, Vibrate only)

## Architecture

```mermaid
graph TB
    subgraph Scheduling
        AS[AlarmScheduler] --> AM[AlarmManager]
        AM --> AR[AlarmReceiver]
        AR --> AA[AlarmActivity]
    end
    
    subgraph AlarmActivity
        AA --> MP[MediaPlayer]
        AA --> VB[Vibrator]
        AA --> UI[Alarm UI]
        UI --> SB[Silent Button]
        UI --> SNB[Snooze Button]
        UI --> DB[Dismiss Button]
        UI --> DNB[Done Button]
    end
    
    subgraph Data
        DAO[MovementSnackDao] --> DB2[(Room DB)]
        PR[PreferencesRepository] --> DS[(DataStore)]
    end
    
    subgraph TodayScreen
        SC[SnacksCard] --> VT[VerticalTimeline]
        SC --> SH[Summary Header]
    end
    
    AS --> DAO
    AA --> DAO
    AA --> AS
    SC --> DAO
```

## Components and Interfaces

### 1. MovementSnackAlarmScheduler

Replaces the WorkManager-based scheduler with AlarmManager.

```kotlin
object MovementSnackAlarmScheduler {
    fun scheduleAlarm(context: Context, snackId: Long, triggerAtMillis: Long)
    fun cancelAlarm(context: Context, snackId: Long)
    fun cancelAllAlarms(context: Context)
    fun scheduleNextSnack(context: Context, fromMillis: Long)
}
```

### 2. MovementSnackAlarmReceiver

BroadcastReceiver that launches the alarm activity when triggered.

```kotlin
class MovementSnackAlarmReceiver : BroadcastReceiver {
    override fun onReceive(context: Context, intent: Intent)
}
```

### 3. MovementSnackAlarmActivity

Full-screen alarm activity with two-phase UI.

```kotlin
class MovementSnackAlarmActivity : ComponentActivity {
    // State: RINGING (Silent/Snooze/Dismiss) or SILENCED (Done/Snooze/Dismiss)
    // Auto-snooze after 60 seconds
    // Plays sound/vibrates based on config
}
```

### 4. MovementSnackAlarmService

Foreground service to manage alarm sound and vibration.

```kotlin
class MovementSnackAlarmService : Service {
    fun startAlarm(soundUri: Uri?, alarmMode: AlarmMode)
    fun stopAlarm()
}
```

### 5. VerticalSnackTimeline (Compose)

New vertical timeline component replacing the circular progress ring.

```kotlin
@Composable
fun VerticalSnackTimeline(
    snacks: List<SnackTimelineItem>,
    startHour: Int,
    endHour: Int,
    currentTime: LocalTime,
    modifier: Modifier = Modifier
)
```

### 6. CollapsibleSnacksCard (Compose)

Collapsible card wrapper for the timeline.

```kotlin
@Composable
fun CollapsibleSnacksCard(
    completedCount: Int,
    totalCount: Int,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    content: @Composable () -> Unit
)
```

## Data Models

### AlarmMode Enum

```kotlin
enum class AlarmMode {
    SOUND_AND_VIBRATE,
    SOUND_ONLY,
    VIBRATE_ONLY
}
```

### MovementSnackConfig (Updated)

```kotlin
data class MovementSnackConfig(
    val enabled: Boolean,
    val activeDaysBitmask: Int,
    val startHour: Int,
    val endHour: Int,
    val soundUri: String? = null,
    val alarmMode: AlarmMode = AlarmMode.SOUND_AND_VIBRATE  // NEW
)
```

### SnackTimelineItem

```kotlin
data class SnackTimelineItem(
    val id: Long,
    val scheduledTime: LocalTime,
    val completedTime: LocalTime?,
    val status: SnackStatus  // PENDING, COMPLETED, MISSED, DISMISSED
)
```

### AlarmUiState

```kotlin
sealed class AlarmUiState {
    data class Ringing(val snackId: Long) : AlarmUiState()
    data class Silenced(val snackId: Long) : AlarmUiState()
}
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Based on the prework analysis, the following properties have been identified:

### Property 1: Done action schedules next alarm 30 minutes later
*For any* movement snack in RINGING or SILENCED state, when the user taps Done, the snack SHALL be marked as completed and the next alarm SHALL be scheduled exactly 30 minutes from the current time.
**Validates: Requirements 1.5**

### Property 2: Snooze action reschedules current snack 5 minutes later
*For any* movement snack in RINGING or SILENCED state, when the user taps Snooze, the snack's scheduledAtEpochMillis SHALL be updated to exactly 5 minutes from the current time, and no new snack record SHALL be created.
**Validates: Requirements 1.6**

### Property 3: Dismiss action schedules next alarm 30 minutes later
*For any* movement snack in RINGING or SILENCED state, when the user taps Dismiss, the snack SHALL be marked as dismissed and the next alarm SHALL be scheduled exactly 30 minutes from the current time.
**Validates: Requirements 1.7**

### Property 4: Timeline markers match snack positions
*For any* list of snacks within the active window, each snack SHALL have exactly one marker on the timeline, and the marker's vertical position SHALL correspond to the snack's scheduled time (or completion time if completed).
**Validates: Requirements 2.5, 2.6, 2.7**

### Property 5: Completed snacks display filled markers
*For any* snack with a non-null doneAtEpochMillis, the timeline marker SHALL be rendered in the filled/completed style.
**Validates: Requirements 2.6**

### Property 6: Pending snacks display unfilled markers
*For any* snack with null doneAtEpochMillis, missedAtEpochMillis, and dismissedAtEpochMillis, the timeline marker SHALL be rendered in the unfilled/pending style.
**Validates: Requirements 2.7**

### Property 7: Disabling snacks cancels all alarms
*For any* configuration change where enabled transitions from true to false, all pending alarms SHALL be cancelled and no alarms SHALL remain scheduled.
**Validates: Requirements 3.3**

### Property 8: Selected sound is used for all alarms
*For any* alarm trigger when a custom soundUri is configured, the MediaPlayer SHALL be initialized with that exact URI.
**Validates: Requirements 4.1**

### Property 9: Auto-snooze after 60 seconds of inactivity
*For any* alarm in RINGING state, if 60 seconds elapse without user interaction, the snack SHALL be automatically snoozed (rescheduled for 5 minutes later) and the alarm activity SHALL be dismissed.
**Validates: Requirements 1.9**

## Error Handling

| Error Condition | Handling Strategy |
|-----------------|-------------------|
| AlarmManager permission denied | Show settings prompt, fall back to WorkManager notifications |
| Sound URI invalid/inaccessible | Fall back to default alarm sound |
| Vibrator not available | Continue with sound only |
| Activity launch fails from lock screen | Retry with notification fallback |
| Database operation fails | Log error, retry on next alarm trigger |
| Auto-snooze timeout reached | Mark as snoozed, schedule retry alarm |

## Testing Strategy

### Unit Tests

- AlarmScheduler scheduling logic (time calculations, alarm intent creation)
- AlarmReceiver intent parsing and activity launch
- Timeline position calculations
- Snack status determination logic
- Alarm mode configuration handling

### Property-Based Tests

Using Kotest property testing library:

1. **Done/Snooze/Dismiss timing properties**: Generate random snacks and verify timing invariants
2. **Timeline marker positioning**: Generate random snack lists and verify marker positions
3. **Marker style properties**: Generate snacks with various statuses and verify correct styling
4. **Alarm cancellation**: Generate random alarm states and verify all are cancelled on disable

Each property test will run a minimum of 100 iterations.

Test annotations will follow this format:
```kotlin
// **Feature: movement-snack-alarm-timeline, Property 1: Done action schedules next alarm 30 minutes later**
```

### Integration Tests

- Full alarm flow: schedule → trigger → activity launch → action → next schedule
- Timeline rendering with real snack data
- Preference changes affecting alarm behavior
- App restart alarm recovery
