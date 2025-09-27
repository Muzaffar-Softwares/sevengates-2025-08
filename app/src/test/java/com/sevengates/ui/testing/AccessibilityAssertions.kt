package com.sevengates.ui.testing

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionCollection
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue

fun SemanticsNodeInteraction.assertMinTouchTarget(minSize: Dp = 48.dp) {
    assertWidthIsAtLeast(minSize)
    assertHeightIsAtLeast(minSize)
}

fun SemanticsNodeInteractionCollection.assertAllMinTouchTarget(minSize: Dp = 48.dp) {
    val nodes = fetchSemanticsNodes()
    assertTrue("Expected at least one interactive node but none were found.", nodes.isNotEmpty())
    nodes.indices.forEach { index ->
        this[index].assertMinTouchTarget(minSize)
    }
}
