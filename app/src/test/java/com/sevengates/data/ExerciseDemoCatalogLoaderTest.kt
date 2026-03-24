package com.sevengates.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseDemoCatalogLoaderTest {
    private val loader = ExerciseDemoCatalogLoader()

    @Test
    fun `parse returns foundation and strength demo entries`() {
        val catalog =
            loader.parse(
                """
                {
                  "foundation": [
                    {
                      "key": "hiphinge_l1",
                      "title": "Step-Down",
                      "videoAssetPath": "exercise_demos/foundation/hiphinge_l1.mp4",
                      "posterAssetPath": "exercise_demos/foundation/hiphinge_l1.png",
                      "whatToNotice": "Hips move back and the stance leg controls the descent.",
                      "loopByDefault": true
                    }
                  ],
                  "strength": [
                    {
                      "key": "trap-bar-deadlift",
                      "title": "Trap-bar Deadlift",
                      "whatToNotice": "Brace and push the floor away.",
                      "loopByDefault": false
                    }
                  ]
                }
                """.trimIndent(),
            )

        val foundation = catalog.foundationById.getValue("hiphinge_l1")
        val strength = catalog.strengthBySlug.getValue("trap-bar-deadlift")

        assertEquals("Step-Down", foundation.title)
        assertEquals("exercise_demos/foundation/hiphinge_l1.mp4", foundation.videoAssetPath)
        assertEquals("exercise_demos/foundation/hiphinge_l1.png", foundation.posterAssetPath)
        assertEquals("Trap-bar Deadlift", strength.title)
        assertFalse(strength.loopByDefault)
    }

    @Test
    fun `demoForExerciseName normalizes strength exercise names into slugs`() {
        val catalog =
            ExerciseDemoCatalog(
                foundationById = emptyMap(),
                strengthBySlug =
                    mapOf(
                        "bench-press" to
                            ExerciseDemoAsset(
                                key = "bench-press",
                                title = "Bench Press",
                                whatToNotice = "Shoulders stay packed and wrists stacked.",
                            ),
                    ),
            )

        val match = catalog.demoForExerciseName("Bench Press")

        assertEquals("bench-press", match?.key)
    }

    @Test
    fun `parse allows metadata-only entries without media paths`() {
        val catalog =
            loader.parse(
                """
                {
                  "foundation": [],
                  "strength": [
                    {
                      "key": "bodyweight-row",
                      "title": "Bodyweight Row",
                      "whatToNotice": "Keep ribs down and pull elbows toward your pockets."
                    }
                  ]
                }
                """.trimIndent(),
            )

        val rowDemo = catalog.demoForExerciseName("Bodyweight Row")

        assertNull(rowDemo?.videoAssetPath)
        assertNull(rowDemo?.posterAssetPath)
        assertEquals(
            "Keep ribs down and pull elbows toward your pockets.",
            rowDemo?.whatToNotice,
        )
    }
}
