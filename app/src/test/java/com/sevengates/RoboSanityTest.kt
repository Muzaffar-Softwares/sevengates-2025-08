package com.sevengates

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class RoboSanityTest {
    @Test
    fun `application context is available`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertNotNull(app)
    }
}
