package com.sevengates.ui

import com.sevengates.ui.testing.assertIconsHaveContentDescriptions
import org.junit.jupiter.api.Test

class IconContentDescriptionTest {
    @Test
    fun iconsProvideContentDescriptions() {
        assertIconsHaveContentDescriptions(
            "app/src/main/java/com/sevengates/ui/TodayScreen.kt",
            "app/src/main/java/com/sevengates/ui/WeekScorecard.kt",
        )
    }
}
