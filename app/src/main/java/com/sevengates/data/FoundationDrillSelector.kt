package com.sevengates.data

/**
 * Selects the daily Foundation drills based on user's current level per category.
 *
 * The Foundation routine consists of exactly 7 drills (one per category) in a fixed order:
 * BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE
 */
object FoundationDrillSelector {
    /**
     * Fixed order of categories for the daily Foundation routine.
     * This order is based on the natural flow of a stability routine:
     * - Start with breathing to center and activate
     * - Balance and feet work while fresh
     * - Spine and scapular mobility
     * - Carries and hip-hinge as finishing strength work
     */
    val CATEGORY_ORDER: List<FoundationCategory> =
        listOf(
            FoundationCategory.BREATHING,
            FoundationCategory.BALANCE,
            FoundationCategory.FEET_TOES,
            FoundationCategory.SPINE,
            FoundationCategory.SCAPULAR,
            FoundationCategory.CARRIES,
            FoundationCategory.HIP_HINGE,
        )

    /**
     * Selects the drills for a day based on user's current level per category.
     *
     * @param levelByCategory Map of category to user's current level (1-3).
     *                        Missing categories default to level 1.
     * @return List of exactly 7 drills in CATEGORY_ORDER, each at the user's level for that category.
     */
    fun selectDrillsForDay(levelByCategory: Map<FoundationCategory, Int>): List<FoundationDrill> {
        return CATEGORY_ORDER.map { category ->
            val level = levelByCategory[category] ?: 1
            FoundationDrillLibrary.getDrillsForLevel(category, level)
        }
    }
}
