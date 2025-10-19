package com.sevengates.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EquipmentProfileDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: EquipmentProfileDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = db.equipmentProfileDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun crudOperations_preserveInventoryMetadata() =
        runTest {
            val createdAt = 1_701_000_000_000L
            val firstId =
                dao.upsert(
                    EquipmentProfileEntity(
                        name = "Home",
                        location = "Home",
                        items = listOf("dumbbells", "bodyweight"),
                        dumbbellMaxKg = 20f,
                        platesKg = emptyList(),
                        createdAtEpochMillis = createdAt,
                        updatedAtEpochMillis = createdAt,
                    ),
                )

            val stored = dao.observeAll().first()
            assertEquals(1, stored.size)
            val profile = stored.first()
            assertEquals(firstId, profile.id)
            assertEquals(listOf("bodyweight", "dumbbells"), profile.items.sorted())
            assertEquals(20f, profile.dumbbellMaxKg)

            val updatedAt = createdAt + 86_400_000L
            dao.upsert(
                profile.copy(
                    name = "Home setup",
                    items = listOf("dumbbells", "bodyweight", "bands"),
                    platesKg = listOf(20f, 10f),
                    updatedAtEpochMillis = updatedAt,
                ),
            )

            val byLocation = dao.observeByLocation("Home").first()
            assertEquals(1, byLocation.size)
            val updated = byLocation.first()
            assertEquals("Home setup", updated.name)
            assertEquals(listOf("bands", "bodyweight", "dumbbells"), updated.items.sorted())
            assertEquals(listOf(10f, 20f), updated.platesKg.sorted())

            dao.delete(updated)
            val afterDelete = dao.observeAll().first()
            assertTrue(afterDelete.isEmpty())
        }
}
