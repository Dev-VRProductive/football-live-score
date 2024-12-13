package com.football.common.result

import kotlinx.serialization.Serializable


@Serializable
sealed class Result<out R> {
    @Serializable
    data class Success<out T>(val data: T) : Result<T>()
    @Serializable
    data class Loading<out T>(val type:String="") : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
}

fun <T> Result<T>.successOr(fallback: T): T {
    return (this as? Result.Success<T>)?.data ?: fallback
}