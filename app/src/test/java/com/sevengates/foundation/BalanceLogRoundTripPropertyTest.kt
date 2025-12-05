package com.sevengates.foundation

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.BalanceLogDao
import com.sevengates.db.BalanceLogEntity
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based test for Balance Log Round-Trip.
 *
 * **Feature: foundation-stability, Property 6: Balance Log Round-Trip**
 * **Validates: Requirements 3.3**
 *
 * *For any* valid BalanceLogEntity with leftSeconds in [0, 300], rightSeconds in [0, 300],
 * and a valid epochDay, inserting then querying by epochDay SHALL return an entity with
 * identical leftSeconds, rightSeconds, and epochDay values.
 */
@RunWith(RobolectricTestRunner::class)
class BalanceLogRoundTripPropertyTest {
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

    @Test
    fun `Property 6 - Balance Log Round-Trip - insert then query returns identical values`() =
        runTest {
            // Generators for valid input ranges
            val leftSecondsArb = Arb.int(0..300)
            val rightSecondsArb = Arb.int(0..300)
            // epochDay represents days since Unix epoch; use reasonable range for testing
            // Use unique epochDays to avoid conflicts between iterations
            var epochDayCounter = 0L

            checkAll(100, leftSecondsArb, rightSecondsArb) { leftSeconds, rightSeconds ->
                // Use unique epochDay for each iteration to avoid conflicts
                val epochDay = epochDayCounter++

                // Given a valid BalanceLogEntity
                val entity =
                    BalanceLogEntity(
                        epochDay = epochDay,
                        leftSeconds = leftSeconds,
                        rightSeconds = rightSeconds,
                    )

                // When upserting the entity
                dao.upsert(entity)

                // Then querying by epochDay should return identical values
                val retrieved = dao.getLogForDay(epochDay)

                retrieved shouldNotBe null
                retrieved!!.epochDay shouldBe epochDay
                retrieved.leftSeconds shouldBe leftSeconds
                retrieved.rightSeconds shouldBe rightSeconds
            }
        }
}
