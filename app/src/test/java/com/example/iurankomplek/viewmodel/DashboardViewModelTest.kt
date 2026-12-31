package com.example.iurankomplek.viewmodel

import com.example.iurankomplek.data.repository.PemanfaatanRepository
import com.example.iurankomplek.data.repository.UserRepository
import com.example.iurankomplek.event.AppEvent
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.User
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.utils.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

private class FakeUserRepository(initial: Result<UserResponse>) : UserRepository {
    var usersResult: Result<UserResponse> = initial
    override suspend fun getUsers(): Result<UserResponse> = usersResult
    override suspend fun login(email: String, password: String): Result<User> =
        Result.failure(UnsupportedOperationException("login not used"))
    override suspend fun logout(): Result<Unit> = Result.success(Unit)
    override fun getCurrentUserFlow(): Flow<User?> = emptyFlow()
}

private class FakeDashboardPemanfaatanRepository(initial: Result<PemanfaatanResponse>) : PemanfaatanRepository {
    var pemanfaatanResult: Result<PemanfaatanResponse> = initial
    override suspend fun getPemanfaatan(): Result<PemanfaatanResponse> = pemanfaatanResult
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class DashboardViewModelTest {

    private lateinit var userRepository: FakeUserRepository
    private lateinit var pemanfaatanRepository: FakeDashboardPemanfaatanRepository
    private val eventBus: EventBus = EventBus()

    private lateinit var viewModel: DashboardViewModel
    private val testDispatcher = StandardTestDispatcher()

    private fun user() = DataItem(
        first_name = "John",
        last_name = "Doe",
        email = "john.doe@example.com",
        alamat = "Jl. Test 1",
        iuran_perwarga = 100,
        total_iuran_rekap = 500,
        jumlah_iuran_bulanan = 100,
        total_iuran_individu = 50,
        pengeluaran_iuran_warga = 25,
        pemanfaatan_iuran = "Maintenance",
        avatar = ""
    )

    private fun secondUser() = user().copy(last_name = "Smith", email = "jane@example.com")

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        userRepository = FakeUserRepository(Result.success(UserResponse(data = listOf(user(), secondUser()))))
        pemanfaatanRepository = FakeDashboardPemanfaatanRepository(
            Result.success(PemanfaatanResponse(data = listOf(user(), secondUser())))
        )

        viewModel = DashboardViewModel(userRepository, pemanfaatanRepository, eventBus)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadDashboardData should emit Success with calculated totals`() = runTest {
        advanceUntilIdle()

        val state = viewModel.dashboardState.value
        assertTrue("Expected Success state", state is UiState.Success)
        val success = state as UiState.Success
        val summary = success.data.financialSummary

        assertEquals(300, summary.totalDue)              // 100 + 200
        assertEquals(375, summary.totalCollected)         // (50 + 75) * 3
        assertEquals(55, summary.totalExpenses)            // 25 + 30
        assertEquals(320, summary.balance)                 // 375 - 55
        assertEquals(2, summary.totalResidents)
        assertEquals(2, summary.paidResidents)
    }

    @Test
    fun `loadDashboardData should emit Error when a repository fails`() = runTest {
        userRepository.usersResult = Result.failure(IllegalStateException("Network error"))

        viewModel.refreshDashboard()
        advanceUntilIdle()

        val state = viewModel.dashboardState.value
        assertTrue("Expected Error state", state is UiState.Error)
        assertEquals("Network error", (state as UiState.Error).error)
    }

    @Test
    fun `formatCurrency should format non-negative amounts`() {
        assertEquals("Rp.1,000", viewModel.formatCurrency(1000))
        assertEquals("Rp.0", viewModel.formatCurrency(0))
    }
}