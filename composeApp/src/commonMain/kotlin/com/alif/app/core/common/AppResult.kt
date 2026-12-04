package com.alif.app.core.common

import kotlin.coroutines.cancellation.CancellationException

/** Single result type crossing layer boundaries (domain ← data). */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

sealed class AppError(open val message: String? = null) {
    data class Network(override val message: String? = null) : AppError(message)
    data class Storage(override val message: String? = null) : AppError(message)
    data class Model(override val message: String? = null) : AppError(message)
    data class Permission(override val message: String? = null) : AppError(message)
    data class Auth(override val message: String? = null) : AppError(message)

    /** The user closed a system dialog (e.g. the Google account picker). Not an error to show. */
    data object Cancelled : AppError()
    data class Unknown(override val message: String? = null) : AppError(message)
}

inline fun <T> AppResult<T>.onSuccess(block: (T) -> Unit): AppResult<T> = also { if (it is AppResult.Success) block(it.data) }
inline fun <T> AppResult<T>.onFailure(block: (AppError) -> Unit): AppResult<T> = also { if (it is AppResult.Failure) block(it.error) }

/** Runs [block] and turns any failure into [AppResult.Failure]. Cancellation is rethrown, never swallowed. */
suspend inline fun <T> runCatchingApp(crossinline mapError: (Throwable) -> AppError = { AppError.Unknown(it.message) }, crossinline block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        AppResult.Failure(mapError(e))
    }
