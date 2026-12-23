package com.example.iurankomplek.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.iurankomplek.data.repository.PemanfaatanRepository
import com.example.iurankomplek.data.repository.TransactionRepository as TxnRepository
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class FinancialViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockPemanfaatanRepository: PemanfaatanRepository
    @Mock
    private lateinit var mockEventBus: EventBus
    @Mock
    private lateinit var mockTransactionRepository: TxnRepository

    private lateinit var viewModel: com.example.iurankomplek.viewmodel.FinancialViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        viewModel = com.example.iurankomplek.viewmodel.FinancialViewModel(
            pemanfaatanRepository = mockPemanfaatanRepository,
            eventBus = mockEventBus,
            transactionRepository = mockTransactionRepository
        )
    }

    @After
    fun tearDown() {
    }

    @Test
    fun `loadFinancialData should emit Loading state initially`() = runTest {
        val mockData = listOf(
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
        val mockResponse = PemanfaatanResponse(data = mockData)
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))

        viewModel.loadFinancialData()

        val loadingState = viewModel.financialState.value
        assertTrue(loadingState is com.example.iurankomplek.viewmodel.FinancialDataState.Loading)
    }

    @Test
    fun `loadFinancialData should emit Success state with calculated summary when repository returns data`() = runTest {
        val mockData = listOf(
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
        val mockResponse = PemanfaatanResponse(data = mockData)
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue(state is com.example.iurankomplek.viewmodel.FinancialDataState.Success)
        val successState = state as com.example.iurankomplek.viewmodel.FinancialDataState.Success
        assertEquals(mockResponse, successState.response)
        assertNotNull(successState.summary)
        assertTrue(successState.summary.isValid)
        assertEquals(100, successState.summary.totalIuranBulanan)
        assertEquals(50, successState.summary.totalPengeluaran)
        assertEquals(150 * 3, successState.summary.totalIuranIndividu)
        assertEquals((150 * 3) - 50, successState.summary.rekapIuran)
    }

    @Test
    fun `loadFinancialData should emit Error state when repository returns error`() = runTest {
        val errorMessage = "Network error occurred"
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan()).thenReturn(Result.failure(IOException(errorMessage)))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue(state is com.example.iurankomplek.viewmodel.FinancialDataState.Error)
        assertEquals(errorMessage, (state as com.example.iurankomplek.viewmodel.FinancialDataState.Error).message)
    }

    @Test
    fun `loadFinancialData should not make duplicate calls when already loading`() = runTest {
        val mockData = listOf(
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
        val mockResponse = PemanfaatanResponse(data = mockData)
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))

        viewModel.loadFinancialData()
        viewModel.loadFinancialData()

        Mockito.verify(mockPemanfaatanRepository).getPemanfaatan()
    }

    @Test
    fun `loadFinancialData should handle empty data correctly`() = runTest {
        val mockResponse = PemanfaatanResponse(data = emptyList())
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue(state is com.example.iurankomplek.viewmodel.FinancialDataState.Success)
        val successState = state as com.example.iurankomplek.viewmodel.FinancialDataState.Success
        assertEquals(mockResponse, successState.response)
        assertTrue(successState.summary.isValid)
        assertEquals(0, successState.summary.totalIuranBulanan)
        assertEquals(0, successState.summary.totalPengeluaran)
        assertEquals(0, successState.summary.totalIuranIndividu)
        assertEquals(0, successState.summary.rekapIuran)
    }

    @Test
    fun `loadFinancialData should handle invalid data gracefully`() = runTest {
        val invalidData = listOf(
            DataItem(
                first_name = "John",
                last_name = "Doe",
                email = "john.doe@example.com",
                alamat = "123 Main St",
                iuran_perwarga = -100,
                total_iuran_rekap = 500,
                jumlah_iuran_bulanan = 200,
                total_iuran_individu = 150,
                pengeluaran_iuran_warga = 50,
                pemanfaatan_iuran = "Maintenance",
                avatar = "https://example.com/avatar.jpg"
            )
        )
        val mockResponse = PemanfaatanResponse(data = invalidData)
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue(state is com.example.iurankomplek.viewmodel.FinancialDataState.Success)
        val successState = state as com.example.iurankomplek.viewmodel.FinancialDataState.Success
        assertFalse(successState.summary.isValid)
    }
}
