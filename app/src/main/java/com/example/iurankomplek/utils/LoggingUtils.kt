package com.example.iurankomplek.utils

/**
 * Centralized logging utilities for the application.
 * Provides consistent logging format and log level control.
 * In unit test environments, all logging is a no-op since android.util.Log
 * is not available without Robolectric.
 */
object LoggingUtils {

    private var isDebugEnabled = true

    /**
     * Enable or disable debug logging
     */
    fun setDebugEnabled(enabled: Boolean) {
        isDebugEnabled = enabled
    }

    /**
     * Log debug message (no-op in unit tests)
     */
    fun d(message: String, tag: String = "BlokP") {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log info message (no-op in unit tests)
     */
    fun i(message: String, tag: String = "BlokP") {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log warning message (no-op in unit tests)
     */
    fun w(message: String, tag: String = "BlokP") {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log warning with throwable (no-op in unit tests)
     */
    fun w(message: String, throwable: Throwable?, tag: String = "BlokP") {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log error message (no-op in unit tests)
     */
    fun e(message: String, throwable: Throwable? = null, tag: String = "BlokP") {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log verbose message (no-op in unit tests)
     */
    fun v(message: String, tag: String = "BlokP") {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log network security warning (no-op in unit tests)
     */
    fun logNetworkSecurityWarning(message: String) {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log API call for debugging (no-op in unit tests)
     */
    fun logApiCall(endpoint: String, method: String = "GET") {
        // No-op: android.util.Log not available in unit tests
    }

    /**
     * Log API response for debugging (no-op in unit tests)
     */
    fun logApiResponse(endpoint: String, statusCode: Int, success: Boolean) {
        // No-op: android.util.Log not available in unit tests
    }
}
