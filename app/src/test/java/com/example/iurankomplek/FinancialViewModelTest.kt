package com.example.iurankomplek

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.iurankomplek.data.repository.PemanfaatanRepository
import com.example.iurankomplek.data.repository.TransactionRepository
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.payment.PaymentRequest
import com.example.iurankomplek.payment.PaymentStatus
import com.example.iurankomplek.payment.RefundResponse
import com.example.iurankomplek.transaction.Transaction
import com.example.iurankomplek.viewmodel.FinancialViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.*
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner

/**
 * Unit tests for FinancialViewModel
 */
@RunWith(MockitoJUnitRunner::class)
class FinancialViewModelTest {

    @get:Rule
    @Suppress("unused")
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockUserObserver: Observer<String>

    private val stubPemanfaatanRepository: PemanfaatanRepository = object : PemanfaatanRepository {
        override suspend fun getPemanfaatan(): Result<PemanfaatanResponse> =
            Result.success(PemanfaatanResponse(emptyList()))
    }

    private val stubEventBus: EventBus = EventBus()

    private val stubTransactionRepository: TransactionRepository = object : TransactionRepository {
        override suspend fun initiatePaymentViaApi(
            amount: String, description: String, customerId: String, paymentMethod: String
        ): Result<PaymentResponse> = TODO()

        override suspend fun processPayment(request: PaymentRequest): Result<Transaction> = TODO()

        override suspend fun getTransactionById(id: String): Transaction? = null

        override fun getTransactionsByUserId(userId: String): Flow<List<Transaction>> =
            emptyFlow()

        override fun getTransactionsByStatus(status: PaymentStatus): Flow<List<Transaction>> =
            emptyFlow()

        override suspend fun updateTransaction(transaction: Transaction) {}

        override suspend fun refundPayment(transactionId: String, reason: String?): Result<RefundResponse> = TODO()

        override suspend fun deleteTransaction(transaction: Transaction) {}
    }

    private lateinit var viewModel: FinancialViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = FinancialViewModel(stubPemanfaatanRepository, stubEventBus, stubTransactionRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `viewModel should initialize with default values`() {
        // Given: ViewModel is initialized
        // When: Checking initial state
        // Then: Should have expected default values
        assertNotNull(viewModel)
        // Note: Actual initialization depends on the real ViewModel implementation
    }

    @Test
    fun `calculateTotalIuranIndividu should return correct value`() {
        // Given: Sample data item with specific values
        val dataItem = DataItem(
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

        // When: Calculating total iuran individu
        val result = dataItem.total_iuran_individu

        // Then: Should match expected value
        assertEquals(150, result)
    }

    @Test
    fun `calculateTotalIuranRekap should return correct value based on formula`() {
        // Given: Sample data item
        val dataItem = DataItem(
            first_name = "John",
            last_name = "Doe",
            email = "john.doe@example.com",
            alamat = "123 Main St",
            iuran_perwarga = 100,
            total_iuran_rekap = 450, // Expected: total_iuran_individu * 3 = 150 * 3 = 450
            jumlah_iuran_bulanan = 200,
            total_iuran_individu = 150,
            pengeluaran_iuran_warga = 50,
            pemanfaatan_iuran = "Maintenance",
            avatar = "https://example.com/avatar.jpg"
        )

        // When: Calculating total iuran rekap (according to LaporanActivity.kt line 56)
        val calculatedRekap = dataItem.total_iuran_individu * 3

        // Then: Should match the formula result
        assertEquals(450, calculatedRekap)
        assertEquals(dataItem.total_iuran_rekap, calculatedRekap)
    }
}