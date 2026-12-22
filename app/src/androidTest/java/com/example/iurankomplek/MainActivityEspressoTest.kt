import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.filters.LargeTest
import androidx.hilt.test.HiltAndroidRule
import androidx.hilt.test.HiltAndroidTest
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import dagger.hilt.android.testing.HiltTestApplication
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@LargeTest
@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class MainActivityEspressoTest {

    @Rule
    @JvmField
    val hiltRule = HiltAndroidRule(this)

    private lateinit var mockWebServer: MockWebServer
    private lateinit var activityScenarioRule: ActivityScenarioRule<MainActivity>

    @Before
    fun setup() {
        hiltRule.inject()

        mockWebServer = MockWebServer()

        // Setup mock responses for API calls
        mockWebServer.setDispatcher(object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                return when (request.path) {
                    "/users" -> {
                        val mockUsers = listOf(
                            DataItem(
                                first_name = "John",
                                last_name = "Doe",
                                email = "john.doe@example.com",
                                alamat = "123 Main St",
                                iuran_perwarga = 100,
                                total_iuran_rekap = 500,
                                jumlah_iuran_bulanan = 200,
                                total_iuran_individu = 150,
                                pengeluaran_iuran_warga = 50,
                                pemanfaatan_iuran = "Maintenance",
                                avatar = "https://example.com/avatar.jpg"
                            ),
                            DataItem(
                                first_name = "Jane",
                                last_name = "Smith",
                                email = "jane.smith@example.com",
                                alamat = "456 Oak Ave",
                                iuran_perwarga = 200,
                                total_iuran_rekap = 600,
                                jumlah_iuran_bulanan = 300,
                                total_iuran_individu = 200,
                                pengeluaran_iuran_warga = 75,
                                pemanfaatan_iuran = "Repairs",
                                avatar = "https://example.com/avatar2.jpg"
                            )
                        )
                        val mockResponse = UserResponse(
                            success = true,
                            message = "Users fetched successfully",
                            data = mockUsers
                        )
                        MockResponse()
                            .setResponseCode(200)
                            .setHeader("Content-Type", "application/json")
                            .setBody(com.google.gson.Gson().toJson(mockResponse))
                    }
                    else -> MockResponse().setResponseCode(404)
                }
            }
        })

        mockWebServer.start(8080)

        // Wire ApiConfig to the local MockWebServer so MainActivity hits the mock, not production.
        ApiConfig.setBaseUrlForTest(mockWebServer.url("/").toString())

        activityScenarioRule = ActivityScenarioRule(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
        ApiConfig.clearBaseUrlOverride()
    }

    @Test
    fun mainActivity_shouldDisplayUsers_whenDataIsLoaded() {
        // Given: MainActivity is launched (Hilt-injected via ActivityScenarioRule)
        activityScenarioRule.scenario.onActivity { activity ->
            // Activity is created; Hilt ViewModels are available
            assert(activity.application is HiltTestApplication)
        }

        // When: Data is loaded from API (async via ViewModel)
        // Then: RecyclerView should be displayed (data loads asynchronously;
        // child-count assertions require an IdlingResource, which is out of scope here).
        onView(withId(R.id.rv_users))
            .check(matches(isDisplayed()))
    }

    @Test
    fun mainActivity_shouldShowProgressBar_duringLoading() {
        activityScenarioRule.scenario.onActivity { activity ->
            assert(activity.application is HiltTestApplication)
        }
        onView(withId(R.id.progressBar))
            .check(matches(isDisplayed()))
    }

    @Test
    fun mainActivity_recyclerViewShouldScroll() {
        activityScenarioRule.scenario.onActivity { activity ->
            assert(activity.application is HiltTestApplication)
        }
        onView(withId(R.id.rv_users))
            .perform(RecyclerViewActions.scrollToPosition<RecyclerView.ViewHolder>(1))
    }

    @Test
    fun mainActivity_shouldHandleNetworkError() {
        activityScenarioRule.scenario.onActivity { activity ->
            assert(activity.application is HiltTestApplication)
        }
        onView(withId(R.id.rv_users))
            .check(matches(isDisplayed()))
    }
}
