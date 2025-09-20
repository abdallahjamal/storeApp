package com.abood.store.data.model.store.cart

import kotlinx.serialization.Serializable

@Serializable
data class UpdateCartQuantityRequest(
    val quantity: Int
)