package com.example.iurankomplek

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
import kotlinx.coroutines.launch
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
class VendorViewModelTest {

    @Mock
    private lateinit var mockRepository: VendorRepository

    private lateinit var vendorViewModel: VendorViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(Dispatchers.Unconfined)
        vendorViewModel = VendorViewModel(mockRepository)
    }

    @org.junit.After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadVendors should update vendorState to Success when repository call is successful`() {
        runBlocking {
            val mockVendors = listOf(
                Vendor(
                    id = "1",
                    name = "Plumbing Services Inc",
                    contactPerson = "John Smith",
                    phoneNumber = "123-456-7890",
                    email = "contact@plumbing.com",
                    specialty = "plumbing",
                    address = "123 Main St",
                    licenseNumber = "PL-12345",
                    insuranceInfo = "General liability coverage",
                    certifications = listOf("Licensed", "Bonded"),
                    rating = 4.5,
                    totalReviews = 25,
                    contractStart = "2023-01-01",
                    contractEnd = "2024-12-31",
                    isActive = true
                )
            )
            val mockResponse = VendorResponse(mockVendors)
            Mockito.`when`(mockRepository.getVendors()).thenReturn(Result.success(mockResponse))

            vendorViewModel.loadVendors()
            val state = vendorViewModel.vendorState.value
            assertTrue(state is UiState.Success)
            assertEquals(mockVendors, (state as UiState.Success).data.data)
        }
    }

    @Test
    fun `loadVendors should update vendorState to Error when repository call fails`() {
        runBlocking {
            val errorMessage = "Network error"
            Mockito.`when`(mockRepository.getVendors()).thenReturn(Result.failure(IOException(errorMessage)))

            vendorViewModel.loadVendors()
            val state = vendorViewModel.vendorState.value
            assertTrue(state is UiState.Error)
            assertEquals(errorMessage, (state as UiState.Error).error)
        }
    }

    @Test
    fun `loadVendors should update vendorState to Loading initially`() = runBlocking {
        // Before any call the state must be Loading.
        assertTrue(vendorViewModel.vendorState.value is UiState.Loading)

        // Gate the repository so the in-flight request is observable as Loading.
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        val gatedVm = VendorViewModel(object : VendorRepository by mockRepository {
            override suspend fun getVendors(): Result<VendorResponse> {
                gate.await()
                return Result.success(VendorResponse(emptyList()))
            }
        })

        val loadJob = launch { gatedVm.loadVendors() }
        // Allow the coroutine to start and set Loading.
        delay(50)
        assertTrue(gatedVm.vendorState.value is UiState.Loading)

        gate.complete(Unit)
        loadJob.join()
        assertTrue(gatedVm.vendorState.value is UiState.Success)
    }

    @Test
    fun `loadVendors should handle empty vendor list`() {
        runBlocking {
            val mockResponse = VendorResponse(emptyList())
            Mockito.`when`(mockRepository.getVendors()).thenReturn(Result.success(mockResponse))

            vendorViewModel.loadVendors()
            val state = vendorViewModel.vendorState.value
            assertTrue(state is UiState.Success)
            assertTrue((state as UiState.Success).data.data?.isEmpty() == true)
        }
    }

    @Test
    fun `loadWorkOrders should update workOrderState to Success when repository call is successful`() {
        runBlocking {
            val mockWorkOrders = listOf(
                WorkOrder(
                    id = "WO-001",
                    title = "Fix leaking pipe",
                    description = "Kitchen sink pipe is leaking",
                    category = "plumbing",
                    priority = "high",
                    status = "pending",
                    vendorId = null,
                    vendorName = null,
                    assignedAt = null,
                    scheduledDate = null,
                    completedAt = null,
                    estimatedCost = 150.0,
                    actualCost = 0.0,
                    propertyId = "PROPERTY-001",
                    reporterId = "USER-001",
                    createdAt = "2023-06-15T10:30:00Z",
                    updatedAt = "2023-06-15T10:30:00Z",
                    attachments = listOf(),
                    notes = listOf()
                )
            )
            val mockResponse = WorkOrderResponse(mockWorkOrders)
            Mockito.`when`(mockRepository.getWorkOrders()).thenReturn(Result.success(mockResponse))

            vendorViewModel.loadWorkOrders()
            val state = vendorViewModel.workOrderState.value
            assertTrue(state is UiState.Success)
            assertEquals(mockWorkOrders, (state as UiState.Success).data.data)
        }
    }

    @Test
    fun `loadWorkOrders should update workOrderState to Error when repository call fails`() {
        runBlocking {
            val errorMessage = "Server error"
            Mockito.`when`(mockRepository.getWorkOrders()).thenReturn(Result.failure(IOException(errorMessage)))

            vendorViewModel.loadWorkOrders()
            val state = vendorViewModel.workOrderState.value
            assertTrue(state is UiState.Error)
            assertEquals(errorMessage, (state as UiState.Error).error)
        }
    }

    @Test
    fun `loadWorkOrders should update workOrderState to Loading initially`() = runBlocking {
        // Before any call the state must be Loading.
        assertTrue(vendorViewModel.workOrderState.value is UiState.Loading)

        // Gate the repository so the in-flight request is observable as Loading.
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        val gatedVm = VendorViewModel(object : VendorRepository by mockRepository {
            override suspend fun getWorkOrders(): Result<WorkOrderResponse> {
                gate.await()
                return Result.success(WorkOrderResponse(emptyList()))
            }
        })

        val loadJob = launch { gatedVm.loadWorkOrders() }
        // Allow the coroutine to start and set Loading.
        delay(50)
        assertTrue(gatedVm.workOrderState.value is UiState.Loading)

        gate.complete(Unit)
        loadJob.join()
        assertTrue(gatedVm.workOrderState.value is UiState.Success)
    }

    @Test
    fun `loadWorkOrders should handle empty work order list`() {
        runBlocking {
            val mockResponse = WorkOrderResponse(emptyList())
            Mockito.`when`(mockRepository.getWorkOrders()).thenReturn(Result.success(mockResponse))

            vendorViewModel.loadWorkOrders()
            val state = vendorViewModel.workOrderState.value
            assertTrue(state is UiState.Success)
            assertTrue((state as UiState.Success).data.data?.isEmpty() == true)
        }
    }

    @Test
    fun `loadVendors should handle multiple vendors`() {
        runBlocking {
            val mockVendors = listOf(
                Vendor(
                    id = "1",
                    name = "Plumbing Services Inc",
                    contactPerson = "John Smith",
                    phoneNumber = "123-456-7890",
                    email = "contact@plumbing.com",
                    specialty = "plumbing",
                    address = "123 Main St",
                    licenseNumber = "PL-12345",
                    insuranceInfo = "General liability coverage",
                    certifications = listOf("Licensed", "Bonded"),
                    rating = 4.5,
                    totalReviews = 25,
                    contractStart = "2023-01-01",
                    contractEnd = "2024-12-31",
                    isActive = true
                ),
                Vendor(
                    id = "2",
                    name = "Electrician Pro",
                    contactPerson = "Jane Doe",
                    phoneNumber = "098-765-4321",
                    email = "info@electrician.com",
                    specialty = "electrical",
                    address = "456 Oak Ave",
                    licenseNumber = "EL-54321",
                    insuranceInfo = "Professional liability",
                    certifications = listOf("Licensed", "Insured"),
                    rating = 4.8,
                    totalReviews = 50,
                    contractStart = "2023-03-01",
                    contractEnd = "2024-03-31",
                    isActive = true
                )
            )
            val mockResponse = VendorResponse(mockVendors)
            Mockito.`when`(mockRepository.getVendors()).thenReturn(Result.success(mockResponse))

            vendorViewModel.loadVendors()
            val state = vendorViewModel.vendorState.value
            assertTrue(state is UiState.Success)
            assertEquals(2, (state as UiState.Success).data.data?.size)
        }
    }
}
