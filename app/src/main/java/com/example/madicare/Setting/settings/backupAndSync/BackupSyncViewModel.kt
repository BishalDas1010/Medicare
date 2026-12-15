package com.example.madicare.Setting.settings.backupAndSync

import android.content.Context
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.Data.StartupPreferencesHelper
import com.example.madicare.auth.domain.AuthRepository
import com.example.madicare.auth.domain.AuthResult
import com.example.madicare.domain.model.BackupStatus
import com.example.madicare.domain.repository.BackupRepository
import com.example.madicare.sync.BackupSyncWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class BackupSyncUiState(
    val isAutoBackupEnabled: Boolean = true,
    val isUserSignedIn: Boolean = false,
    val userEmail: String? = null,
    val isAnonymous: Boolean = false,
    val lastBackupTime: String = "Never",
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val isAuthLoading: Boolean = false,
    val progressMessage: String? = null,
    val userMessage: String? = null,
    val showEmailInputDialog: Boolean = false,
    val showEmailLinkSentDialog: Boolean = false,
    val emailLinkSentTo: String? = null
)

@HiltViewModel
class BackupSyncViewModel @Inject constructor(
    private val backupRepository: BackupRepository,
    private val authRepository: AuthRepository,
    private val prefs: StartupPreferencesHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupSyncUiState())
    val uiState: StateFlow<BackupSyncUiState> = _uiState.asStateFlow()

    private var previousWasSignedIn = authRepository.currentUser != null && authRepository.currentUser?.isAnonymous == false

    init {
        val initialAutoBackup = backupRepository.isAutoBackupEnabled()
        val initialLastTime = backupRepository.getLastBackupTime()

        _uiState.update {
            it.copy(
                isAutoBackupEnabled = initialAutoBackup,
                lastBackupTime = formatTimestamp(initialLastTime)
            )
        }

        viewModelScope.launch {
            authRepository.authState.collectLatest { user ->
                val isSignedIn = user != null && !user.isAnonymous
                val justSignedIn = isSignedIn && !previousWasSignedIn
                previousWasSignedIn = isSignedIn

                _uiState.update {
                    it.copy(
                        isUserSignedIn = isSignedIn,
                        userEmail = user?.email ?: if (isSignedIn) "Signed In User" else null,
                        isAnonymous = user?.isAnonymous ?: true
                    )
                }

                if (justSignedIn) {
                    onUserJustSignedIn()
                }
            }
        }

        viewModelScope.launch {
            backupRepository.backupStatus.collectLatest { status ->
                when (status) {
                    is BackupStatus.Idle -> {
                        _uiState.update {
                            it.copy(
                                isBackingUp = false,
                                isRestoring = false,
                                progressMessage = null
                            )
                        }
                    }
                    is BackupStatus.InProgress -> {
                        _uiState.update {
                            it.copy(
                                progressMessage = status.progressMessage
                            )
                        }
                    }
                    is BackupStatus.Success -> {
                        _uiState.update {
                            it.copy(
                                isBackingUp = false,
                                isRestoring = false,
                                progressMessage = null,
                                lastBackupTime = formatTimestamp(status.timestamp),
                                userMessage = status.message
                            )
                        }
                    }
                    is BackupStatus.Error -> {
                        _uiState.update {
                            it.copy(
                                isBackingUp = false,
                                isRestoring = false,
                                progressMessage = null,
                                userMessage = status.errorMessage
                            )
                        }
                    }
                }
            }
        }
    }

    private fun onUserJustSignedIn() {
        viewModelScope.launch {
            val lastTime = backupRepository.getLastBackupTime()
            if (lastTime == 0L) {
                _uiState.update { it.copy(userMessage = "Sign-in successful! Migrating guest data & syncing...") }
                backupRepository.performRestore()
                backupRepository.performBackup()
            } else {
                backupRepository.performBackup()
            }
        }
    }

    fun toggleAutoBackup(context: Context, enabled: Boolean) {
        backupRepository.setAutoBackupEnabled(enabled)
        _uiState.update { it.copy(isAutoBackupEnabled = enabled) }

        if (enabled) {
            BackupSyncWorker.schedule(context)
        } else {
            BackupSyncWorker.cancel(context)
        }
    }

    fun backupNow() {
        if (_uiState.value.isBackingUp || _uiState.value.isRestoring) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackingUp = true) }
            val result = backupRepository.performBackup()
            if (result.isFailure) {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Backup failed"
                _uiState.update { it.copy(isBackingUp = false, userMessage = err) }
            }
        }
    }

    fun restoreData() {
        if (_uiState.value.isBackingUp || _uiState.value.isRestoring) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true) }
            val result = backupRepository.performRestore()
            if (result.isFailure) {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Restore failed"
                _uiState.update { it.copy(isRestoring = false, userMessage = err) }
            }
        }
    }

    fun sendEmailMagicLink(email: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(userMessage = "Please enter a valid email address.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true) }
            prefs.pendingEmail = trimmedEmail
            when (val res = authRepository.sendSignInLinkToEmail(trimmedEmail)) {
                is AuthResult.EmailLinkSent -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            showEmailInputDialog = false,
                            showEmailLinkSentDialog = true,
                            emailLinkSentTo = trimmedEmail
                        )
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isAuthLoading = false, userMessage = res.message) }
                }
                else -> {
                    _uiState.update { it.copy(isAuthLoading = false) }
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true) }
            when (val res = authRepository.signInWithGoogle(idToken)) {
                is AuthResult.Success -> {
                    val user = res.user
                    authRepository.saveUserProfileToFirestore(user.displayName ?: "", user.email ?: "", "")
                    _uiState.update { it.copy(isAuthLoading = false) }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isAuthLoading = false, userMessage = res.message) }
                }
                else -> {
                    _uiState.update { it.copy(isAuthLoading = false) }
                }
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            authRepository.signOut(context)
            _uiState.update {
                it.copy(
                    isUserSignedIn = false,
                    userEmail = null,
                    isAnonymous = true,
                    userMessage = "Signed out. App is now running in Guest Mode."
                )
            }
        }
    }

    fun setShowEmailInputDialog(show: Boolean) {
        _uiState.update { it.copy(showEmailInputDialog = show) }
    }

    fun setShowEmailLinkSentDialog(show: Boolean) {
        _uiState.update { it.copy(showEmailLinkSentDialog = show) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    private fun formatTimestamp(timestamp: Long): String {
        if (timestamp <= 0L) return "Never"
        val sdf = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
