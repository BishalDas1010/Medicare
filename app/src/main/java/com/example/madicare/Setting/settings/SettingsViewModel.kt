package com.example.madicare.Setting.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.DATABASE.MedicareRepository
import com.example.madicare.Setting.settings.Onapplock.AppLockManager
import com.example.madicare.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val userName: String = "Bishal Das",
    val profilePhotoUrl: String? = null,
    val profilePhotoRes: Int = com.example.madicare.R.drawable.user,
    val showClearDataConfirmation: Boolean = false,
    val showPinVerificationForClear: Boolean = false,
    val enteredPin: String = "",
    val errorMessage: String? = null,
    val isCleared: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: MedicareRepository,
    private val authRepository: AuthRepository,
    private val appLockManager: AppLockManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.userProfile.collect { profile ->
                val user = authRepository.currentUser
                val googlePhoto = user?.photoUrl
                val photoUrl = profile?.profilePhotoUrl ?: googlePhoto
                val firstName = profile?.person_Frist_nameval ?: user?.displayName?.split(" ")?.firstOrNull() ?: "Bishal"
                val lastName = profile?.person_Last_name ?: user?.displayName?.split(" ")?.getOrNull(1) ?: "Das"
                val fullName = "$firstName $lastName".trim()

                _uiState.update {
                    it.copy(
                        userName = if (fullName.isNotBlank()) fullName else "Bishal Das",
                        profilePhotoUrl = photoUrl,
                        profilePhotoRes = profile?.profile_photo ?: com.example.madicare.R.drawable.user
                    )
                }
            }
        }
    }

    fun onClearDataClicked() {
        if (appLockManager.isAppLockEnabled() && !appLockManager.getPin().isNullOrBlank()) {
            _uiState.update { it.copy(showPinVerificationForClear = true, enteredPin = "", errorMessage = null) }
        } else {
            _uiState.update { it.copy(showClearDataConfirmation = true) }
        }
    }

    fun onPinDigitEntered(digit: Char) {
        val current = _uiState.value.enteredPin
        if (current.length < 4) {
            val updated = current + digit
            _uiState.update { it.copy(enteredPin = updated, errorMessage = null) }
            if (updated.length == 4) {
                verifyPin(updated)
            }
        }
    }

    fun onPinDelete() {
        val current = _uiState.value.enteredPin
        if (current.isNotEmpty()) {
            _uiState.update { it.copy(enteredPin = current.dropLast(1), errorMessage = null) }
        }
    }

    private fun verifyPin(pin: String) {
        val savedPin = appLockManager.getPin()
        if (pin == savedPin) {
            _uiState.update { it.copy(showPinVerificationForClear = false, showClearDataConfirmation = true, enteredPin = "") }
        } else {
            _uiState.update { it.copy(enteredPin = "", errorMessage = "Incorrect PIN. Try again.") }
        }
    }

    fun cancelClearData() {
        _uiState.update { it.copy(showClearDataConfirmation = false, showPinVerificationForClear = false, enteredPin = "", errorMessage = null) }
    }

    fun confirmClearAllData() {
        viewModelScope.launch {
            repository.clearAllAppData(context)
            authRepository.signOut(context)
            _uiState.update { it.copy(showClearDataConfirmation = false, isCleared = true) }
        }
    }
}
