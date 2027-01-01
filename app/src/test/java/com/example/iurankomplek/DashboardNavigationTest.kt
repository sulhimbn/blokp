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

/**
 * Robolectric functional coverage for the dashboard quick actions.
 * Verifies that every quick-action button navigates to the intended screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DashboardNavigationTest {

    @Test
    fun quickActionsNavigateToExpectedActivities() {
        val cases = listOf(
            R.id.btnViewUsers to MainActivity::class.java,
            R.id.btnViewReports to LaporanActivity::class.java,
            R.id.btnMakePayment to PaymentActivity::class.java,
            R.id.btnViewAnnouncements to CommunicationActivity::class.java,
            R.id.btnViewTransactions to TransactionHistoryActivity::class.java,
            R.id.btnViewVendors to VendorManagementActivity::class.java
        )

        for ((buttonId, expected) in cases) {
            // A fresh activity per click keeps each shadow isolated.
            val activity = Robolectric.buildActivity(DashboardActivity::class.java).setup().get()

            activity.findViewById<View>(buttonId).performClick()

            val nextIntent = Shadows.shadowOf(activity).nextStartedActivity
            assertNotNull("Click should start an activity", nextIntent)
            assertEquals(
                "Dashboard button $buttonId should open ${expected.simpleName}",
                expected.name,
                nextIntent.component?.className
            )

            activity.finish()
        }
    }

    @Test
    fun dashboardRendersWithoutCrash() {
        val activity = Robolectric.buildActivity(DashboardActivity::class.java).setup().get()

        assertNotNull(activity.application)
        assertNotNull(activity.findViewById<View>(R.id.tvTotalDue))
        assertNotNull(activity.findViewById<View>(R.id.tvTotalCollected))
        assertNotNull(activity.findViewById<View>(R.id.tvBalance))
        assertNotNull(activity.findViewById<View>(R.id.tvUnreadAnnouncements))
        assertNotNull(activity.findViewById<View>(R.id.tvUnreadMessages))
    }
}