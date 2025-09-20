package com.abood.store.data.model.common

import kotlinx.serialization.Serializable



@Serializable
data class ApiResponse<T>(
    val status: StatusData,
    val data: T?
)

