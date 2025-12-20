# Implementation Plan

- [x] 1. Create alarm scheduling infrastructure







  - [x] 1.1 Create MovementSnackAlarmScheduler object


    - Implement `scheduleAlarm(context, snackId, triggerAtMillis)` using AlarmManager.setAlarmClock()
    - Implement `cancelAlarm(context, snackId)` to cancel specific alarm
    - Implement `cancelAllAlarms(context)` to cancel all pending alarms
    - Implement `scheduleNextSnack(context, fromMillis)` using existing scheduling logic
    - Use PendingIntent with unique request codes per snack
    - _Requirements: 3.1, 3.3_
  - [x] 1.2 Write property test for alarm cancellation



    - **Property 7: Disabling snacks cancels all alarms**
    - **Validates: Requirements 3.3**
  - [x] 1.3 Create MovementSnackAlarmReceiver


    - Implement BroadcastReceiver to handle alarm triggers
    - Extract snackId from intent and launch AlarmActivity
    - Register receiver in AndroidManifest.xml
    - _Requirements: 3.2_

- [x] 2. Create alarm activity and service







  - [x] 2.1 Add AlarmMode enum to data models


    - Create `AlarmMode` enum with SOUND_AND_VIBRATE, SOUND_ONLY, VIBRATE_ONLY
    - Update `MovementSnackConfig` to include alarmMode field
    - Update PreferencesRepository to persist alarmMode
    - _Requirements: 4.4, 4.5, 4.6_
  - [x] 2.2 Create MovementSnackAlarmService


    - Implement foreground service for alarm sound/vibration
    - Handle MediaPlayer for sound playback with looping
    - Handle Vibrator for vibration patterns
    - Respect AlarmMode configuration
    - _Requirements: 1.2, 4.1, 4.2, 4.3_
  - [x] 2.3 Write property test for sound URI usage


    - **Property 8: Selected sound is used for all alarms**
    - **Validates: Requirements 4.1**
  - [x] 2.4 Create MovementSnackAlarmActivity


    - Implement full-screen activity with SHOW_WHEN_LOCKED flags
    - Create two-phase UI state (Ringing: Silent/Snooze/Dismiss, Silenced: Done/Snooze/Dismiss)
    - Implement 60-second auto-snooze timer
    - Wire up button actions to DAO and scheduler
    - _Requirements: 1.1, 1.3, 1.4, 1.8, 1.9_
  - [x] 2.5 Write property test for Done action timing


    - **Property 1: Done action schedules next alarm 30 minutes later**
    - **Validates: Requirements 1.5**
  - [x] 2.6 Write property test for Snooze action timing

    - **Property 2: Snooze action reschedules current snack 5 minutes later**
    - **Validates: Requirements 1.6**
  - [x] 2.7 Write property test for Dismiss action timing

    - **Property 3: Dismiss action schedules next alarm 30 minutes later**
    - **Validates: Requirements 1.7**
  - [x] 2.8 Write test for auto-snooze timeout


    - **Property 9: Auto-snooze after 60 seconds of inactivity**
    - **Validates: Requirements 1.9**


- [x] 3. Checkpoint - Ensure all tests pass




  - Ensure all tests pass, ask the user if questions arise.

- [x] 4. Create vertical timeline UI components







  - [x] 4.1 Create SnackTimelineItem data class


    - Define id, scheduledTime, completedTime, status fields
    - Create SnackStatus enum (PENDING, COMPLETED, MISSED, DISMISSED)
    - _Requirements: 2.5, 2.6, 2.7_
  - [x] 4.2 Create VerticalSnackTimeline composable


    - Implement vertical timeline with time labels
    - Render markers at correct vertical positions based on time
    - Style filled markers for completed, unfilled for pending
    - Show current time indicator when within active window
    - _Requirements: 2.4, 2.5, 2.6, 2.7, 2.8_
  - [x] 4.3 Write property test for timeline marker positioning


    - **Property 4: Timeline markers match snack positions**
    - **Validates: Requirements 2.5, 2.6, 2.7**
  - [x] 4.4 Write property test for completed marker styling


    - **Property 5: Completed snacks display filled markers**
    - **Validates: Requirements 2.6**
  - [x] 4.5 Write property test for pending marker styling


    - **Property 6: Pending snacks display unfilled markers**
    - **Validates: Requirements 2.7**
  - [x] 4.6 Create CollapsibleSnacksCard composable


    - Implement expandable card with summary header
    - Show completion count when collapsed (e.g., "2/5 completed")
    - Expand to reveal VerticalSnackTimeline on tap
    - Default to collapsed state
    - _Requirements: 2.1, 2.2, 2.3, 2.9_


- [x] 5. Integrate new components into TodayScreen






  - [x] 5.1 Replace SnacksCard with CollapsibleSnacksCard


    - Remove SnackProgressRing usage
    - Wire up snack data to VerticalSnackTimeline
    - Add expand/collapse state to TodayUiState
    - _Requirements: 2.1_
  - [x] 5.2 Update AppViewModel for timeline data


    - Load snacks for current day from DAO
    - Convert MovementSnack entities to SnackTimelineItem
    - Expose timeline data in TodayUiState
    - _Requirements: 2.4, 2.5_

- [x] 6. Remove old notification-based system







  - [x] 6.1 Remove WorkManager-based scheduling
    - Delete ShowSnackWorker and FollowUpSnackWorker
    - Remove MovementSnackScheduler.enqueueSnack() calls
    - Update MovementSnackWorkController to use new AlarmScheduler
    - _Requirements: 3.1_
  - [x] 6.2 Remove notification building code



    - Delete MovementSnackNotificationManager (or repurpose for fallback)
    - Remove notification channel creation for movement snacks
    - Update SnoozePickerActivity to use new alarm system
    - _Requirements: 3.1_



- [x] 7. Add alarm mode settings UI




  - [x] 7.1 Add alarm mode selector to Profile settings


    - Create radio button group for Sound+Vibrate, Sound only, Vibrate only
    - Wire up to PreferencesRepository
    - _Requirements: 4.4, 4.5, 4.6_


- [x] 8. Ensure alarm recovery on app start





  - [x] 8.1 Schedule next alarm on app initialization


    - Check if movement snacks are enabled
    - If no pending alarm exists, schedule next snack
    - Handle boot completed broadcast for alarm recovery
    - _Requirements: 3.4_


- [x] 9. Final Checkpoint - Ensure all tests pass






  - Ensure all tests pass, ask the user if questions arise.
