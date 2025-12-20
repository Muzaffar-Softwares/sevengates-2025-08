# Requirements Document

## Introduction

This document specifies the requirements for enhancing the Movement Snack feature to provide an alarm-style experience instead of notifications, and to update the UI from a circular progress indicator to a horizontal timeline visualization. Movement snacks are periodic reminders that encourage users to take short movement breaks throughout the day.

## Glossary

- **Movement Snack**: A scheduled reminder for the user to take a brief movement break
- **Alarm**: A full-screen, interruptive experience that requires user acknowledgment to dismiss
- **Timeline**: A horizontal visualization showing scheduled and completed snacks across the user's waking hours
- **Snack Marker**: A visual indicator on the timeline representing a scheduled or completed movement snack
- **Active Window**: The time period during which movement snacks are scheduled (configured by start/end hours)

## Requirements

### Requirement 1: Alarm-Style Movement Snack Alerts

**User Story:** As a user, I want movement snack reminders to appear as full-screen alarms, so that I cannot easily ignore them and am more likely to take my movement breaks.

#### Acceptance Criteria

1. WHEN a movement snack is due THEN the System SHALL display a full-screen alarm activity instead of a notification
2. WHEN the alarm activity is displayed THEN the System SHALL play the configured alarm sound until the user interacts with it
3. WHEN the alarm activity is displayed initially THEN the System SHALL provide Silent, Snooze, and Dismiss action buttons
4. WHEN the user taps Silent THEN the System SHALL stop the alarm sound and display Done, Snooze, and Dismiss action buttons
5. WHEN the user taps Done THEN the System SHALL mark the snack as completed, schedule the next alarm for 30 minutes later, and dismiss the alarm activity
6. WHEN the user taps Snooze THEN the System SHALL reschedule the current snack for 5 minutes later and dismiss the alarm activity
7. WHEN the user taps Dismiss THEN the System SHALL mark the snack as dismissed, schedule the next alarm for 30 minutes later, and dismiss the alarm activity
8. WHEN the device is locked THEN the System SHALL display the alarm over the lock screen
9. IF the alarm sound plays for more than 60 seconds without user interaction THEN the System SHALL auto-snooze the snack

### Requirement 2: Timeline UI Visualization

**User Story:** As a user, I want to see my movement snacks displayed on a vertical timeline, so that I can visualize my progress throughout the day at a glance.

#### Acceptance Criteria

1. WHEN the Today screen displays the snacks card THEN the System SHALL render a collapsible card with a summary header
2. WHEN the snacks card is collapsed THEN the System SHALL display only the completion count summary (e.g., "2/5 completed")
3. WHEN the user taps the snacks card header THEN the System SHALL expand the card to reveal the vertical timeline
4. WHEN the snacks card is expanded THEN the System SHALL display a vertical timeline showing the active window (start hour to end hour)
5. WHEN rendering the timeline THEN the System SHALL display markers for each scheduled snack at their scheduled times
6. WHEN a snack is completed THEN the System SHALL display a filled marker at the completion time
7. WHEN a snack is pending THEN the System SHALL display an unfilled marker at the scheduled time
8. WHEN the current time is within the active window THEN the System SHALL display a current time indicator on the timeline
9. WHEN the snacks card loads THEN the System SHALL display in collapsed state by default

### Requirement 3: Replace Notification-Based Alerts with Alarms

**User Story:** As a user, I want movement snacks to only use the alarm system, so that I have a consistent and effective reminder experience.

#### Acceptance Criteria

1. WHEN a movement snack is scheduled THEN the System SHALL use AlarmManager instead of WorkManager notifications
2. WHEN the alarm triggers THEN the System SHALL launch the full-screen alarm activity directly
3. WHEN movement snacks are disabled THEN the System SHALL cancel all pending alarms
4. WHEN the app starts and movement snacks are enabled THEN the System SHALL ensure the next snack alarm is scheduled

### Requirement 4: Alarm Configuration

**User Story:** As a user, I want to configure my alarm sound and vibration behavior, so that the movement snack alarms fit my preferences and environment.

#### Acceptance Criteria

1. WHEN the user selects an alarm sound THEN the System SHALL use that sound for all movement snack alarms
2. WHEN no custom sound is selected THEN the System SHALL use the device default alarm sound
3. WHEN the alarm triggers THEN the System SHALL vibrate the device in a repeating pattern until the user interacts
4. WHEN the user selects "Vibrate only" mode THEN the System SHALL vibrate without playing any sound
5. WHEN the user selects "Sound and vibrate" mode THEN the System SHALL play the alarm sound and vibrate simultaneously
6. WHEN the user selects "Sound only" mode THEN the System SHALL play the alarm sound without vibration
7. WHEN the device is in Do Not Disturb mode THEN the System SHALL still display the alarm (using CATEGORY_ALARM)
