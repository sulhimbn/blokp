package com.example.iurankomplek

import android.os.Looper
import androidx.recyclerview.widget.RecyclerView
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.presentation.adapter.UserAdapter
import com.example.iurankomplek.ui.component.SearchFilterView
import com.example.iurankomplek.utils.CacheManager
import com.google.gson.Gson
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Functional/UI test: loads users from the network into MainActivity's RecyclerView
 * and verifies that the search filter narrows the list. Uses a MockWebServer injected
 * into ApiConfig so no external API is required.
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [28],
    application = BlokPApplication::class
)
class FunctionalFlowTest {

    private lateinit var mockWebServer: MockWebServer
    private val gson = Gson()

    @Before
    fun setup() {
        CacheManager.getInstance().clearSync()

        mockWebServer = MockWebServer()
        mockWebServer.start()

        val users = listOf(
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
                avatar = "https://example.com/avatar1.jpg"
            ),
            DataItem(
                first_name = "Jane",
                last_name = "Smith",
                email = "jane.smith@example.com",
                alamat = "456 Oak Ave",
                iuran_perwarga = 200,
                total_iuran_rekap = 800,
                jumlah_iuran_bulanan = 300,
                total_iuran_individu = 250,
                pengeluaran_iuran_warga = 75,
                pemanfaatan_iuran = "Pembangunan",
                avatar = "https://example.com/avatar2.jpg"
            )
        )

        val body = gson.toJson(UserResponse(data = users))
        mockWebServer.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                return MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody(body)
            }
        }

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val apiService = retrofit.create(ApiService::class.java)

        val field = ApiConfig::class.java.getDeclaredField("apiServiceInstance")
        field.isAccessible = true
        field.set(ApiConfig, apiService)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `loads users from API into recycler view and filters by search query`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()

        val recyclerView = activity.findViewById<RecyclerView>(R.id.rv_users)
        val deadline = System.currentTimeMillis() + 10_000
        while ((recyclerView.adapter?.itemCount ?: 0) < 2 && System.currentTimeMillis() < deadline) {
            idleMainLooper()
            Thread.sleep(10)
        }

        val adapter = recyclerView.adapter as UserAdapter
        assertEquals(2, adapter.itemCount)
        // The default sort is NAME_ASC, so Jane (Jane Smith) precedes John (John Doe).
        assertEquals("Jane", adapter.getUsers()[0].first_name)
        assertEquals("John", adapter.getUsers()[1].first_name)

        val searchView = activity.findViewById<SearchFilterView>(R.id.searchFilterView)
        searchView.setSearchQuery("john")
        // The filter applies a 300ms debounce, so let the main-looper scheduler
        // advance virtual time before asserting on the filtered list.
        repeat(5) { idleMainLooper() }

        assertEquals(1, adapter.itemCount)
        assertEquals("John", adapter.getUsers()[0].first_name)
    }

    private fun idleMainLooper() {
        val looper = shadowOf(Looper.getMainLooper())
        repeat(20) { looper.idle() }
        looper.idleFor(java.time.Duration.ofSeconds(1))
    }
}