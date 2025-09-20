package com.abood.store.presentation.auth

import android.annotation.SuppressLint
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.R
import com.abood.store.data.model.common.ApiResponse
import com.abood.store.data.model.auth.AuthResponse
import com.abood.store.data.model.auth.UserData
import com.abood.store.data.repository.AuthRepositoryImpl
import com.abood.store.domin.use_case.authLS.SignUpUseCase
import com.abood.store.presentation.auth.signup.SignUpUiState
import com.abood.store.utils.ApiResult
import com.abood.store.utils.NetworkUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val signUpUseCase: SignUpUseCase,
    application: Application,
) : AndroidViewModel(application) {

    @SuppressLint("StaticFieldLeak")
    private val context = getApplication<Application>().applicationContext

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null) }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun signup() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    usernameError = null,
                    nameError = null,
                    emailError = null,
                    passwordError = null,
                    errorMessage = null,
                    shouldNavigate = false,
                    isLoading = true
                )
            }

            if (!validateInputs()) {
                _uiState.update {
                    it.copy(
                        errorMessage = context.getString(R.string.input_required),
                        isLoading = false
                    )
                }
                return@launch
            }

            if (!NetworkUtils.isInternetAvailable(context)) {
                _uiState.update {
                    it.copy(errorMessage = context.getString(R.string.no_internet_connection), isLoading = false)
                }
                return@launch
            }

            val userdata = UserData("",_uiState.value.name,_uiState.value.email,_uiState.value.username, _uiState.value.password,"","","")


            val result = signUpUseCase(userdata)

            handleAuthResult(result)
        }
    }

    private fun handleAuthResult(result: ApiResult<ApiResponse<AuthResponse>>) {
        when (result) {
            is ApiResult.Success -> {
                val response = result.data
                if (response.status.status) {
                    _uiState.update { it.copy(isLoading = false, shouldNavigate = true) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = response.status.message
                        )
                    }
                }
            }

            is ApiResult.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exception.message ?: "حدث خطأ"
                    )
                }
            }

            else -> Unit
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true
        val current = _uiState.value
        var updatedState = current.copy(
            usernameError = null,
            nameError = null,
            emailError = null,
            passwordError = null
        )

        if (current.username.isBlank()) {
            updatedState =
                updatedState.copy(usernameError = context.getString(R.string.username_required))
            isValid = false
        }
        if (current.name.isBlank()) {
            updatedState = updatedState.copy(nameError = context.getString(R.string.name_required))
            isValid = false
        }
        if (current.email.isBlank()) {
            updatedState =
                updatedState.copy(emailError = context.getString(R.string.email_required))
            isValid = false
        }
        if (current.password.isBlank()) {
            updatedState =
                updatedState.copy(passwordError = context.getString(R.string.password_required))
            isValid = false
        }

        _uiState.value = updatedState
        return isValid
    }


}
