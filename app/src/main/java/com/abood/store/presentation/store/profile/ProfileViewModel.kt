package com.abood.store.presentation.store.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.data.model.auth.UpdateProfileRequest
import com.abood.store.data.model.auth.UserData
import com.abood.store.data.repository.AuthRepositoryImpl
import com.abood.store.domin.model.AppUseCase
import com.abood.store.utils.ApiResult
import com.abood.store.utils.UiState
import com.cloudinary.Cloudinary
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.cloudinary.utils.ObjectUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import androidx.core.net.toUri
import kotlinx.coroutines.flow.first


@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val appUseCase: AppUseCase,
    private val authRepository: AuthRepositoryImpl,
) : ViewModel() {


    var userProfileData by mutableStateOf(UserData())
        private set


    private val _profileUiState = MutableStateFlow<UiState<UserData>>(UiState.Loading)
    val profileUiState: StateFlow<UiState<UserData>> = _profileUiState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    var isEditing by mutableStateOf(false)
        private set


    var editableName by mutableStateOf("")
        private set
    var editablePhone by mutableStateOf("")
        private set
    var editableAddress by mutableStateOf("")
        private set
    var editableUserName by mutableStateOf("")
        private set
    var editableEmail by mutableStateOf("")
        private set
    var editableImageUrl by mutableStateOf("")
        private set


    private var selectedImageUri: Uri? = null


    init {

        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            _profileUiState.value = UiState.Loading

            appUseCase.readAuthUser().collectLatest { userData ->
                Log.d("TAG PROFILE",userData.toString())
                userData?.let {
                    _profileUiState.value = UiState.Success(it)
                    userProfileData = it
                    editableName = it.name ?: ""
                    editablePhone = it.phone ?: ""
                    editableAddress = it.address ?: ""
                    editableUserName = it.username ?: ""
                    editableEmail = it.email ?: ""
                    editableImageUrl = it.profilePictureUrl ?: ""
                } ?: run {
                    _profileUiState.value =
                        UiState.Error(Exception("User Date Not Found")) // Set error state
                }
            }
        }
    }

    fun onNameChange(newName: String) {
        editableName = newName
    }

    fun onPhoneChange(newPhone: String) {
        editablePhone = newPhone
    }

    fun onAddressChange(newAddress: String) {
        editableAddress = newAddress
    }

    fun onUsernameChange(newUserName: String) {
        editableUserName = newUserName
    }

    fun onEmailChange(newEmail: String) {
        editableEmail = newEmail
    }

    fun setImageUri(uri: Uri) {
        selectedImageUri = uri
        editableImageUrl = uri.toString()
    }


    fun toggleEditMode() {

        isEditing = !isEditing

        if (!isEditing) {
            val currentUserData = (_profileUiState.value as? UiState.Success)?.data
            currentUserData?.let {
                editableName = it.name ?: ""
                editablePhone = it.phone ?: ""
                editableAddress = it.address ?: ""
                editableUserName = it.username ?: ""
                editableEmail = it.email ?: ""
            }
        }
    }

    fun saveProfile() {
        viewModelScope.launch {

            _profileUiState.value = UiState.Loading

            _isSavingProfile.value = true
            _actionMessage.value = null

            val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
            if (token.isEmpty()) {
                _isSavingProfile.value = false
                _actionMessage.value = "Login Required"
                return@launch
            }

            Log.d("TAG token ", token)


            val updateRequest = UpdateProfileRequest(
                name = editableName,
                username = editableUserName,
                email = editableEmail,
                phone = editablePhone,
                address = editableAddress,
                profilePictureUrl = editableImageUrl,
                )

            when (val response = authRepository.updateProfile(token, updateRequest)) {

                is ApiResult.Success -> {
                    if (response.data.status.status) {
                        Log.d("TAG status ", response.data.status.status.toString())

                        _actionMessage.value =
                            response.data.status.message ?: "Profile Update Successfully"
                        response.data.data?.let { appUseCase.saveAuthUser(it.user) }
                        isEditing = false
                    } else {
                        Log.d("TAG status ", response.data.status.status.toString())
                        _actionMessage.value =
                            response.data.status.message ?: "Profile Filed Update Please Try Later"
                    }
                    _profileUiState.value = UiState.Success(
                        response.data.data?.user ?: UserData()
                    )
                }

                is ApiResult.Error -> {
                    Log.e(
                        "Tag ApiResult.Error",
                        "Save Profile Error: ${response.exception.message}",
                        response.exception
                    )
                    _actionMessage.value = response.exception.message ?: "Connected Filed"
                    _profileUiState.value =
                        UiState.Error(response.exception)
                }

                else -> {}


            }
            _isSavingProfile.value = false
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            _actionMessage.value = null
            val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
            if (token.isEmpty()) {
                _actionMessage.value = "الرجاء تسجيل الدخول"
                appUseCase.saveAppLogin(false)
                return@launch
            }
            appUseCase.saveAppLogin(false)
            _actionMessage.value = "Logged Out Success"
            _isLoggingOut.value = true
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    private fun getFileFromUri(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val file = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            outputStream.close()
            inputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun uploadAndSaveProfileImage(context: Context) {
        val uri = selectedImageUri

        // ✅ إذا ما في صورة جديدة، استخدم الصورة القديمة مباشرة
        if (uri == null) {
            Log.d("ProfileViewModel", "No new image selected, using existing image URL")
            saveProfile() // استخدم الصورة الحالية
            return
        }

        _isSavingProfile.value = true

        val file = getFileFromUri(context, uri)

        if (file == null || !file.exists()) {
            viewModelScope.launch {
                _actionMessage.emit("فشل في قراءة الصورة، حاول مرة أخرى")
                _isSavingProfile.emit(false)
            }
            return
        }

        MediaManager.get().upload(file.path)
            .option("invalidate", true)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {
                    viewModelScope.launch {
                        _actionMessage.emit("جارٍ رفع الصورة...")
                    }
                }

                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                    val progress = if (totalBytes > 0) (bytes.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f
                    Log.d("ProfileViewModel", "رفع الصورة: $progress")
                }

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val imageUrl = resultData["secure_url"] as? String
                    if (imageUrl != null) {
                        editableImageUrl = imageUrl
                        selectedImageUri = null
                        saveProfile()
                    } else {
                        viewModelScope.launch {
                            _actionMessage.emit("فشل في رفع الصورة")
                            _isSavingProfile.emit(false)
                        }
                    }
                }

                override fun onError(requestId: String, error: ErrorInfo) {
                    viewModelScope.launch {
                        _actionMessage.emit("فشل في رفع الصورة: ${error.description}")
                        _isSavingProfile.emit(false)
                    }
                }

                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            }).dispatch()
    }

}



//    fun logoutUser() {
//        viewModelScope.launch {
//            _isLoggingOut.value = true
//            _actionMessage.value = null
//            val token = appUseCase.readAuthToken().firstOrNull().orEmpty()

//            if (token.isEmpty()) {
//                _isLoggingOut.value = false
//                _actionMessage.value = "الرجاء تسجيل الدخول"
//                appUseCase.saveAppLogin(false)
//                return@launch
//            }
//             when (val response = authRepository.logout("Bearer $token")) {
//                    is ApiResult.Success -> {
//                        if (response.data.status.status) {
//                            appUseCase.saveAppLogin(false)
//                            _actionMessage.value = response.data.status.message ?:  "Logged Out Success"
//                        } else {
//                            _actionMessage.value = response.data.status.message ?: "Logout Failed"
//                        }
//                    }
//                    is ApiResult.Error -> {
//                        Log.e("ProfileViewModel", "Logout Error: ${response.exception.message}", response.exception)
//                        _actionMessage.value = response.exception.message ?: "Connected Error"
//                    }
//
//                    else -> {}
//                }
//            _isLoggingOut.value = false
//            }
//        }
