package com.example.iurankomplek

import android.os.SystemClock
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.contrib.SwipeRefreshLayoutActions
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.utils.CacheManager
import com.google.gson.Gson
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.junit.After
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.reflect.Modifier
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Instrumented tests for MainActivity's real user flows:
 *  - loading the user list from the network and rendering it
 *  - showing the loading indicator until the request completes
 *  - handling a server error (dismiss loading, leave the list empty)
 *  - search filtering
 *  - scrolling a long list
 *  - swipe refresh reloading the list
 *
 * All traffic is served by a local MockWebServer. The app's [ApiConfig] caches a
 * Retrofit/ApiService in a private field, so the test replaces that cached instance
 * with a Retrofit pointed at the mock server. No production code is modified.
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class MainActivityEspressoTest {

    private val gson = Gson()

    private lateinit var mockWebServer: MockWebServer

    private val currentUsers = AtomicReference<List<DataItem>>(emptyList())

    private var scenario: ActivityScenario<MainActivity>? = null

    companion object {
        private lateinit var sharedServer: MockWebServer

        @JvmStatic
        @BeforeClass
        fun startSharedServer() {
            sharedServer = MockWebServer()
            sharedServer.start()
        }

        @JvmStatic
        @AfterClass
        fun stopSharedServer() {
            sharedServer.shutdown()
        }
    }

    @Volatile
    private var holdMode = false

    @Volatile
    private var holdStatusCode = 200

    @Volatile
    private var lastResponseCode = 0

    @Volatile
    private var holdGate: CountDownLatch? = null

    private val usersPath = "/users"

    @Before
    fun setUp() {
        holdMode = false
        holdStatusCode = 200
        lastResponseCode = 0
        holdGate?.countDown()
        holdGate = null

        mockWebServer = sharedServer
        mockWebServer.setDispatcher(object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (request.path != usersPath) {
                    return MockResponse().setResponseCode(404)
                }
                if (holdMode) {
                    val gate = holdGate ?: return MockResponse().setResponseCode(500)
                    // Bounded so a leaked gate cannot hang the server thread.
                    if (!gate.await(20, TimeUnit.SECONDS)) {
                        return MockResponse().setResponseCode(500)
                    }
                }
                lastResponseCode = holdStatusCode
                return MockResponse()
                    .setResponseCode(holdStatusCode)
                    .setHeader("Content-Type", "application/json")
                    .setBody(gson.toJson(UserResponse(data = currentUsers.get())))
            }
        })
        // Drop requests recorded by a previous test so request assertions stay per-test.
        while (mockWebServer.takeRequest(100, TimeUnit.MILLISECONDS) != null) {
            // Drain stale requests.
        }

        // The repository caches users for 5 minutes in a process-wide singleton.
        CacheManager.getInstance().clearSync()

        // Replace ApiConfig's cached ApiService (private field) with a mock-backed Retrofit.
        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        replaceApiService(retrofit.create(ApiService::class.java))

        currentUsers.set(twoUsers())
    }

    @After
    fun tearDown() {
        holdGate?.countDown()
        holdGate = null
        holdMode = false
        closeScenario()
    }

    // ---------------------------------------------------------------------
    // Tests
    // ---------------------------------------------------------------------

    @Test
    fun mainActivity_loadsUsersAndShowsThem() {
        currentUsers.set(twoUsers())
        launchMainActivity()
        try {
            awaitUsersRequest()
            waitForRecyclerViewItems(2)
            waitForText("John Doe")
            waitForText("Jane Smith")
        } finally {
            closeScenario()
        }
    }

    @Test
    fun mainActivity_showsLoadingUntilUsersArrive() {
        currentUsers.set(twoUsers())
        holdMode = true
        holdStatusCode = 200
        holdGate = CountDownLatch(1)
        launchMainActivity()
        try {
            awaitUsersRequest()
            // The request is still in flight, so the loading indicator must be visible.
            waitForProgressVisibility(View.VISIBLE)

            holdGate?.countDown()
            holdGate = null

            waitForRecyclerViewItems(2)
            waitForText("John Doe")
        } finally {
            holdGate?.countDown()
            closeScenario()
        }
    }

    @Test
    fun mainActivity_handlesServerError() {
        currentUsers.set(twoUsers())
        holdMode = true
        holdStatusCode = 400 // non-retryable, so the test fails fast instead of backing off
        holdGate = CountDownLatch(1)
        launchMainActivity()
        try {
            awaitUsersRequest()
            waitForProgressVisibility(View.VISIBLE)

            holdGate?.countDown()
            holdGate = null

            waitForProgressVisibility(View.GONE, 10_000)
            assertEquals(400, lastResponseCode)
            // MainActivity shows a Toast on error and does not keep stale rows; the list
            // starts empty, so the adapter must still be empty after the failure.
            waitForRecyclerViewItems(0)
        } finally {
            holdGate?.countDown()
            closeScenario()
        }
    }

    @Test
    fun mainActivity_filtersUsersWhenSearchQueryIsEntered() {
        currentUsers.set(twoUsers())
        launchMainActivity()
        try {
            awaitUsersRequest()
            waitForRecyclerViewItems(2)

            onView(withId(R.id.searchInput)).perform(click(), typeText("Jane"))
            Espresso.closeSoftKeyboard()

            waitForRecyclerViewItems(1)
            waitForText("Jane Smith")
            waitForViewVisible(R.id.clearButton)
        } finally {
            closeScenario()
        }
    }

    @Test
    fun mainActivity_scrollsThroughLoadedUsers() {
        currentUsers.set(manyUsers(20))
        launchMainActivity()
        try {
            awaitUsersRequest()
            waitForRecyclerViewItems(20)

            onView(withId(R.id.rv_users))
                .perform(RecyclerViewActions.scrollToPosition<RecyclerView.ViewHolder>(15))

            // Position 15 is the 16th user ("User 16").
            waitForText("User 16")
        } finally {
            closeScenario()
        }
    }

    @Test
    fun mainActivity_swipeRefreshReloadsUsers() {
        currentUsers.set(twoUsers())
        launchMainActivity()
        try {
            awaitUsersRequest()
            waitForRecyclerViewItems(2)
            waitForText("John Doe")

            // The repository caches users for 5 minutes; clear it so the refresh hits the server.
            CacheManager.getInstance().clearSync()
            currentUsers.set(threeUsers())
            val requestsBeforeRefresh = mockWebServer.requestCount

            onView(withId(R.id.swipeRefreshLayout))
                .perform(SwipeRefreshLayoutActions.refreshSwipe())

            waitForRecyclerViewItems(3)
            onView(withId(R.id.rv_users))
                .perform(RecyclerViewActions.scrollToPosition<RecyclerView.ViewHolder>(2))
            waitForText("Alice Johnson")
            // Proves the refresh went to the network instead of returning the cache.
            waitForRequestCountAtLeast(requestsBeforeRefresh + 1)
        } finally {
            closeScenario()
        }
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private fun launchMainActivity() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun closeScenario() {
        scenario?.close()
        scenario = null
    }

    private fun awaitUsersRequest(timeoutSeconds: Long = 5) {
        val deadline = System.currentTimeMillis() + timeoutSeconds * 1000
        while (System.currentTimeMillis() < deadline) {
            val request = mockWebServer.takeRequest(100, TimeUnit.MILLISECONDS)
            if (request != null && request.path == usersPath) {
                return
            }
        }
        throw AssertionError(
            "MockWebServer did not receive a $usersPath request within ${timeoutSeconds}s. " +
                "If this happens consistently, the ApiService injection did not take effect " +
                "(e.g. a previous test created the Hilt component with the production base URL)."
        )
    }

    private fun waitForRecyclerViewItems(expected: Int, timeoutMs: Long = 10_000) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            try {
                onView(withId(R.id.rv_users)).check(matches(withRecyclerViewItemCount(expected)))
                return
            } catch (_: AssertionError) {
                SystemClock.sleep(50)
            }
        }
        throw AssertionError("RecyclerView did not reach $expected items within ${timeoutMs}ms")
    }

    private fun waitForText(text: String, timeoutMs: Long = 10_000) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            try {
                onView(withText(text)).check(matches(isDisplayed()))
                return
            } catch (_: AssertionError) {
                SystemClock.sleep(50)
            }
        }
        throw AssertionError("Text '$text' was not displayed within ${timeoutMs}ms")
    }

    private fun waitForViewVisible(viewId: Int, timeoutMs: Long = 5_000) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            try {
                onView(withId(viewId)).check(matches(isDisplayed()))
                return
            } catch (_: AssertionError) {
                SystemClock.sleep(50)
            }
        }
        throw AssertionError("View $viewId was not displayed within ${timeoutMs}ms")
    }

    private fun waitForProgressVisibility(expected: Int, timeoutMs: Long = 5_000) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            try {
                onView(withId(R.id.progressBar)).check(matches(withEffectiveVisibility(expected)))
                return
            } catch (_: AssertionError) {
                SystemClock.sleep(50)
            }
        }
        throw AssertionError("ProgressBar visibility did not become $expected within ${timeoutMs}ms")
    }

    private fun waitForRequestCountAtLeast(expected: Int, timeoutMs: Long = 5_000) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            if (mockWebServer.requestCount >= expected) return
            SystemClock.sleep(50)
        }
        throw AssertionError(
            "Expected at least $expected MockWebServer requests, got ${mockWebServer.requestCount}"
        )
    }

    private fun withRecyclerViewItemCount(expected: Int): Matcher<View> = object : Matcher<View> {
        override fun matches(item: Any?): Boolean {
            val recyclerView = item as? RecyclerView ?: return false
            return recyclerView.adapter?.itemCount == expected
        }

        override fun describeTo(description: Description) {
            description.appendText("RecyclerView with $expected items")
        }
    }

    /**
     * ApiConfig keeps its Retrofit in a private field. Replacing that cached instance is
     * the least invasive way to point the app at MockWebServer without touching main
     * sources. The field is looked up by name first, then by type, so Kotlin naming
     * details cannot silently break the injection.
     */
    private fun replaceApiService(service: ApiService) {
        val field = ApiConfig::class.java.declaredFields.firstOrNull { it.name == "apiServiceInstance" }
            ?: ApiConfig::class.java.declaredFields.first {
                ApiService::class.java.isAssignableFrom(it.type) &&
                    !Modifier.isStatic(it.modifiers)
            }
        field.isAccessible = true
        field.set(ApiConfig, service)
    }

    // ---------------------------------------------------------------------
    // Mock data
    // ---------------------------------------------------------------------

    private fun dataItem(
        first: String,
        last: String,
        email: String,
        index: Int
    ): DataItem = DataItem(
        first_name = first,
        last_name = last,
        email = email,
        alamat = "Address $index",
        iuran_perwarga = 100_000 + index,
        total_iuran_rekap = 300_000 + index,
        jumlah_iuran_bulanan = 100_000,
        total_iuran_individu = 150_000 + index,
        pengeluaran_iuran_warga = 50_000,
        pemanfaatan_iuran = "Maintenance",
        avatar = null
    )

    private fun twoUsers(): List<DataItem> = listOf(
        dataItem("John", "Doe", "john.doe@example.com", 0),
        dataItem("Jane", "Smith", "jane.smith@example.com", 1)
    )

    private fun threeUsers(): List<DataItem> = twoUsers() + dataItem(
        "Alice",
        "Johnson",
        "alice.johnson@example.com",
        2
    )

    private fun manyUsers(count: Int): List<DataItem> = (0 until count).map { index ->
        dataItem("User", "${index + 1}", "user${index + 1}@example.com", index)
    }
}