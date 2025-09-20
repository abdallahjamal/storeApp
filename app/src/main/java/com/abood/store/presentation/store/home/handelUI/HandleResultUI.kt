package com.abood.store.presentation.store.home.handelUI

import androidx.compose.runtime.Composable
import com.abood.store.presentation.store.compont.EmptyScreen
import com.abood.store.utils.UiState

@Composable
fun <T> HandleResultUI(
    state: UiState<T>,
    loadingContent: @Composable () -> Unit = { DefaultShimmer() },
    errorContent: @Composable (Throwable) -> Unit = { EmptyScreen(message = it.message ?: "Unknown Error") },
    successContent: @Composable (T) -> Unit
) {
    when (state) {
        is UiState.Loading -> loadingContent()
        is UiState.Error -> errorContent(state.exception)
        is UiState.Success -> successContent(state.data)
    }
}

