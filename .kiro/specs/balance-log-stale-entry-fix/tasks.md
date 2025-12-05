# Implementation Plan

- [x] 1. Update BalanceLogDao query ordering





  - [x] 1.1 Add ORDER BY id DESC to getLogForDay query


    - Modify the `@Query` annotation to include `ORDER BY id DESC`
    - This ensures the most recent entry is returned even if duplicates exist
    - _Requirements: 1.1, 1.2_

  - [x] 1.2 Write property test for latest entry returned

    - **Property 1: Latest Entry Returned**
    - **Validates: Requirements 1.1, 1.2**

- [x] 2. Update BalanceLogEntity with unique constraint





  - [x] 2.1 Add unique constraint to epoch_day index


    - Change `indices = [Index(value = ["epoch_day"])]` to `indices = [Index(value = ["epoch_day"], unique = true)]`
    - _Requirements: 3.1_

- [x] 3. Replace insert with upsert in BalanceLogDao




  - [x] 3.1 Change @Insert to @Upsert annotation


    - Replace `@Insert suspend fun insert(entry: BalanceLogEntity)` with `@Upsert suspend fun upsert(entry: BalanceLogEntity)`
    - Room's @Upsert handles insert-or-update based on unique constraint conflicts
    - _Requirements: 2.1, 2.2_
  - [x] 3.2 Write property test for upsert round-trip







    - **Property 2: Upsert Round-Trip**
    - **Validates: Requirements 2.1, 2.2**


  - [x] 3.3 Write property test for upsert ID preservation




    - **Property 3: Upsert ID Preservation**
    - **Validates: Requirements 2.3**
-

- [x] 4. Create migration 15 to 16




  - [x] 4.1 Add migration15To16 function to Migrations.kt


    - Create new table with unique index on epoch_day
    - Copy data keeping only highest id per epoch_day using `SELECT MAX(id) FROM balance_log GROUP BY epoch_day`
    - Drop old table and rename new table
    - _Requirements: 3.1, 3.2, 3.3_
  - [x] 4.2 Register migration in AppDatabase


    - Add `migration15To16()` to `allMigrations()` array
    - Update database version from 15 to 16
    - _Requirements: 3.1_
  - [x] 4.3 Write migration test for deduplication


    - Test migration with duplicate epoch_day entries
    - Verify only highest-id entries remain after migration
    - _Requirements: 3.2, 3.3_

- [x] 5. Update callers to use upsert





  - [x] 5.1 Update FoundationProgressService to use upsert


    - Change `balanceLogDao.insert(entry)` to `balanceLogDao.upsert(entry)`
    - _Requirements: 2.1, 2.2_
-

- [x] 6. Checkpoint - Ensure all tests pass




  - Ensure all tests pass, ask the user if questions arise.
-
- [x] 7. Export updated Room schema

- [x] 7. Export updated Room schema



  - [x] 7.1 Run build to generate schema JSON


    - Run `./gradlew assembleDebug` to generate `app/schemas/com.sevengates.db.AppDatabase/16.json`
    - Verify schema shows unique index on epoch_day
    - _Requirements: 3.1_

- [x] 8. Final Checkpoint - Ensure all tests pass







  - Ensure all tests pass, ask the user if questions arise.
