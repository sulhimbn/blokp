package com.example.iurankomplek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iurankomplek.data.repository.VendorRepository
import com.example.iurankomplek.data.api.models.VendorResponse
import com.example.iurankomplek.data.api.models.SingleVendorResponse
import com.example.iurankomplek.data.api.models.WorkOrderResponse
import com.example.iurankomplek.data.api.models.SingleWorkOrderResponse
import com.example.iurankomplek.utils.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VendorViewModel @Inject constructor(
    private val vendorRepository: VendorRepository
) : ViewModel() {
    
    private val _vendorState = MutableStateFlow<UiState<VendorResponse>>(UiState.Loading)
    val vendorState: StateFlow<UiState<VendorResponse>> = _vendorState
    
    private val _workOrderState = MutableStateFlow<UiState<WorkOrderResponse>>(UiState.Loading)
    val workOrderState: StateFlow<UiState<WorkOrderResponse>> = _workOrderState
    
    private val _vendorDetailState = MutableStateFlow<UiState<SingleVendorResponse>>(UiState.Loading)
    val vendorDetailState: StateFlow<UiState<SingleVendorResponse>> = _vendorDetailState
    
    private val _workOrderDetailState = MutableStateFlow<UiState<SingleWorkOrderResponse>>(UiState.Loading)
    val workOrderDetailState: StateFlow<UiState<SingleWorkOrderResponse>> = _workOrderDetailState
    
    fun loadVendors() {
        if (_vendorState.value is UiState.Loading) return // Prevent duplicate calls
        
        viewModelScope.launch {
            _vendorState.value = UiState.Loading
            val result = vendorRepository.getVendors()
            result.onSuccess { response ->
                _vendorState.value = UiState.Success(response)
            }
            result.onFailure { exception ->
                _vendorState.value = UiState.Error(exception.message ?: "Unknown error occurred")
            }
        }
    }
    
    fun loadWorkOrders() {
        if (_workOrderState.value is UiState.Loading) return // Prevent duplicate calls
        
        viewModelScope.launch {
            _workOrderState.value = UiState.Loading
            val result = vendorRepository.getWorkOrders()
            result.onSuccess { response ->
                _workOrderState.value = UiState.Success(response)
            }
            result.onFailure { exception ->
                _workOrderState.value = UiState.Error(exception.message ?: "Unknown error occurred")
            }
        }
    }
    
    fun loadVendorDetail(id: String) {
        viewModelScope.launch {
            _vendorDetailState.value = UiState.Loading
            val result = vendorRepository.getVendor(id)
            result.onSuccess { response ->
                _vendorDetailState.value = UiState.Success(response)
            }
            result.onFailure { exception ->
                _vendorDetailState.value = UiState.Error(exception.message ?: "Unknown error occurred")
            }
        }
    }
    
    fun loadWorkOrderDetail(id: String) {
        viewModelScope.launch {
            _workOrderDetailState.value = UiState.Loading
            val result = vendorRepository.getWorkOrder(id)
            result.onSuccess { response ->
                _workOrderDetailState.value = UiState.Success(response)
            }
            result.onFailure { exception ->
                _workOrderDetailState.value = UiState.Error(exception.message ?: "Unknown error occurred")
            }
        }
    }
    
    fun createVendor(
        name: String,
        contactPerson: String,
        phoneNumber: String,
        email: String,
        specialty: String,
        address: String,
        licenseNumber: String,
        insuranceInfo: String,
        contractStart: String,
        contractEnd: String
    ) {
        viewModelScope.launch {
            val createResult = vendorRepository.createVendor(
                name, contactPerson, phoneNumber, email, specialty, address,
                licenseNumber, insuranceInfo, contractStart, contractEnd
            )
            createResult.onSuccess { response ->
                // Optionally refresh vendor list after creation
                loadVendors()
            }
            createResult.onFailure { exception ->
                // Handle error - could emit to a separate error state flow
            }
        }
    }
    
    fun createWorkOrder(
        title: String,
        description: String,
        category: String,
        priority: String,
        propertyId: String,
        reporterId: String,
        estimatedCost: Double
    ) {
        viewModelScope.launch {
            val createWorkOrderResult = vendorRepository.createWorkOrder(
                title, description, category, priority, propertyId, reporterId, estimatedCost
            )
            createWorkOrderResult.onSuccess { response ->
                // Optionally refresh work order list after creation
                loadWorkOrders()
            }
            createWorkOrderResult.onFailure { exception ->
                // Handle error - could emit to a separate error state flow
            }
        }
    }
}
