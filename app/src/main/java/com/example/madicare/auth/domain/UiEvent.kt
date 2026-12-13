package com.example.madicare.auth.domain

/**
 * Sealed class representing one-shot UI events emitted by ViewModel to the UI.
 */
sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    data class NavigateTo(val route: String, val popUpToRoute: String? = null, val inclusive: Boolean = false) : UiEvent()
    object NavigateBack : UiEvent()
}
