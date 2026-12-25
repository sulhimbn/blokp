package com.example.iurankomplek

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.iurankomplek.data.repository.UserRepositoryImpl
import com.example.iurankomplek.databinding.ActivityMainBinding
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.presentation.adapter.UserAdapter
import com.example.iurankomplek.session.UserSessionManager
import com.example.iurankomplek.ui.component.UserSearchFilterViewModel
import com.example.iurankomplek.utils.Constants
import com.example.iurankomplek.utils.UiState
import com.example.iurankomplek.viewmodel.UserViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : BaseActivity() {
    private lateinit var adapter: UserAdapter
    private lateinit var binding: ActivityMainBinding
    private val eventBus = EventBus()
    private val sessionManager = UserSessionManager(this)
    private val userRepository = UserRepositoryImpl(ApiConfig.getApiService(), sessionManager)
    private val viewModel: UserViewModel = UserViewModel(userRepository, eventBus)
    private val searchFilterViewModel: UserSearchFilterViewModel = UserSearchFilterViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = UserAdapter(mutableListOf(), lifecycleScope)
        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        binding.rvUsers.adapter = adapter

        setupSearchFilter()
        setupSwipeRefresh()
        observeUserState()
        observeFilteredUsers()
        viewModel.loadUsers()
    }

    private fun setupSearchFilter() {
        binding.searchFilterView.apply {
            setOnSearchQueryChanged { query ->
                searchFilterViewModel.setSearchQuery(query)
            }
            setOnSortOptionChanged { option ->
                searchFilterViewModel.setSortOption(option)
            }
            setOnClearFilters {
                searchFilterViewModel.clearFilters()
            }
            observeViewModel(this@MainActivity, searchFilterViewModel)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.loadUsers()
        }
    }

    private fun observeUserState() {
        lifecycleScope.launch {
            viewModel.usersState.collectLatest { state ->
                when (state) {
                    is UiState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.swipeRefreshLayout.isRefreshing = true
                    }
                    is UiState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.swipeRefreshLayout.isRefreshing = false
                        state.data.data?.let { users ->
                            if (users.isNotEmpty()) {
                                val validatedUsers = users.mapNotNull { user ->
                                    val email = user.email ?: ""
                                    val firstName = user.first_name ?: ""
                                    val lastName = user.last_name ?: ""
                                    if (email.isNotBlank() &&
                                        (firstName.isNotBlank() || lastName.isNotBlank())) {
                                        user
                                    } else null
                                }
                                searchFilterViewModel.setItems(validatedUsers)
                            } else {
                                Toast.makeText(this@MainActivity, getString(R.string.no_users_available), Constants.Toast.DURATION_LONG).show()
                            }
                        } ?: run {
                            Toast.makeText(this@MainActivity, getString(R.string.invalid_response_format), Constants.Toast.DURATION_LONG).show()
                        }
                    }
                    is UiState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.swipeRefreshLayout.isRefreshing = false
                        Toast.makeText(this@MainActivity, state.error, Constants.Toast.DURATION_LONG).show()
                    }
                }
            }
        }
    }

    private fun observeFilteredUsers() {
        lifecycleScope.launch {
            searchFilterViewModel.filteredItems.collectLatest { users ->
                adapter.setUsers(users)
                if (users.isEmpty() && searchFilterViewModel.isFilterActive.value) {
                    Toast.makeText(this@MainActivity, getString(R.string.no_results_found), Constants.Toast.DURATION_SHORT).show()
                }
            }
        }
    }
}
