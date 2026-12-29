package com.example.iurankomplek.utils

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val error: String) : UiState<Nothing>()
    
    companion object {
        fun <T> success(data: T): UiState<T> = Success(data)
        fun <T> error(message: String): UiState<T> = Error(message)
        fun <T> loading(): UiState<T> = Loading
    }
}

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable, val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
    object Empty : Result<Nothing>()

    companion object {
        fun <T> success(data: T): Result<T> = Success(data)
        fun <T> failure(exception: Throwable): Result<T> = Error(exception, exception.message ?: "Unknown error")
    }
}

val Result<*>.isSuccess: Boolean get() = this is Result.Success
val Result<*>.isFailure: Boolean get() = this is Result.Error

inline fun <T> Result<T>.getOrNull(): T? = if (this is Result.Success) data else null

inline fun <T> Result<T>.exceptionOrNull(): Throwable? = if (this is Result.Error) exception else null

inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <T> Result<T>.onFailure(action: (Throwable) -> Unit): Result<T> {
    if (this is Result.Error) action(exception)
    return this
}