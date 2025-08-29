package com.sevengates.fixtures

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class FixtureLoaderTest {
    @Test
    fun `loads text fixture from app tests fixtures`() {
        val loader = FixtureLoader()
        val text = loader.loadText("users/sample_user.json")
        // crude check
        assertEquals(true, text.contains("\"name\": \"Alice\""))
    }

    @Test
    fun `throws for missing fixture`() {
        val loader = FixtureLoader()
        assertThrows(IllegalArgumentException::class.java) {
            loader.loadText("missing/does_not_exist.json")
        }
    }
}
