package com.example.madicare.Setting.settings.backupAndSync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 1. Define the UI State
data class BackupSyncUiState(
    val isAutoBackupEnabled: Boolean = true,
    val isGoogleAccountConnected: Boolean = true,
    val lastBackupTime: String = "14 Dec 2026 • 10:15 AM",
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val userMessage: String? = null // For showing toast/snackbar
)

// 2. Create the ViewModel
class BackupSyncViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BackupSyncUiState())
    val uiState: StateFlow<BackupSyncUiState> = _uiState.asStateFlow()

    // Handle Auto Backup Toggle
    fun toggleAutoBackup(enabled: Boolean) {
        _uiState.update { it.copy(isAutoBackupEnabled = enabled) }
    }

    // Handle Google Account Connection (if user clicks the pill)
    fun toggleGoogleConnection() {
        _uiState.update { it.copy(isGoogleAccountConnected = !it.isGoogleAccountConnected) }
    }

    // Handle Backup Action
    fun backupNow() {
        if (_uiState.value.isBackingUp) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackingUp = true) }

            // Simulate network delay
            delay(1500)

            val currentTime = "Today, ${java.text.SimpleDateFormat("HH:mm a", java.util.Locale.getDefault()).format(java.util.Date())}"
            _uiState.update {
                it.copy(
                    isBackingUp = false,
                    lastBackupTime = currentTime,
                    userMessage = "Backup Successful!"
                )
            }
        }
    }

    // Handle Restore Action
    fun restoreData() {
        if (_uiState.value.isRestoring) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true) }

            // Simulate network delay
            delay(2000)

            _uiState.update {
                it.copy(
                    isRestoring = false,
                    userMessage = "Data Restored Successfully!"
                )
            }
        }
    }

    // Clear message after showing toast
    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}