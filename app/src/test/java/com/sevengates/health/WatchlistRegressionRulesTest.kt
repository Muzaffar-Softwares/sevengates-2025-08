package com.sevengates.health

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WatchlistRegressionRulesTest {
    @Test
    fun test_painTriggersRegressionSubstitutions() {
        val watchlist = PainWatchlist(setOf("knee"))
        val rules = RegressionRules(watchlist)

        val plan = listOf("Plyo L4 bounds", "VO2 intervals", "Isometric wall sit")
        val regressed = rules.apply(plan)

        assertEquals(listOf("Isometric wall sit", "Z2 aerobic block"), regressed)
    }
}
