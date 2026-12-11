package com.example.madicare.auth.presentation

import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.auth.domain.AuthRepository
import com.example.madicare.auth.domain.AuthResult
import com.example.madicare.auth.domain.UserDomainModel
import com.google.firebase.auth.AuthCredential
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<UserDomainModel?> = authRepository.authState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = authRepository.currentUser
    )

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Guest Restriction Dialog State
    var showGuestDialog by mutableStateOf(false)
        private set
    var restrictedFeatureName by mutableStateOf("")
        private set

    fun validateInput(email: String, password: String? = null): String? {
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return "Please enter a valid email address."
        }
        if (password != null && password.length < 6) {
            return "Password must be at least 6 characters long."
        }
        return null
    }

    fun signUpWithEmail(email: String, password: String, displayName: String = "") {
        val validationError = validateInput(email, password)
        if (validationError != null) {
            _uiState.value = AuthUiState.Error(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signUpWithEmail(email.trim(), password, displayName.trim())) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(result.user)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is AuthResult.AccountAlreadyExists -> {
                    _uiState.value = AuthUiState.AccountCollision(
                        credential = result.credential,
                        message = "An account already exists for ${result.email ?: "this email"}. Sign in to link accounts."
                    )
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        val validationError = validateInput(email, password)
        if (validationError != null) {
            _uiState.value = AuthUiState.Error(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithEmail(email.trim(), password)) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(result.user)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is AuthResult.AccountAlreadyExists -> {
                    _uiState.value = AuthUiState.AccountCollision(
                        credential = result.credential,
                        message = "This email belongs to an existing account. Sign in to link credentials."
                    )
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithGoogle(idToken)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                is AuthResult.AccountAlreadyExists -> {
                    _uiState.value = AuthUiState.AccountCollision(
                        credential = result.credential,
                        message = "Google account linked to an existing user. Sign in to merge."
                    )
                }
            }
        }
    }

    fun signInWithFacebook(accessToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInWithFacebook(accessToken)) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                is AuthResult.AccountAlreadyExists -> {
                    _uiState.value = AuthUiState.AccountCollision(
                        credential = result.credential,
                        message = "Facebook account linked to an existing user. Sign in to merge."
                    )
                }
            }
        }
    }

    fun signInAnonymously() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signInAnonymously()) {
                is AuthResult.Success -> _uiState.value = AuthUiState.Success(result.user)
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                else -> _uiState.value = AuthUiState.Error("Guest login failed.")
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState.Error("Please enter a valid email address.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.sendPasswordReset(email.trim())) {
                is AuthResult.Success -> _uiState.value = AuthUiState.PasswordResetSent
                is AuthResult.Error -> _uiState.value = AuthUiState.Error(result.message)
                else -> _uiState.value = AuthUiState.Error("Password reset failed.")
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            authRepository.signOut(context)
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetUiState() {
        _uiState.value = AuthUiState.Idle
    }

    fun checkGuestAction(featureName: String, onAllowed: () -> Unit) {
        val user = currentUser.value
        if (user != null && user.isAnonymous) {
            restrictedFeatureName = featureName
            showGuestDialog = true
        } else {
            onAllowed()
        }
    }

    fun dismissGuestDialog() {
        showGuestDialog = false
    }
}
