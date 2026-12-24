package com.example.iurankomplek.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.iurankomplek.data.repository.UserRepository
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.User
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.utils.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class UserViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: UserViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModelWith(repository: UserRepository): UserViewModel {
        return UserViewModel(repository, EventBus())
    }

    @Test
    fun `loadUsers should emit Loading state initially`() = runTest {
        // Given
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
            )
        )
        val repository = FakeUserRepository(Result.success(UserResponse(data = mockUsers)))
        viewModel = viewModelWith(repository)

        // When
        viewModel.loadUsers()

        // Then
        val loadingState = viewModel.usersState.value
        assertTrue(loadingState is UiState.Loading)
    }

    @Test
    fun `loadUsers should emit Success state when repository returns data`() = runTest {
        // Given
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
            )
        )
        val mockResponse = UserResponse(data = mockUsers)
        val repository = FakeUserRepository(Result.success(mockResponse))
        viewModel = viewModelWith(repository)

        // When
        viewModel.loadUsers()

        // Then
        advanceUntilIdle()
        val state = viewModel.usersState.value
        assertTrue(state is UiState.Success)
        assertEquals(mockResponse, (state as UiState.Success).data)
    }

    @Test
    fun `loadUsers should emit Error state when repository returns error`() = runTest {
        // Given
        val errorMessage = "Network error occurred"
        val repository = FakeUserRepository(Result.failure(IOException(errorMessage)))
        viewModel = viewModelWith(repository)

        // When
        viewModel.loadUsers()

        // Then
        advanceUntilIdle()
        val state = viewModel.usersState.value
        assertTrue(state is UiState.Error)
        assertEquals(errorMessage, (state as UiState.Error).error)
    }

    @Test
    fun `loadUsers should not make duplicate calls when already loading`() = runTest {
        // Given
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
            )
        )
        val mockResponse = UserResponse(data = mockUsers)
        val repository = FakeUserRepository(Result.success(mockResponse))
        viewModel = viewModelWith(repository)

        // When
        viewModel.loadUsers()
        // Try to call loadUsers again while the first one is still in progress
        viewModel.loadUsers()
        advanceUntilIdle()

        // Then
        // Verify that userRepository.getUsers() was only called once
        assertEquals(1, repository.getUsersCallCount)
    }

    @Test
    fun `loadUsers should update state correctly for empty data`() = runTest {
        // Given
        val repository = FakeUserRepository(Result.success(UserResponse(data = emptyList())))
        viewModel = viewModelWith(repository)

        // When
        viewModel.loadUsers()

        // Then
        advanceUntilIdle()
        val state = viewModel.usersState.value
        assertTrue(state is UiState.Success)
        val successState = state as UiState.Success
        assertEquals(UserResponse(data = emptyList()), successState.data)
        assertTrue((successState.data as UserResponse).data.isEmpty())
    }

    /** Fake repository that records how many times getUsers was invoked. */
    private class FakeUserRepository(private val result: Result<UserResponse>) : UserRepository {
        var getUsersCallCount = 0

        override suspend fun getUsers(): Result<UserResponse> {
            getUsersCallCount++
            delay(100)
            return result
        }

        init {
            // `Result` here resolves to kotlin.Result (stdlib), matching UserRepository.
        }

        override suspend fun login(email: String, password: String): Result<User> =
            Result.failure(Exception("not used"))

        override suspend fun logout(): Result<Unit> = Result.success(Unit)

        override fun getCurrentUserFlow(): Flow<User?> = flow { emit(null) }
    }
}
