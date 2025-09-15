package com.sevengates.health

data class FieldTest(
    val name: String,
    val scheduledMonth: String,
)

interface FieldTestsRepo {
    fun upcoming(): List<FieldTest>

    fun upsertAll(tests: List<FieldTest>)
}

class FieldTestsScheduler(
    private val repo: FieldTestsRepo,
) {
    fun ensureMonthlyPlan() {
        if (repo.upcoming().isNotEmpty()) return
        val tests =
            listOf(
                FieldTest("3-min pace", currentMonth()),
                FieldTest("30s sit-to-stand", currentMonth()),
                FieldTest("10s ankle pogos", currentMonth()),
            )
        repo.upsertAll(tests)
    }

    fun getUpcoming(): List<FieldTest> = repo.upcoming()

    private fun currentMonth(): String {
        val now = java.time.LocalDate.now()
        return "%04d-%02d".format(now.year, now.monthValue)
    }

    companion object {
        fun inMemory(): FieldTestsScheduler {
            val mem =
                object : FieldTestsRepo {
                    private val items = mutableListOf<FieldTest>()

                    override fun upcoming(): List<FieldTest> = items.toList()

                    override fun upsertAll(tests: List<FieldTest>) {
                        items.clear()
                        items.addAll(tests)
                    }
                }
            return FieldTestsScheduler(mem)
        }
    }
}
