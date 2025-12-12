# Requirements Document

## Introduction

This feature removes the redundant "Session RPE" card from the "Log strength session" screen. The screen already captures Reps in Reserve (RIR) for every set, which provides granular effort/intensity data at the exercise level. The Session RPE card asks users to rate overall session difficulty on a 1-10 scale, but this information is redundant when RIR is already being collected per-set. Removing this card simplifies the logging experience and reduces user friction without losing meaningful data.

Since the app is still in development and not yet released, there is no existing session data to preserve. This allows for a clean removal of the `perceivedExertion` field from the database schema.

## Glossary

- **Session RPE (Rating of Perceived Exertion)**: A 1-10 scale rating of overall session difficulty, captured once per workout session.
- **RIR (Reps in Reserve)**: The number of additional repetitions a user could have performed before failure, captured per-set.
- **Log Strength Session Screen**: The UI screen where users record their workout sets, including reps, weight, and RIR.
- **SessionLogDraft**: The in-memory draft state representing an in-progress session log.
- **Session Entity**: The Room database entity that persists completed workout sessions.

## Requirements

### Requirement 1

**User Story:** As a user logging a strength session, I want a streamlined logging experience without redundant effort inputs, so that I can complete my session log faster.

#### Acceptance Criteria

1. WHEN the Log Strength Session screen is displayed THEN the System SHALL NOT display the Session RPE card.
2. WHEN a user saves a session THEN the System SHALL persist the session without requiring a Session RPE value.

### Requirement 2

**User Story:** As a developer maintaining the codebase, I want unused Session RPE code removed, so that the code remains clean and maintainable.

#### Acceptance Criteria

1. WHEN the RpeCard composable is no longer referenced THEN the System SHALL remove the RpeCard composable function from LogSessionScreen.kt.
2. WHEN the onRpeChange callback is no longer needed THEN the System SHALL remove the callback parameter from LogSessionScreen and related composables.
3. WHEN the updateSessionRpe ViewModel function is no longer called THEN the System SHALL remove the function from AppViewModel.
4. WHEN the perceivedExertion field is no longer used THEN the System SHALL remove the field from the Session entity and SessionLogDraft.
5. WHEN the perceivedExertion field is removed THEN the System SHALL update the Room schema export to reflect the change.
