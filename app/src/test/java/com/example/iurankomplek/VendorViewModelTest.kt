package com.example.iurankomplek

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.iurankomplek.data.repository.VendorRepository
import com.example.iurankomplek.model.Vendor
import com.example.iurankomplek.data.api.models.VendorResponse
import com.example.iurankomplek.model.WorkOrder
import com.example.iurankomplek.data.api.models.WorkOrderResponse
import com.example.iurankomplek.utils.UiState
import com.example.iurankomplek.viewmodel.VendorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class VendorViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var vendorViewModel: VendorViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeVendorRepository(
        private val vendorsResult: Result<VendorResponse>,
        private val workOrdersResult: Result<WorkOrderResponse> = Result.success(WorkOrderResponse(data = emptyList()))
    ) : VendorRepository {
        override suspend fun getVendors(): Result<VendorResponse> = vendorsResult
        override suspend fun getVendor(id: String): Result<com.example.iurankomplek.data.api.models.SingleVendorResponse> = Result.failure(Exception("not used"))
        override suspend fun createVendor(name: String, contactPerson: String, phoneNumber: String, email: String, specialty: String, address: String, licenseNumber: String, insuranceInfo: String, contractStart: String, contractEnd: String): Result<com.example.iurankomplek.data.api.models.SingleVendorResponse> = Result.failure(Exception("not used"))
        override suspend fun updateVendor(id: String, name: String, contactPerson: String, phoneNumber: String, email: String, specialty: String, address: String, licenseNumber: String, insuranceInfo: String, contractStart: String, contractEnd: String, isActive: Boolean): Result<com.example.iurankomplek.data.api.models.SingleVendorResponse> = Result.failure(Exception("not used"))
        override suspend fun getWorkOrders(): Result<WorkOrderResponse> = workOrdersResult
        override suspend fun getWorkOrder(id: String): Result<com.example.iurankomplek.data.api.models.SingleWorkOrderResponse> = Result.failure(Exception("not used"))
        override suspend fun createWorkOrder(title: String, description: String, category: String, priority: String, propertyId: String, reporterId: String, estimatedCost: Double): Result<com.example.iurankomplek.data.api.models.SingleWorkOrderResponse> = Result.failure(Exception("not used"))
        override suspend fun assignVendorToWorkOrder(workOrderId: String, vendorId: String, scheduledDate: String?): Result<com.example.iurankomplek.data.api.models.SingleWorkOrderResponse> = Result.failure(Exception("not used"))
        override suspend fun updateWorkOrderStatus(workOrderId: String, status: String, notes: String?): Result<com.example.iurankomplek.data.api.models.SingleWorkOrderResponse> = Result.failure(Exception("not used"))
    }

    @Test
    fun `loadVendors should update vendorState to Success when repository call is successful`() = runTest {
        val mockVendors = listOf(Vendor(id = "1", name = "V", contactPerson = "C", phoneNumber = "P", email = "E", specialty = "s", address = "A", licenseNumber = "L", insuranceInfo = "I", certifications = emptyList(), rating = 4.5, totalReviews = 1, contractStart = "2023-01-01", contractEnd = "2024-12-31", isActive = true))
        val mockResponse = VendorResponse(mockVendors)
        vendorViewModel = VendorViewModel(FakeVendorRepository(Result.success(mockResponse)))
        vendorViewModel.loadVendors()
        advanceUntilIdle()
        val state = vendorViewModel.vendorState.value
        assertTrue(state is UiState.Success)
    }

    @Test
    fun `loadVendors should update vendorState to Error when repository call fails`() = runTest {
        vendorViewModel = VendorViewModel(FakeVendorRepository(Result.failure(IOException("Network error"))))
        vendorViewModel.loadVendors()
        advanceUntilIdle()
        val state = vendorViewModel.vendorState.value
        assertTrue(state is UiState.Error)
    }

    @Test
    fun `loadVendors should handle empty vendor list`() = runTest {
        val mockResponse = VendorResponse(emptyList())
        vendorViewModel = VendorViewModel(FakeVendorRepository(Result.success(mockResponse)))
        vendorViewModel.loadVendors()
        advanceUntilIdle()
        val state = vendorViewModel.vendorState.value
        assertTrue(state is UiState.Success)
    }

    @Test
    fun `loadVendors should handle multiple vendors`() = runTest {
        val mockVendors = listOf(
            Vendor(id = "1", name = "V1", contactPerson = "C1", phoneNumber = "P1", email = "E1", specialty = "s1", address = "A1", licenseNumber = "L1", insuranceInfo = "I1", certifications = emptyList(), rating = 4.5, totalReviews = 1, contractStart = "2023-01-01", contractEnd = "2024-12-31", isActive = true),
            Vendor(id = "2", name = "V2", contactPerson = "C2", phoneNumber = "P2", email = "E2", specialty = "s2", address = "A2", licenseNumber = "L2", insuranceInfo = "I2", certifications = emptyList(), rating = 4.0, totalReviews = 2, contractStart = "2023-01-01", contractEnd = "2024-12-31", isActive = true)
        )
        val mockResponse = VendorResponse(mockVendors)
        vendorViewModel = VendorViewModel(FakeVendorRepository(Result.success(mockResponse)))
        vendorViewModel.loadVendors()
        advanceUntilIdle()
        val state = vendorViewModel.vendorState.value
        assertTrue(state is UiState.Success)
    }

    @Test
    fun `loadWorkOrders should update workOrderState to Success when repository call is successful`() = runTest {
        val mockResponse = WorkOrderResponse(data = emptyList())
        vendorViewModel = VendorViewModel(FakeVendorRepository(Result.success(VendorResponse(emptyList())), Result.success(mockResponse)))
        vendorViewModel.loadWorkOrders()
        advanceUntilIdle()
        val state = vendorViewModel.workOrderState.value
        assertTrue(state is UiState.Success)
    }

    @Test
    fun `loadWorkOrders should update workOrderState to Error when repository call fails`() = runTest {
        vendorViewModel = VendorViewModel(FakeVendorRepository(Result.failure(IOException("Network error")), Result.failure(IOException("Network error"))))
        vendorViewModel.loadWorkOrders()
        advanceUntilIdle()
        val state = vendorViewModel.workOrderState.value
        assertTrue(state is UiState.Error)
    }

    @Test
    fun `loadWorkOrders should handle empty work order list`() = runTest {
        val mockResponse = WorkOrderResponse(data = emptyList())
        vendorViewModel = VendorViewModel(FakeVendorRepository(Result.success(VendorResponse(emptyList())), Result.success(mockResponse)))
        vendorViewModel.loadWorkOrders()
        advanceUntilIdle()
        val state = vendorViewModel.workOrderState.value
        assertTrue(state is UiState.Success)
    }
}
