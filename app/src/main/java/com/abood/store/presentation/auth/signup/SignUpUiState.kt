package com.abood.store.presentation.auth.signup



data class SignUpUiState(
    val username: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val shouldNavigate: Boolean = false,
    val errorMessage: String? = null
)