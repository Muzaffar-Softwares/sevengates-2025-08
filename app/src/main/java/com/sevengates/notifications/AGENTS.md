# Notifications Agent Guide

## Package Identity
- Notification flows (channels, actions, scheduling) for movement snacks and related features.
- Uses Android notification APIs; keep UX consistent and channels well-defined.

## Setup & Run
- Lint/analysis: `./gradlew ktlintCheck detekt`
- Unit/Robolectric: `./gradlew testDebugUnitTest`
- Instrumentation when behaviour changes: `./gradlew connectedDebugAndroidTest`

## Patterns & Conventions
- Managers handle composition and posting: see `MovementSnackNotificationManager.kt`.
- Actions/receivers: `MovementSnackActionsReceiver.kt` shows handling of intents/actions.
- Activities for notification UI: `SnoozePickerActivity.kt` should remain lightweight and use design system components.
- Define and reuse channels; avoid ad-hoc IDs. Group related notifications consistently.
- Ensure content descriptions and pending intents are set correctly; avoid duplicate notifications.

## Touch Points / Key Files
- Manager: `MovementSnackNotificationManager.kt`
- Actions: `MovementSnackActionsReceiver.kt`
- UI: `SnoozePickerActivity.kt`

## JIT Index Hints
- Find notifications: `rg -n "Notification" app/src/main/java/com/sevengates/notifications`
- Find channels/actions: `rg -n "channel" app/src/main/java/com/sevengates/notifications`
- Find intents/receivers: `rg -n "Receiver" app/src/main/java/com/sevengates/notifications`

## Common Gotchas
- Handle permission checks on newer Android versions; degrade gracefully if denied.
- Avoid main-thread heavy work when building notifications.
- Keep copy and actions consistent with product guidelines; avoid accidental duplicates.

## Pre-PR Checks (notifications scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest` (add `connectedDebugAndroidTest` when changing behaviour)
