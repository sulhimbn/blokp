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
class FinancialViewModelTest {

    @Mock
    private lateinit var pemanfaatanRepository: PemanfaatanRepository

    @Mock
    private lateinit var eventBus: EventBus

    @Mock
    private lateinit var transactionRepository: TransactionRepository

    private lateinit var viewModel: FinancialViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(Dispatchers.Unconfined)
        viewModel = FinancialViewModel(pemanfaatanRepository, eventBus, transactionRepository)
    }

    @org.junit.After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadFinancialData should emit Loading state initially`() {
        // Initial state should be Loading without calling loadFinancialData
        val initialState = viewModel.financialState.value
        assertTrue(initialState is FinancialDataState.Loading)
    }

    @Test
    fun `loadFinancialData should emit Success state with calculated summary when repository returns data`() {
        runBlocking {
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
            Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
            Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED))
                .thenReturn(flowOf(emptyList()))

            viewModel.loadFinancialData()

            val state = viewModel.financialState.value
            assertTrue(state is FinancialDataState.Success)
            val successState = state as FinancialDataState.Success
            assertEquals(mockResponse, successState.response)
            assertNotNull(successState.summary)
            assertTrue(successState.summary.isValid)
            assertEquals(100, successState.summary.totalIuranBulanan)
            assertEquals(50, successState.summary.totalPengeluaran)
            assertEquals(150 * 3, successState.summary.totalIuranIndividu)
            assertEquals((150 * 3) - 50, successState.summary.rekapIuran)
        }
    }

    @Test
    fun `loadFinancialData should emit Error state when repository returns error`() {
        runBlocking {
            val errorMessage = "Network error occurred"
            Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.failure(IOException(errorMessage)))

            viewModel.loadFinancialData()

            val state = viewModel.financialState.value
            assertTrue(state is FinancialDataState.Error)
            assertEquals(errorMessage, (state as FinancialDataState.Error).message)
        }
    }

    @Test
    fun `loadFinancialData should call repository exactly once per invocation`() {
        runBlocking {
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
            Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
            Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED))
                .thenReturn(flowOf(emptyList()))

            viewModel.loadFinancialData()

            Mockito.verify(pemanfaatanRepository, org.mockito.Mockito.times(1)).getPemanfaatan()
        }
    }

    @Test
    fun `loadFinancialData should handle empty data correctly`() {
        runBlocking {
            val mockResponse = PemanfaatanResponse(data = emptyList())
            Mockito.`when`(pemanfaatanRepository.getPemanfaatan()).thenReturn(Result.success(mockResponse))
            Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED))
                .thenReturn(flowOf(emptyList()))

            viewModel.loadFinancialData()

            val state = viewModel.financialState.value
            assertTrue(state is FinancialDataState.Success)
            val successState = state as FinancialDataState.Success
            assertEquals(mockResponse, successState.response)
            assertTrue(successState.summary.isValid)
            assertEquals(0, successState.summary.totalIuranBulanan)
            assertEquals(0, successState.summary.totalPengeluaran)
            assertEquals(0, successState.summary.totalIuranIndividu)
            assertEquals(0, successState.summary.rekapIuran)
        }
    }

    @Test
    fun `loadFinancialData should handle invalid data gracefully`() {
        runBlocking {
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
            Mockito.`when`(transactionRepository.getTransactionsByStatus(PaymentStatus.COMPLETED))
                .thenReturn(flowOf(emptyList()))

            viewModel.loadFinancialData()

            val state = viewModel.financialState.value
            assertTrue(state is FinancialDataState.Success)
            val successState = state as FinancialDataState.Success
            assertFalse(successState.summary.isValid)
        }
    }
}
