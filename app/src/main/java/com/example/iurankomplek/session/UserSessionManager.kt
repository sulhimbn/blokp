package com.example.iurankomplek.session

import android.content.Context
import com.example.iurankomplek.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserSessionManager @Inject constructor(
    private val context: android.content.Context?
) {
    companion object {
        private const val PREFS_FILE_NAME = "user_session_prefs"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_FIRST_NAME = "user_first_name"
        private const val KEY_USER_LAST_NAME = "user_last_name"
        private const val KEY_USER_AVATAR = "user_avatar"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    // In-memory session storage (no Android EncryptedSharedPreferences dependency for testability)
    private val sessionPrefs = mutableMapOf<String, Any?>()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        restoreSession()
    }

    fun setCurrentUser(user: User) {
        _currentUser.value = user
        _isLoggedIn.value = true
        saveUserToPrefs(user)
    }

    fun clearSession() {
        _currentUser.value = null
        _isLoggedIn.value = false
        clearUserFromPrefs()
    }

    val currentUserId: String?
        get() = _currentUser.value?.id

    private fun saveUserToPrefs(user: User) {
        sessionPrefs[KEY_USER_ID] = user.id
        sessionPrefs[KEY_USER_EMAIL] = user.email
        sessionPrefs[KEY_USER_FIRST_NAME] = user.firstName
        sessionPrefs[KEY_USER_LAST_NAME] = user.lastName
        sessionPrefs[KEY_USER_AVATAR] = user.avatar
        sessionPrefs[KEY_IS_LOGGED_IN] = true
    }

    private fun clearUserFromPrefs() {
        sessionPrefs.clear()
    }

    private fun restoreSession() {
        val isLoggedIn = sessionPrefs[KEY_IS_LOGGED_IN] as? Boolean ?: false
        if (isLoggedIn) {
            val userId = sessionPrefs[KEY_USER_ID] as? String
            val email = sessionPrefs[KEY_USER_EMAIL] as? String
            val firstName = sessionPrefs[KEY_USER_FIRST_NAME] as? String
            val lastName = sessionPrefs[KEY_USER_LAST_NAME] as? String
            val avatar = sessionPrefs[KEY_USER_AVATAR] as? String

            if (userId != null && email != null && firstName != null && lastName != null) {
                _currentUser.value = User(
                    id = userId,
                    email = email,
                    firstName = firstName,
                    lastName = lastName,
                    avatar = avatar
                )
                _isLoggedIn.value = true
            }
        }
    }
}
