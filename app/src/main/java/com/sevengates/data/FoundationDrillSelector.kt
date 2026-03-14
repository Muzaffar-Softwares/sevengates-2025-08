package com.sevengates.data

/**
 * Selects Foundation drills based on the user's current level per category and context.
 */
enum class FoundationPlanMode {
    DAILY_PRIMER,
    RECOVERY_SUPPORT,
    UPPER_BODY_PRIMER,
    LOWER_BODY_PRIMER,
}

object FoundationDrillSelector {
    /**
     * Prioritized category order for each Foundation mode.
     */
    private val categoryOrderByMode: Map<FoundationPlanMode, List<FoundationCategory>> =
        mapOf(
            FoundationPlanMode.DAILY_PRIMER to
                listOf(
                    FoundationCategory.HIP_HINGE,
                    FoundationCategory.BALANCE,
                    FoundationCategory.SPINE,
                ),
            FoundationPlanMode.RECOVERY_SUPPORT to
                listOf(
                    FoundationCategory.BREATHING,
                    FoundationCategory.SPINE,
                    FoundationCategory.BALANCE,
                ),
            FoundationPlanMode.UPPER_BODY_PRIMER to
                listOf(
                    FoundationCategory.SCAPULAR,
                    FoundationCategory.SPINE,
                    FoundationCategory.BALANCE,
                ),
            FoundationPlanMode.LOWER_BODY_PRIMER to
                listOf(
                    FoundationCategory.HIP_HINGE,
                    FoundationCategory.BALANCE,
                    FoundationCategory.FEET_TOES,
                ),
        )

    /**
     * Selects the Foundation drills for the requested context.
     *
     * @param levelByCategory Map of category to user's current level (1-3).
     *                        Missing categories default to level 1.
     * @param mode Controls whether the user sees the default primer, recovery support,
     *             or a more session-specific upper/lower emphasis.
     * @return List of prioritized drills for the requested mode.
     */
    fun selectDrillsForDay(
        levelByCategory: Map<FoundationCategory, Int>,
        mode: FoundationPlanMode = FoundationPlanMode.DAILY_PRIMER,
    ): List<FoundationDrill> {
        val categoryOrder = categoryOrderByMode.getValue(mode)
        return categoryOrder.map { category ->
            val level = levelByCategory[category] ?: 1
            FoundationDrillLibrary.getDrillsForLevel(category, level)
        }
    }
}
