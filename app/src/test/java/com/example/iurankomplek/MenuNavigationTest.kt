package com.example.iurankomplek

import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class MenuNavigationTest {

    @Test
    fun allMenuButtonsNavigateToExpectedActivities() {
        val cases = listOf(
            R.id.cdMenu1 to MainActivity::class.java,
            R.id.cdMenu2 to LaporanActivity::class.java,
            R.id.cdMenu3 to CommunicationActivity::class.java,
            R.id.cdMenu4 to PaymentActivity::class.java
        )

        for ((buttonId, expected) in cases) {
            // A fresh activity per click keeps each shadow isolated.
            val activity = Robolectric.buildActivity(MenuActivity::class.java).setup().get()

            activity.findViewById<View>(buttonId).performClick()

            val nextIntent = Shadows.shadowOf(activity).nextStartedActivity
            assertNotNull("Click should start an activity", nextIntent)
            assertEquals(
                "Menu button $buttonId should open ${expected.simpleName}",
                expected.name,
                nextIntent.component?.className
            )

            activity.finish()
        }
    }

    @Test
    fun menuActivityRendersWithoutCrash() {
        val activity = Robolectric.buildActivity(MenuActivity::class.java).setup().get()

        assertNotNull(activity.application)
        assertNotNull(activity.findViewById<View>(android.R.id.content))
    }
}
