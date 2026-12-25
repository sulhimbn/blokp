package com.example.iurankomplek

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iurankomplek.data.repository.VendorRepositoryImpl
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.utils.Constants
import com.example.iurankomplek.utils.UiState
import com.example.iurankomplek.viewmodel.VendorViewModel
import com.example.iurankomplek.presentation.adapter.WorkOrderAdapter
import kotlinx.coroutines.launch

class WorkOrderManagementFragment : Fragment() {
    
    private lateinit var workOrderRecyclerView: RecyclerView
    private lateinit var workOrderAdapter: WorkOrderAdapter
    private val viewModel: VendorViewModel = VendorViewModel(
        VendorRepositoryImpl(ApiConfig.getApiService())
    )
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_work_order_management, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        observeWorkOrders()
        viewModel.loadWorkOrders()
    }

    private fun setupViews(view: View) {
        workOrderRecyclerView = view.findViewById(R.id.workOrderRecyclerView)
        workOrderAdapter = WorkOrderAdapter { workOrder ->
            // Handle work order click - could navigate to work order details
            Toast.makeText(requireContext(), getString(R.string.work_order_selected, workOrder.title), Constants.Toast.DURATION_SHORT).show()
        }
        
        workOrderRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = workOrderAdapter
        }
    }
    
    private fun observeWorkOrders() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.workOrderState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            // Show loading indicator
                        }
                        is UiState.Success -> {
                            workOrderAdapter.submitList(state.data.data)
                        }
                        is UiState.Error -> {
                            Toast.makeText(requireContext(), getString(R.string.error_loading_data), Constants.Toast.DURATION_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}
