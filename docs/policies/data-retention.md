# Data Retention & Deletion

Current as of Milestone 10. SevenDomains stores all data locally; there is no cloud sync or account system yet. This document tracks what we retain, for how long, and how to honor user deletion requests.

## Stored Data
| Category | Storage | Notes |
| --- | --- | --- |
| Training sessions | Room (`sessions`, `strength_sets`) | Includes per-set info, readiness flags, and completion timestamps. |
| Movement snacks | Room (`movement_snacks`) | Keeps scheduled + completed timestamps for adherence trends. |
| Daily logs | Room (`day_logs`) | Protein, creatine, and optional sleep duration feed readiness. |
| Sharpness | Room (`sharpness`) | Balance/reaction history with date indices. |
| Analytics events | Room (`analytics_events`) | Activation/session/Green Week events; local-only until sync ships. |
| Tendon program state | Derived | Stored indirectly via session metadata and tendon planner progression. |
| Health trends | In-memory/domain | Calculated from Room + HealthConnect fixtures; no persistent storage yet. |

No PII beyond optional health telemetry (sleep minutes) is captured. All identifiers are local to the device.

## Retention Policy
- **Default retention:** Until the user explicitly clears data; there is no background purge yet.
- **Analytics events:** Keep at most 90 days locally once sync arrives (TODO). For now, the table grows until cleared.
- **Fixtures/logs:** Test fixtures live under `app/tests/fixtures/**` and must avoid real user data.

## Deletion Paths
1. **Planned in-app action:** expose a “Delete all data” entry in Settings that calls `AppDatabase.clearAllTables()` and clears preferences once they exist.
2. **Developer script (temporary):**
   ```kotlin
   DatabaseProvider.get(context).clearAllTables()
   // TODO: clear SharedPreferences / DataStore when introduced
   ```
3. **Android OS:** users can clear app storage via system settings; document this in user-facing FAQs.

After deletion, re-run onboarding to rebuild derived budgets. Ensure sync (once implemented) deletes the corresponding server records before acknowledging completion.

## Auditing & Compliance
- Log every deletion request (local or remote) via analytics so we can prove compliance.
- When sync/auth land, extend this doc with retention windows per data class and link to backend policies.
- Revisit this document before Milestone 12 to integrate cloud retention guarantees.
