package com.abood.store.data.model.common

import kotlinx.serialization.Serializable

@Serializable
data class StatusData(
    val status: Boolean,
    val message: String? = null
)
