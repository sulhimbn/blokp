package com.example.iurankomplek.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.iurankomplek.data.repository.UserRepository
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.utils.Result
import com.example.iurankomplek.utils.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class UserViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var eventBus: EventBus

    private lateinit var viewModel: UserViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = UserViewModel(userRepository, eventBus)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadUsers should emit Loading state initially`() = runTest {
        val mockUsers = listOf(
            dataItem(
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
        Mockito.`when`(userRepository.getUsers()).thenReturn(Result.success(mockResponse))

        viewModel.loadUsers()

        val loadingState = viewModel.usersState.value
        assertTrue(loadingState is UiState.Loading)
    }

    @Test
    fun `loadUsers should emit Success state when repository returns data`() = runTest {
        val mockUsers = listOf(
            dataItem(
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
        Mockito.`when`(userRepository.getUsers()).thenReturn(Result.success(mockResponse))

        viewModel.loadUsers()
        advanceUntilIdle()
        val state = viewModel.usersState.value
        assertTrue(state is UiState.Success)
        assertEquals(mockResponse, (state as UiState.Success).data)
    }

    @Test
    fun `loadUsers should emit Error state when repository returns error`() = runTest {
        val errorMessage = "Network error occurred"
        Mockito.`when`(userRepository.getUsers()).thenReturn(Result.failure(IOException(errorMessage)))

        viewModel.loadUsers()
        advanceUntilIdle()
        val state = viewModel.usersState.value
        assertTrue(state is UiState.Error)
        assertEquals(errorMessage, (state as UiState.Error).error)
    }

    @Test
    fun `loadUsers should not make duplicate calls when already loading`() = runTest {
        val mockUsers = listOf(
            dataItem(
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
        Mockito.`when`(userRepository.getUsers()).thenReturn(Result.success(mockResponse))

        viewModel.loadUsers()
        viewModel.loadUsers()

        Mockito.verify(userRepository).getUsers()
    }

    @Test
    fun `loadUsers should update state correctly for empty data`() = runTest {
        val mockResponse = UserResponse(data = emptyList())
        Mockito.`when`(userRepository.getUsers()).thenReturn(Result.success(mockResponse))

        viewModel.loadUsers()
        advanceUntilIdle()
        val state = viewModel.usersState.value
        assertTrue(state is UiState.Success)
        assertEquals(mockResponse, (state as UiState.Success).data)
        assertTrue((state as UiState.Success).data.data.isEmpty())
    }
}

private fun dataItem(
    first_name: String? = null,
    last_name: String? = null,
    email: String? = null,
    alamat: String? = null,
    iuran_perwarga: Int = 0,
    total_iuran_rekap: Int = 0,
    jumlah_iuran_bulanan: Int = 0,
    total_iuran_individu: Int = 0,
    pengeluaran_iuran_warga: Int = 0,
    pemanfaatan_iuran: String? = null,
    avatar: String? = null
): com.example.iurankomplek.model.DataItem =
    com.example.iurankomplek.model.DataItem(first_name, last_name, email, alamat, iuran_perwarga, total_iuran_rekap, jumlah_iuran_bulanan, total_iuran_individu, pengeluaran_iuran_warga, pemanfaatan_iuran, avatar)
