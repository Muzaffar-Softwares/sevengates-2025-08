package com.sevengates

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.robolectric.annotation.Config

@Config(sdk = [33])
class RoboSanityTest {
    @Test
    fun `application context is available`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertNotNull(app)
    }
}
