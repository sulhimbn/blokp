package com.example.iurankomplek.data.repository

import com.example.iurankomplek.model.User
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.session.UserSessionManager
import com.example.iurankomplek.utils.ErrorHandler
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: UserSessionManager
) : BaseNetworkRepository(), UserRepository {
    
    override val errorHandler = ErrorHandler()

    companion object {
        private const val CACHE_KEY_USERS = "user_list"
    }

    override suspend fun getUsers(): Result<UserResponse> {
        return getCachedOrNetwork(
            cacheKey = CACHE_KEY_USERS,
            ttlMs = 5 * 60 * 1000L // 5 minutes TTL
        ) {
            executeWithRetry(
                operation = { apiService.getUsers() },
                transform = { it }
            )
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = getUsers()
            when (result) {
                is Result.Success -> {
                    val response = result.value
                    val user = response.data?.find { it.email == email }
                    if (user != null) {
                        val authenticatedUser = User(
                            id = email,
                            email = email,
                            firstName = user.first_name ?: "",
                            lastName = user.last_name ?: "",
                            avatar = user.avatar
                        )
                        sessionManager.setCurrentUser(authenticatedUser)
                        Result.Success(authenticatedUser)
                    } else {
                        Result.Failure(Exception("Invalid credentials"))
                    }
                }
                is Result.Failure -> Result.Failure(result.exception)
            }
        } catch (e: Exception) {
            Result.Failure(Exception("Login failed: ${e.message}"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            sessionManager.clearSession()
            // Clear user cache on logout to ensure fresh data on next login
            invalidateCache(CACHE_KEY_USERS)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(Exception("Logout failed: ${e.message}"))
        }
    }

    override fun getCurrentUserFlow(): Flow<User?> {
        return sessionManager.currentUser
    }
}
