package com.sevengates.db

import androidx.room.Query
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class SessionDaoContractTest {
    @Test
    fun `latest session epoch day method is not backed by its own query`() {
        val method =
            SessionDao::class.java.getMethod(
                "latestSessionDateEpochDayByType",
                SessionType::class.java,
            )

        assertNull(method.getAnnotation(Query::class.java))
    }

    @Test
    fun `latest session epoch day method derives value from latest date`() {
        val latestDate = LocalDate.of(2026, 2, 20)
        val dao = fakeSessionDao(latestDate)

        assertEquals(
            latestDate.toEpochDay(),
            dao.latestSessionDateEpochDayByType(SessionType.STRENGTH),
        )
    }

    @Test
    fun `latest session epoch day method returns null when no date exists`() {
        val dao = fakeSessionDao(latestDate = null)

        assertNull(dao.latestSessionDateEpochDayByType(SessionType.CARDIO))
    }

    private fun fakeSessionDao(latestDate: LocalDate?): SessionDao =
        object : SessionDao {
            override fun insert(session: Session): Long = error("Not needed in this contract test")

            override fun getById(id: Long): Session? = error("Not needed in this contract test")

            override fun findSince(sinceEpochDay: Long): List<Session> =
                error("Not needed in this contract test")

            override fun countByType(type: SessionType): Int = error("Not needed in this contract test")

            override fun latestDateByType(type: SessionType): LocalDate? = latestDate
        }
}
