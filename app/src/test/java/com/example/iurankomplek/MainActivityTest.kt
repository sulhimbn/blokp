package com.example.iurankomplek

import android.os.Looper
import android.view.View
import android.widget.ProgressBar
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.iurankomplek.presentation.adapter.UserAdapter
import com.example.iurankomplek.ui.component.SearchFilterView
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * UI smoke tests for MainActivity. The end-to-end data loading and search-filter
 * behaviour is covered by FunctionalFlowTest (real ViewModel + MockWebServer).
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [33],
    application = BlokPApplication::class
)
class MainActivityTest {

    private fun createActivity(): MainActivity =
        Robolectric.buildActivity(MainActivity::class.java).setup().get()

    @Test
    fun `should inflate list recycler view progress bar and search filter`() {
        val activity = createActivity()

        assertNotNull("RecyclerView should be initialized", activity.findViewById<RecyclerView>(R.id.rv_users))
        assertNotNull("ProgressBar should be initialized", activity.findViewById<ProgressBar>(R.id.progressBar))
        assertNotNull("Search filter should be initialized", activity.findViewById<SearchFilterView>(R.id.searchFilterView))
    }

    @Test
    fun `should attach a UserAdapter to the recycler view`() {
        val activity = createActivity()
        val adapter = activity.findViewById<RecyclerView>(R.id.rv_users).adapter

        assertNotNull("RecyclerView should have an adapter", adapter)
        assertTrue("Adapter should be UserAdapter", adapter is UserAdapter)
    }

    @Test
    fun `should accept a search query without crashing`() {
        val activity = createActivity()
        val searchView = activity.findViewById<SearchFilterView>(R.id.searchFilterView)
        assertNotNull(searchView)

        searchView.setSearchQuery("john")
        repeat(20) { shadowOf(Looper.getMainLooper()).idle() }

        assertNotNull(activity.findViewById<RecyclerView>(R.id.rv_users).adapter)
    }

    @Test
    fun `should not be finishing after creation`() {
        val activity = createActivity()

        assertFalse("Activity should not be finishing", activity.isFinishing)
        assertTrue(
            "Activity should be created",
            activity.lifecycle.currentState.isAtLeast(Lifecycle.State.CREATED)
        )
    }
}