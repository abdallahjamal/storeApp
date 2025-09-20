package com.abood.store


import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.domin.model.AppUseCase
import com.abood.store.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val appUseCase: AppUseCase,
) : ViewModel() {

    var isLoading by mutableStateOf(true)
        private set

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        determineStartDestination()
    }
    private fun determineStartDestination() {


        viewModelScope.launch {
            delay(1000)

            val isFirstTime = appUseCase.readAppEntry().first()
            val isLoggedIn = appUseCase.readAppLogin().first()
            Log.d("TAG TEST", "isFirstTime=$isFirstTime, isLoggedIn=$isLoggedIn")

            _startDestination.value = when {
                !isFirstTime -> Screen.AppStarNavigation.route
                isLoggedIn -> Screen.storeNavigation.route
                else -> Screen.AppAuthNavigation.route
            }

            isLoading = false
        }
    }
}