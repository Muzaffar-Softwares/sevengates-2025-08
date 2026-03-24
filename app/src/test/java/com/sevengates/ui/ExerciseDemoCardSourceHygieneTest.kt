package com.sevengates.ui

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class ExerciseDemoCardSourceHygieneTest {
    @Test
    fun exerciseDemoVideo_usesApplicationContextForExoPlayer() {
        val moduleRoot = File(".").canonicalFile
        val repoRoot = moduleRoot.parentFile ?: moduleRoot
        val content =
            File(repoRoot, "app/src/main/java/com/sevengates/ui/ExerciseDemoCard.kt").readText()
        val videoBlock =
            Regex(
                """private fun ExerciseDemoVideo\(demo: ExerciseDemoAsset\) \{(?s)(.*?)\n\}""",
            ).find(content)?.groupValues?.get(1)

        assertTrue(
            videoBlock != null,
            "ExerciseDemoVideo should be present in ExerciseDemoCard.kt",
        )
        assertTrue(
            videoBlock!!.contains("LocalContext.current.applicationContext"),
            "ExerciseDemoVideo should use LocalContext.current.applicationContext for ExoPlayer.Builder",
        )
    }
}
