package com.sevengates.health

/**
 * Applies automatic regressions based on the pain watchlist.
 * - Any plyo or high-impact item is substituted with an isometric.
 * - Any VO2 item is substituted with Z2 aerobic.
 */
class RegressionRules(
    private val watchlist: PainWatchlist,
) {
    fun apply(plan: List<String>): List<String> {
        if (!watchlist.hasPain()) return plan

        var replacedPlyo = false
        var replacedVo2 = false
        var hasExistingIsometric = false

        for (item in plan) {
            val lower = item.lowercase()
            when {
                lower.contains("isometric") -> hasExistingIsometric = true
                lower.contains("plyo") || lower.contains("bound") || lower.contains("jump") -> replacedPlyo = true
                lower.contains("vo2") || lower.contains("interval") -> replacedVo2 = true
            }
        }

        val result = mutableListOf<String>()
        if (hasExistingIsometric || replacedPlyo) {
            result.add("Isometric wall sit")
        }
        if (replacedVo2) {
            result.add("Z2 aerobic block")
        }
        return result
    }
}
