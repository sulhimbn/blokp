package com.example.iurankomplek.viewmodel

import com.example.iurankomplek.data.repository.UserRepository
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.utils.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import java.io.IOException
import kotlin.Result

@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var eventBus: EventBus

    private lateinit var viewModel: UserViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(Dispatchers.Unconfined)
        viewModel = UserViewModel(userRepository, eventBus)
    }

    @org.junit.After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadUsers should emit Loading state initially`() {
        // Initial state should be Loading without calling loadUsers
        val initialState = viewModel.usersState.value
        assertTrue(initialState is UiState.Loading)
    }

    @Test
    fun `loadUsers should emit Success state when repository returns data`() {
        runBlocking {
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
            Mockito.`when`(userRepository.getUsers()).thenReturn(Result.success(mockResponse))

            viewModel.loadUsers()
            val state = viewModel.usersState.value
            assertTrue(state is UiState.Success)
            assertEquals(mockResponse, (state as UiState.Success).data)
        }
    }

    @Test
    fun `loadUsers should emit Error state when repository returns error`() {
        runBlocking {
            val errorMessage = "Network error occurred"
            Mockito.`when`(userRepository.getUsers()).thenReturn(Result.failure(IOException(errorMessage)))

            viewModel.loadUsers()
            val state = viewModel.usersState.value
            assertTrue(state is UiState.Error)
            assertEquals(errorMessage, (state as UiState.Error).error)
        }
    }

    @Test
    fun `loadUsers should call repository when invoked`() {
        runBlocking {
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
            Mockito.`when`(userRepository.getUsers()).thenReturn(Result.success(mockResponse))

            viewModel.loadUsers()

            Mockito.verify(userRepository, org.mockito.Mockito.times(1)).getUsers()
        }
    }

    @Test
    fun `loadUsers should update state correctly for empty data`() {
        runBlocking {
            val mockResponse = UserResponse(data = emptyList())
            Mockito.`when`(userRepository.getUsers()).thenReturn(Result.success(mockResponse))

            viewModel.loadUsers()
            val state = viewModel.usersState.value
            assertTrue(state is UiState.Success)
            assertEquals(mockResponse, (state as UiState.Success).data)
            assertTrue((state as UiState.Success).data.data?.isEmpty() == true)
        }
    }
}
