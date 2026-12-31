package com.example.iurankomplek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iurankomplek.data.repository.UserRepository
import com.example.iurankomplek.event.AppEvent
import com.example.iurankomplek.event.EventBus
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.utils.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val eventBus: EventBus
) : ViewModel() {

    private val _usersState = MutableStateFlow<UiState<UserResponse>>(UiState.Loading)
    val usersState: StateFlow<UiState<UserResponse>> = _usersState
    private var loadJob: Job? = null

    init {
        observeEvents()
    }

    private fun observeEvents() {
        viewModelScope.launch {
            eventBus.events.collect { event ->
                when (event) {
                    is AppEvent.UserProfileUpdated,
                    is AppEvent.RefreshAllData -> loadUsers()
                    else -> {}
                }
            }
        }
    }

    fun loadUsers() {
        // Suppress duplicate calls while a load is in flight, but allow the
        // initial load to proceed (the state starts as Loading).
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            try {
                _usersState.value = UiState.Loading
                userRepository.getUsers()
                    .onSuccess { response ->
                        _usersState.value = UiState.Success(response)
                    }
                    .onFailure { exception ->
                        _usersState.value = UiState.Error(exception.message ?: "Unknown error occurred")
                    }
            } finally {
                loadJob = null
            }
        }
    }
}
