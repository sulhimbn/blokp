package com.example.iurankomplek

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        //
        // NOTE: app/build.gradle sets applicationId "com.example.blokp" while the Kotlin
        // namespace is com.example.iurankomplek. InstrumentationRegistry.targetContext
        // uses the applicationId, not the namespace, so the old assertion here would fail.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.blokp", appContext.packageName)
    }
}