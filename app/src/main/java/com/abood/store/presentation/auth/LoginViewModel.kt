package com.abood.store.presentation.auth

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.R
import com.abood.store.data.model.common.ApiResponse
import com.abood.store.data.model.auth.AuthResponse
import com.abood.store.data.model.auth.UserData
import com.abood.store.data.repository.AuthRepositoryImpl
import com.abood.store.domin.model.AppUseCase
import com.abood.store.domin.repository.AuthRepository
import com.abood.store.domin.use_case.authLS.LoginUseCase
import com.abood.store.presentation.auth.login.LoginUiState
import com.abood.store.utils.ApiResult
import com.abood.store.utils.NetworkUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val useCase: AppUseCase,
    application: Application,
) : AndroidViewModel(application) {

    @SuppressLint("StaticFieldLeak")
    private val context = application.applicationContext

    private val _uiState = MutableStateFlow(LoginUiState())

    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun login() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    usernameError = null,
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
                    it.copy(
                        errorMessage = context.getString(R.string.no_internet_connection),
                        isLoading = false
                    )
                }
                return@launch
            }

            val userdata =
                UserData("", username = _uiState.value.username, password = _uiState.value.password)

            val result = loginUseCase(userdata)
            handleAuthResult(result)
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true
        val current = _uiState.value

        val updatedState = current.copy(
            usernameError = if (current.username.isBlank()) {
                isValid = false
                context.getString(R.string.username_required)
            } else null,
            passwordError = if (current.password.isBlank()) {
                isValid = false
                context.getString(R.string.password_required)
            } else null
        )

        _uiState.value = updatedState
        return isValid
    }

    private fun handleAuthResult(result: ApiResult<ApiResponse<AuthResponse>>) {
        when (result) {
            is ApiResult.Success -> {
                val response = result.data

                if (response.status.status && response.data != null) {
                    viewModelScope.launch {
                        response.data.token?.let { useCase.saveAuthToken(it) }
                        response.data.user.let {
                            useCase.saveAuthUser(it)
                            useCase.saveAppLogin(true)
                        } ?: run {
                            Log.d("TAG TEST", "user was null, so login not saved")
                        }
                    }
                    _uiState.update { it.copy(shouldNavigate = true, isLoading = false) }

                } else {
                    _uiState.update {
                        it.copy(
                            errorMessage = response.status.message,
                            isLoading = false
                        )
                    }
                }
            }

            is ApiResult.Error -> {
                _uiState.update {
                    it.copy(
                        errorMessage = result.exception.message ?: "حدث خطأ غير متوقع",
                        isLoading = false
                    )
                }
            }

            else -> Unit
        }
    }

}




