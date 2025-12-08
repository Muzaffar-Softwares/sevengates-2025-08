# Metrics Agent Guide

## Package Identity
- Metrics/analytics logging and aggregation for the app (event logging, retention metrics).
- Goal: consistent event naming, throttling, and storage without leaking PII.

## Setup & Run
- Lint/analysis: `./gradlew ktlintCheck detekt`
- Unit/Robolectric (for metrics logic): `./gradlew testDebugUnitTest`

## Patterns & Conventions
- Event logging contracts: see `EventLogger.kt` (interface) and `RoomEventLogger.kt` (persistence). Keep domain-neutral payloads.
- Aggregations: `RetentionAggregator.kt` shows how to compute retention metrics; keep deterministic and testable.
- Avoid hardcoding identifiers; centralize event names and properties where possible.
- Do not log sensitive data; keep payloads minimal and typed.

## Touch Points / Key Files
- Logger contract: `EventLogger.kt`
- Persistent logger: `RoomEventLogger.kt`
- Aggregation: `RetentionAggregator.kt`

## JIT Index Hints
- Find event logging: `rg -n "EventLogger" app/src/main/java`
- Find metrics code: `rg -n "metrics" app/src/main/java`
- Find tests (if added): `rg -n "metrics" app/src/test/java`

## Common Gotchas
- No PII or secrets in events; scrub/omit sensitive fields.
- Keep event schemas stable; version when making breaking changes.
- Ensure logging does not block UI threads; offload heavy work.

## Pre-PR Checks (metrics scope)
- `./gradlew ktlintCheck detekt testDebugUnitTest`
