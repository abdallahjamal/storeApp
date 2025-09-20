package com.abood.store.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.domin.model.AppUseCase
import com.abood.store.presentation.onboarding.OnBoardingEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnBoardingMVM @Inject constructor(
    private val appEntryUseCases: AppUseCase,
) : ViewModel() {


    fun onEvent(event: OnBoardingEvent, onSuccess: () -> Unit) {
        when (event) {
            is OnBoardingEvent.SaveAppEntry -> {
                saveAppEntry(onSuccess)
            }
        }
    }

    private fun saveAppEntry(onSuccess: () -> Unit) {
        viewModelScope.launch {
            appEntryUseCases.saveAppEntry()
            onSuccess()
        }
    }
}
