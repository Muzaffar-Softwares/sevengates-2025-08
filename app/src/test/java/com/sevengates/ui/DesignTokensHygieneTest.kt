package com.sevengates.ui

import com.sevengates.ui.testing.assertNoInlineDpOrColors
import org.junit.jupiter.api.Test

class DesignTokensHygieneTest {
    @Test
    fun todayAndWeekScreens_useTokensForSpacingAndColors() {
        assertNoInlineDpOrColors(
            "app/src/main/java/com/sevengates/ui/TodayScreen.kt",
            "app/src/main/java/com/sevengates/ui/WeekScorecard.kt",
        )
    }
}
