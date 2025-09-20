package com.abood.store.data.model.store.favorite

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddFavoriteResponseData(
    @SerialName("_id") val id: String,
    val userId: String,
    val productId: String
)