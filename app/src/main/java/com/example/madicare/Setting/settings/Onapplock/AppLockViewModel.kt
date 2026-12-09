package com.example.madicare.Setting.settings.Onapplock

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class AppLockUiState(
    val isEnabled: Boolean = false,
    val isBiometricEnabled: Boolean = true,
    val hasPinSet: Boolean = false,
    val isSettingUpPin: Boolean = false,
    val pinPromptMode: PinPromptMode = PinPromptMode.VERIFY,
    val enteredPin: String = "",
    val setupPinStage: SetupPinStage = SetupPinStage.ENTER_NEW,
    val firstEnteredPin: String = "",
    val errorMessage: String? = null,
    val isUnlocked: Boolean = false
)

enum class PinPromptMode {
    VERIFY, SET, UNLOCK
}

enum class SetupPinStage {
    ENTER_NEW, CONFIRM_NEW
}

@HiltViewModel
class AppLockViewModel @Inject constructor(
    private val appLockManager: AppLockManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AppLockUiState(
            isEnabled = appLockManager.isAppLockEnabled(),
            isBiometricEnabled = appLockManager.isBiometricEnabled(),
            hasPinSet = !appLockManager.getPin().isNullOrBlank(),
            isUnlocked = !appLockManager.isAppLockEnabled() || appLockManager.isUnlocked()
        )
    )
    val uiState: StateFlow<AppLockUiState> = _uiState.asStateFlow()

    fun toggleAppLock(enabled: Boolean) {
        if (enabled && appLockManager.getPin().isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isSettingUpPin = true,
                    setupPinStage = SetupPinStage.ENTER_NEW,
                    firstEnteredPin = "",
                    enteredPin = "",
                    errorMessage = "Please set a 4-digit PIN first"
                )
            }
        } else {
            appLockManager.setAppLockEnabled(enabled)
            _uiState.update { it.copy(isEnabled = enabled) }
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        appLockManager.setBiometricEnabled(enabled)
        _uiState.update { it.copy(isBiometricEnabled = enabled) }
    }

    fun startPinSetup() {
        _uiState.update {
            it.copy(
                isSettingUpPin = true,
                setupPinStage = SetupPinStage.ENTER_NEW,
                firstEnteredPin = "",
                enteredPin = "",
                errorMessage = null
            )
        }
    }

    fun cancelPinSetup() {
        _uiState.update { it.copy(isSettingUpPin = false, enteredPin = "", errorMessage = null) }
    }

    fun onPinDigitEntered(digit: Char) {
        val currentPin = _uiState.value.enteredPin
        if (currentPin.length < 4) {
            val newPin = currentPin + digit
            _uiState.update { it.copy(enteredPin = newPin, errorMessage = null) }
            if (newPin.length == 4) {
                handleCompletePin(newPin)
            }
        }
    }

    fun onPinDelete() {
        val currentPin = _uiState.value.enteredPin
        if (currentPin.isNotEmpty()) {
            _uiState.update { it.copy(enteredPin = currentPin.dropLast(1), errorMessage = null) }
        }
    }

    private fun handleCompletePin(pin: String) {
        val state = _uiState.value
        if (state.isSettingUpPin) {
            when (state.setupPinStage) {
                SetupPinStage.ENTER_NEW -> {
                    _uiState.update {
                        it.copy(
                            setupPinStage = SetupPinStage.CONFIRM_NEW,
                            firstEnteredPin = pin,
                            enteredPin = "",
                            errorMessage = "Confirm your 4-digit PIN"
                        )
                    }
                }
                SetupPinStage.CONFIRM_NEW -> {
                    if (pin == state.firstEnteredPin) {
                        appLockManager.setPin(pin)
                        appLockManager.setAppLockEnabled(true)
                        _uiState.update {
                            it.copy(
                                isSettingUpPin = false,
                                isEnabled = true,
                                hasPinSet = true,
                                enteredPin = "",
                                errorMessage = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                setupPinStage = SetupPinStage.ENTER_NEW,
                                firstEnteredPin = "",
                                enteredPin = "",
                                errorMessage = "PINs do not match. Try again."
                            )
                        }
                    }
                }
            }
        } else {
            val savedPin = appLockManager.getPin()
            if (pin == savedPin) {
                appLockManager.setUnlocked(true)
                _uiState.update { it.copy(isUnlocked = true, enteredPin = "", errorMessage = null) }
            } else {
                _uiState.update { it.copy(enteredPin = "", errorMessage = "Incorrect PIN. Try again.") }
            }
        }
    }

    fun unlockWithBiometric() {
        appLockManager.setUnlocked(true)
        _uiState.update { it.copy(isUnlocked = true, errorMessage = null) }
    }
}
