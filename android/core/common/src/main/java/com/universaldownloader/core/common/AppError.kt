package com.universaldownloader.core.common

sealed interface AppError {
    data object NetworkUnavailable : AppError
    data object Unauthorized : AppError
    data object NotFound : AppError
    data class Server(val code: Int? = null) : AppError
    data class Unknown(val cause: Throwable? = null) : AppError
}

typealias AppResult<T> = Result<T>

