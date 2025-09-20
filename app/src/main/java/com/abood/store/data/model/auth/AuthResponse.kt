package com.abood.store.data.model.auth

import kotlinx.serialization.Serializable


@Serializable
data class AuthResponse(
    val token: String? = null,
    val user: UserData
)