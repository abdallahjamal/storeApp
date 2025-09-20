package com.abood.store.data.model.store

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    @SerialName("_id") val id: String,
    val name: String,
    val name_ar: String,
)