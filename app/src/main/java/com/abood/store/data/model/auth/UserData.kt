package com.abood.store.data.model.auth

import kotlinx.serialization.Serializable


@Serializable
data class UserData(
    val _id: String = "",
    val name: String? = null,
    val email: String? = null,
    val username: String? = null,
    val password: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val profilePictureUrl: String? = null
)

@Serializable
data class UpdateProfileRequest(
    val name: String? = null,
    val username: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val profilePictureUrl: String? = null

)