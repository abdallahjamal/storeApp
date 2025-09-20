package com.abood.store.data.model.store.favorite

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FavoriteItem(
    @SerialName("_id") val id: String,
    val userId: String,
    val productId: String,
    val productName: String,
    val productPrice: Double,
    val productDescription: String,
    val productImageUrl: String? = null
)