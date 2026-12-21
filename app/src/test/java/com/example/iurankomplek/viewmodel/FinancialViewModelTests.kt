package com.example.iurankomplek.viewmodel

import com.example.iurankomplek.data.repository.PemanfaatanRepository
import com.example.iurankomplek.data.repository.TransactionRepository
import com.example.iurankomplek.event.AppEvent
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class FinancialViewModelTests {

    @Mock
    private lateinit var mockPemanfaatanRepository: PemanfaatanRepository

    @Mock
    private lateinit var mockEventBus: EventBus

    @Mock
    private lateinit var mockTransactionRepository: TransactionRepository

    private lateinit var viewModel: FinancialViewModel

    private val testDispatcher = StandardTestDispatcher()

    private val mockResponse = PemanfaatanResponse(
        data = listOf(DataItem(first_name = "John", pemanfaatan_iuran = "Maintenance")),
        success = true,
        message = "ok"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        Mockito.`when`(mockEventBus.events)
            .thenReturn(MutableSharedFlow<AppEvent>(replay = 0, extraBufferCapacity = 64).asSharedFlow())
        viewModel = FinancialViewModel(mockPemanfaatanRepository, mockEventBus, mockTransactionRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadFinancialData emits Success state`() = runTest {
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan())
            .thenReturn(runCatching { mockResponse })

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue(state is FinancialDataState.Success)
    }

    @Test
    fun `loadFinancialData emits Error state when repository fails`() = runTest {
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan())
            .thenReturn(runCatching { throw IOException("fail") })

        viewModel.loadFinancialData()
        advanceUntilIdle()

        val state = viewModel.financialState.value
        assertTrue(state is FinancialDataState.Error)
    }

    @Test
    fun `loadFinancialData coalesces concurrent calls`() = runTest {
        Mockito.`when`(mockPemanfaatanRepository.getPemanfaatan())
            .thenReturn(runCatching { mockResponse })

        viewModel.loadFinancialData()
        viewModel.loadFinancialData()
        advanceUntilIdle()

        Mockito.verify(mockPemanfaatanRepository).getPemanfaatan()
    }
}
