package com.abood.store.data.model.store.favorite

import kotlinx.serialization.Serializable

@Serializable
data class AddFavoriteRequest(
    val productId: String
)
