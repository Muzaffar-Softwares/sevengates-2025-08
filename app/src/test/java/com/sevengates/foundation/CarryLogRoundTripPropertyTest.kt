package com.sevengates.foundation

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.CarryLogDao
import com.sevengates.db.CarryLogEntity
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
 * Property-based test for Carry Log Round-Trip.
 *
 * **Feature: foundation-level-advancement-fix, Property 7: Carry Log Round-Trip**
 * **Validates: Requirements 5.3**
 *
 * *For any* valid carry weight and epochDay, logging the carry then querying the log
 * for that day SHALL return the same weight.
 */
@RunWith(RobolectricTestRunner::class)
class CarryLogRoundTripPropertyTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: CarryLogDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.carryLogDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `Property 7 - Carry Log Round-Trip - upsert then query returns identical values`() =
        runTest {
            // Generator for valid carry weight range [0, 500] as per Requirements 5.2
            val weightLbsArb = Arb.int(0..500)
            // Use unique epochDays to avoid conflicts between iterations
            var epochDayCounter = 0L

            checkAll(100, weightLbsArb) { weightLbs ->
                // Use unique epochDay for each iteration to avoid conflicts
                val epochDay = epochDayCounter++

                // Given a valid CarryLogEntity
                val entity =
                    CarryLogEntity(
                        epochDay = epochDay,
                        weightLbs = weightLbs,
                    )

                // When upserting the entity
                dao.upsert(entity)

                // Then querying by epochDay should return identical values
                val retrieved = dao.getLogForDay(epochDay)

                retrieved shouldNotBe null
                retrieved!!.epochDay shouldBe epochDay
                retrieved.weightLbs shouldBe weightLbs
            }
        }
}
