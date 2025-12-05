package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.kotest.property.Arb
import io.kotest.property.RandomSource
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based tests for BalanceLogDao.
 * Tests correctness properties defined in the balance-log-stale-entry-fix design document.
 */
@RunWith(RobolectricTestRunner::class)
class BalanceLogDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: BalanceLogDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.balanceLogDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    /**
     * **Feature: balance-log-stale-entry-fix, Property 1: Latest Entry Returned**
     *
     * *For any* valid BalanceLogEntity with epochDay E, leftSeconds L, and rightSeconds R,
     * upserting then querying by epochDay SHALL return an entity with the correct values.
     *
     * Note: With the unique constraint on epoch_day, there can only be one entry per day.
     * The ORDER BY id DESC in the query serves as a safety net for any legacy data that
     * might have duplicates before migration.
     *
     * **Validates: Requirements 1.1, 1.2**
     */
    @Test
    fun property1_getLogForDay_returnsEntryWithHighestId() =
        runTest {
            // Generator constraints:
            // - epochDay: positive long representing days since Unix epoch (reasonable range)
            // - leftSeconds/rightSeconds: positive integers representing balance duration (0-300 seconds is realistic)
            val epochDayArb = Arb.long(min = 18000L, max = 25000L) // ~2019-2038 range
            val secondsArb = Arb.int(min = 0, max = 300)
            val rs = RandomSource.default()

            checkAll(100, epochDayArb) { epochDay ->
                // Clear database for each iteration
                db.clearAllTables()

                // Generate random values
                val leftSeconds = secondsArb.sample(rs).value
                val rightSeconds = secondsArb.sample(rs).value

                // Upsert an entry
                val entry =
                    BalanceLogEntity(
                        epochDay = epochDay,
                        leftSeconds = leftSeconds,
                        rightSeconds = rightSeconds,
                    )
                dao.upsert(entry)

                // Query using the DAO method
                val result = dao.getLogForDay(epochDay)

                // Assert: the returned entry should have the correct values
                assertNotNull("Result should not be null for epoch_day with entry", result)
                assertEquals("epochDay should match", epochDay, result!!.epochDay)
                assertEquals("leftSeconds should match", leftSeconds, result.leftSeconds)
                assertEquals("rightSeconds should match", rightSeconds, result.rightSeconds)
            }
        }

    /**
     * **Feature: balance-log-stale-entry-fix, Property 2: Upsert Round-Trip**
     *
     * *For any* valid BalanceLogEntity with epochDay E, leftSeconds L, and rightSeconds R:
     * - If no entry exists for epoch_day E, upserting SHALL create a new entry
     * - If an entry already exists for epoch_day E, upserting SHALL update that entry with the new L and R values
     * - Querying by epoch_day E after upsert SHALL return an entity with leftSeconds = L and rightSeconds = R
     *
     * **Validates: Requirements 2.1, 2.2**
     */
    @Test
    fun property2_upsert_roundTrip() =
        runTest {
            // Generator constraints:
            // - epochDay: positive long representing days since Unix epoch (reasonable range)
            // - leftSeconds/rightSeconds: positive integers representing balance duration (0-300 seconds is realistic)
            val epochDayArb = Arb.long(min = 18000L, max = 25000L) // ~2019-2038 range
            val secondsArb = Arb.int(min = 0, max = 300)
            val rs = RandomSource.default()

            checkAll(100, epochDayArb) { epochDay ->
                // Clear database for each iteration
                db.clearAllTables()

                // Generate random values for first insert
                val leftSeconds1 = secondsArb.sample(rs).value
                val rightSeconds1 = secondsArb.sample(rs).value

                // First upsert: should create a new entry (no existing entry for this epoch_day)
                val entry1 =
                    BalanceLogEntity(
                        epochDay = epochDay,
                        leftSeconds = leftSeconds1,
                        rightSeconds = rightSeconds1,
                    )
                dao.upsert(entry1)

                // Query and verify the entry was created with correct values
                val result1 = dao.getLogForDay(epochDay)
                assertNotNull("Entry should exist after first upsert", result1)
                assertEquals("leftSeconds should match after first upsert", leftSeconds1, result1!!.leftSeconds)
                assertEquals(
                    "rightSeconds should match after first upsert",
                    rightSeconds1,
                    result1.rightSeconds,
                )

                // Generate different random values for update
                val leftSeconds2 = secondsArb.sample(rs).value
                val rightSeconds2 = secondsArb.sample(rs).value

                // Second upsert: should update the existing entry
                val entry2 =
                    BalanceLogEntity(
                        epochDay = epochDay,
                        leftSeconds = leftSeconds2,
                        rightSeconds = rightSeconds2,
                    )
                dao.upsert(entry2)

                // Query and verify the entry was updated with new values
                val result2 = dao.getLogForDay(epochDay)
                assertNotNull("Entry should exist after second upsert", result2)
                assertEquals("leftSeconds should match after second upsert", leftSeconds2, result2!!.leftSeconds)
                assertEquals(
                    "rightSeconds should match after second upsert",
                    rightSeconds2,
                    result2.rightSeconds,
                )
            }
        }

    /**
     * **Feature: balance-log-stale-entry-fix, Property 3: Upsert ID Preservation**
     *
     * *For any* existing BalanceLogEntity with id I and epoch_day E, upserting a new entry
     * with the same epoch_day E SHALL preserve the original id I (the row is updated, not replaced).
     *
     * **Validates: Requirements 2.3**
     */
    @Test
    fun property3_upsert_preservesOriginalId() =
        runTest {
            // Generator constraints:
            // - epochDay: positive long representing days since Unix epoch (reasonable range)
            // - leftSeconds/rightSeconds: positive integers representing balance duration (0-300 seconds is realistic)
            val epochDayArb = Arb.long(min = 18000L, max = 25000L) // ~2019-2038 range
            val secondsArb = Arb.int(min = 0, max = 300)
            val rs = RandomSource.default()

            checkAll(100, epochDayArb) { epochDay ->
                // Clear database for each iteration
                db.clearAllTables()

                // Generate random values for first insert
                val leftSeconds1 = secondsArb.sample(rs).value
                val rightSeconds1 = secondsArb.sample(rs).value

                // First upsert: creates a new entry with auto-generated id
                val entry1 =
                    BalanceLogEntity(
                        epochDay = epochDay,
                        leftSeconds = leftSeconds1,
                        rightSeconds = rightSeconds1,
                    )
                dao.upsert(entry1)

                // Get the original id
                val result1 = dao.getLogForDay(epochDay)
                assertNotNull("Entry should exist after first upsert", result1)
                val originalId = result1!!.id

                // Generate different random values for update
                val leftSeconds2 = secondsArb.sample(rs).value
                val rightSeconds2 = secondsArb.sample(rs).value

                // Second upsert: should update the existing entry, preserving the original id
                val entry2 =
                    BalanceLogEntity(
                        epochDay = epochDay,
                        leftSeconds = leftSeconds2,
                        rightSeconds = rightSeconds2,
                    )
                dao.upsert(entry2)

                // Query and verify the id was preserved
                val result2 = dao.getLogForDay(epochDay)
                assertNotNull("Entry should exist after second upsert", result2)
                assertEquals("Original id should be preserved after upsert", originalId, result2!!.id)
            }
        }
}
