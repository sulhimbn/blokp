package com.example.iurankomplek

import android.widget.ProgressBar
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.iurankomplek.presentation.adapter.UserAdapter
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Smoke tests for the launcher screen's UI wiring.
 *
 * The activity is Hilt-injected; these tests verify the layout and adapter are
 * wired correctly without replacing the ViewModel, which keeps the test focused
 * on UI construction rather than duplicating view-model coverage.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class MainActivityTest {

    @Test
    fun `activity initializes user list recycler view and adapter`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()

        val recyclerView = activity.findViewById<RecyclerView>(R.id.rv_users)
        val progressBar = activity.findViewById<ProgressBar>(R.id.progressBar)

        assertNotNull("RecyclerView should be initialized", recyclerView)
        assertNotNull("ProgressBar should be initialized", progressBar)
        assertNotNull("RecyclerView adapter should be set", recyclerView.adapter)
        assertTrue("Adapter should be UserAdapter", recyclerView.adapter is UserAdapter)
        assertTrue(
            "Activity should be created",
            activity.lifecycle.currentState.isAtLeast(Lifecycle.State.CREATED)
        )

        activity.finish()
    }
}