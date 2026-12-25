package com.example.iurankomplek

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.appcompat.app.AppCompatActivity
import com.example.iurankomplek.data.repository.VendorRepositoryImpl
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.utils.UiState
import com.example.iurankomplek.utils.Constants
import com.example.iurankomplek.viewmodel.VendorViewModel
import kotlinx.coroutines.launch

class WorkOrderDetailActivity : AppCompatActivity() {
    
    private val viewModel: VendorViewModel = VendorViewModel(
        VendorRepositoryImpl(ApiConfig.getApiService())
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_work_order_detail)
        
        // Get work order ID from intent
        val workOrderId = intent.getStringExtra("WORK_ORDER_ID")
        
        if (workOrderId != null) {
            observeWorkOrderDetails()
            viewModel.loadWorkOrderDetail(workOrderId)
        } else {
            Toast.makeText(this, getString(R.string.work_order_id_not_provided), Constants.Toast.DURATION_SHORT).show()
            finish()
        }
    }
    
    private fun observeWorkOrderDetails() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.workOrderDetailState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            // Show loading indicator
                        }
                        is UiState.Success -> {
                            displayWorkOrderDetails(state.data.data)
                        }
                        is UiState.Error -> {
                            Toast.makeText(this@WorkOrderDetailActivity, getString(R.string.error_loading_data), Constants.Toast.DURATION_SHORT).show()
                            finish()
                        }
                    }
                }
            }
        }
    }
    
    private fun displayWorkOrderDetails(workOrder: com.example.iurankomplek.model.WorkOrder) {
        findViewById<TextView>(R.id.workOrderTitle).text = workOrder.title
        findViewById<TextView>(R.id.workOrderDescription).text = workOrder.description
        findViewById<TextView>(R.id.workOrderCategory).text = workOrder.category
        findViewById<TextView>(R.id.workOrderStatus).text = workOrder.status
        findViewById<TextView>(R.id.workOrderPriority).text = workOrder.priority
        findViewById<TextView>(R.id.workOrderVendor).text = workOrder.vendorName ?: "Not assigned"
        findViewById<TextView>(R.id.workOrderEstimatedCost).text = "Rp ${workOrder.estimatedCost}"
        findViewById<TextView>(R.id.workOrderActualCost).text = "Rp ${workOrder.actualCost}"
        findViewById<TextView>(R.id.workOrderPropertyId).text = workOrder.propertyId
        findViewById<TextView>(R.id.workOrderCreatedAt).text = workOrder.createdAt
    }
}
