package com.example.iurankomplek.viewmodel

import com.example.iurankomplek.data.repository.PemanfaatanRepository
import com.example.iurankomplek.data.repository.TransactionRepository
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.payment.PaymentStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito
import kotlin.Result
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class FinancialViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun mockDataItem(): DataItem = DataItem(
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

    @Test
    fun `loadFinancialData should emit Loading state initially`() = runTest {
        val pemanfaatanRepository = Mockito.mock(PemanfaatanRepository::class.java)
        val transactionRepository = Mockito.mock(TransactionRepository::class.java)
        val eventBus = Mockito.mock(EventBus::class.java)
        val viewModel = FinancialViewModel(pemanfaatanRepository, eventBus, transactionRepository)

        val mockResponse = PemanfaatanResponse(data = listOf(mockDataItem()))
        Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
        Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED)).thenReturn(flowOf(emptyList()))

        viewModel.loadFinancialData()

        val loadingState = viewModel.financialState.value
        assertTrue("Should be Loading state", loadingState is FinancialDataState.Loading)
    }

    @Test
    fun `loadFinancialData should emit Success state with calculated summary when repository returns data`() = runTest {
        val pemanfaatanRepository = Mockito.mock(PemanfaatanRepository::class.java)
        val transactionRepository = Mockito.mock(TransactionRepository::class.java)
        val eventBus = Mockito.mock(EventBus::class.java)
        val viewModel = FinancialViewModel(pemanfaatanRepository, eventBus, transactionRepository)

        val mockResponse = PemanfaatanResponse(data = listOf(mockDataItem()))
        Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
        Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED)).thenReturn(flowOf(emptyList()))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue("Should be Success state", state is FinancialDataState.Success)
        val successState = state as FinancialDataState.Success
        assertEquals("Response should match", mockResponse, successState.response)
        assertNotNull("Summary should not be null", successState.summary)
        assertTrue("Summary should be valid", successState.summary.isValid)
        assertEquals("totalIuranBulanan should match", 100, successState.summary.totalIuranBulanan)
        assertEquals("totalPengeluaran should match", 50, successState.summary.totalPengeluaran)
        assertEquals("totalIuranIndividu should match", 150 * 3, successState.summary.totalIuranIndividu)
        assertEquals("rekapIuran should match", (150 * 3) - 50, successState.summary.rekapIuran)
    }

    @Test
    fun `loadFinancialData should emit Error state when repository returns error`() = runTest {
        val pemanfaatanRepository = Mockito.mock(PemanfaatanRepository::class.java)
        val transactionRepository = Mockito.mock(TransactionRepository::class.java)
        val eventBus = Mockito.mock(EventBus::class.java)
        val viewModel = FinancialViewModel(pemanfaatanRepository, eventBus, transactionRepository)

        val errorMessage = "Network error occurred"
        Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.failure(IOException(errorMessage)))
        Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED)).thenReturn(flowOf(emptyList()))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue("Should be Error state", state is FinancialDataState.Error)
        assertEquals("Error message should match", errorMessage, (state as FinancialDataState.Error).message)
    }

    @Test
    fun `loadFinancialData should not make duplicate calls when already loading`() = runTest {
        val pemanfaatanRepository = Mockito.mock(PemanfaatanRepository::class.java)
        val transactionRepository = Mockito.mock(TransactionRepository::class.java)
        val eventBus = Mockito.mock(EventBus::class.java)
        val viewModel = FinancialViewModel(pemanfaatanRepository, eventBus, transactionRepository)

        val mockResponse = PemanfaatanResponse(data = listOf(mockDataItem()))
        Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
        Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED)).thenReturn(flowOf(emptyList()))

        viewModel.loadFinancialData()
        advanceUntilIdle()
        viewModel.loadFinancialData()

        Mockito.verify(pemanfaatanRepository, times(1)).getPemanfaatan()
    }

    @Test
    fun `loadFinancialData should handle empty data correctly`() = runTest {
        val pemanfaatanRepository = Mockito.mock(PemanfaatanRepository::class.java)
        val transactionRepository = Mockito.mock(TransactionRepository::class.java)
        val eventBus = Mockito.mock(EventBus::class.java)
        val viewModel = FinancialViewModel(pemanfaatanRepository, eventBus, transactionRepository)

        val mockResponse = PemanfaatanResponse(data = emptyList())
        Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
        Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED)).thenReturn(flowOf(emptyList()))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue("Should be Success state", state is FinancialDataState.Success)
        val successState = state as FinancialDataState.Success
        assertEquals("Response should match", mockResponse, successState.response)
        assertTrue("Summary should be valid", successState.summary.isValid)
        assertEquals("totalIuranBulanan should be 0", 0, successState.summary.totalIuranBulanan)
        assertEquals("totalPengeluaran should be 0", 0, successState.summary.totalPengeluaran)
        assertEquals("totalIuranIndividu should be 0", 0, successState.summary.totalIuranIndividu)
        assertEquals("rekapIuran should be 0", 0, successState.summary.rekapIuran)
    }

    @Test
    fun `loadFinancialData should handle invalid data gracefully`() = runTest {
        val pemanfaatanRepository = Mockito.mock(PemanfaatanRepository::class.java)
        val transactionRepository = Mockito.mock(TransactionRepository::class.java)
        val eventBus = Mockito.mock(EventBus::class.java)
        val viewModel = FinancialViewModel(pemanfaatanRepository, eventBus, transactionRepository)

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
        Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
        Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED)).thenReturn(flowOf(emptyList()))

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue("Should be Success state", state is FinancialDataState.Success)
        val successState = state as FinancialDataState.Success
        assertFalse("Summary should not be valid for invalid data", successState.summary.isValid)
    }
}
