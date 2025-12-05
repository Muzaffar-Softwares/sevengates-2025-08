# Requirements Document

## Introduction

This specification addresses a data integrity bug in the balance log lookup functionality. The current implementation allows multiple rows for the same `epoch_day` in the `balance_log` table, and the `getLogForDay` query returns an arbitrary row without ordering, potentially returning stale data instead of the most recent measurement when a user re-logs balance performance on the same day.

## Glossary

- **BalanceLogDao**: Data Access Object for balance log entries providing methods to insert and query balance performance data
- **BalanceLogEntity**: Room entity representing a single balance drill performance record with left/right leg durations
- **epoch_day**: Integer representing the day as days since Unix epoch (UTC), used as the date identifier for balance logs
- **Upsert**: Database operation that inserts a new row or updates an existing row if a conflict occurs on a unique constraint

## Requirements

### Requirement 1

**User Story:** As a user, I want my balance log lookup to return my most recent measurement for a given day, so that I see accurate and up-to-date performance data.

#### Acceptance Criteria

1. WHEN the System queries for a balance log entry by epoch_day THEN the System SHALL return the entry with the highest id value for that epoch_day
2. WHEN multiple balance log entries exist for the same epoch_day THEN the System SHALL return only the most recently inserted entry
3. WHEN no balance log entry exists for a given epoch_day THEN the System SHALL return null

### Requirement 2

**User Story:** As a user, I want to update my balance performance for the current day, so that I can correct or improve my logged measurement.

#### Acceptance Criteria

1. WHEN the user logs balance performance for an epoch_day that already has an entry THEN the System SHALL update the existing entry with the new values
2. WHEN the user logs balance performance for an epoch_day with no existing entry THEN the System SHALL insert a new entry
3. WHEN upserting a balance log entry THEN the System SHALL preserve the original id for existing entries

### Requirement 3

**User Story:** As a developer, I want the database schema to enforce one balance log entry per day, so that data integrity is maintained at the database level.

#### Acceptance Criteria

1. WHEN the database schema is migrated THEN the System SHALL add a unique constraint on the epoch_day column
2. WHEN migrating existing data with duplicate epoch_day values THEN the System SHALL retain only the entry with the highest id for each epoch_day
3. WHEN the migration completes THEN the System SHALL verify that no duplicate epoch_day values exist in the balance_log table
