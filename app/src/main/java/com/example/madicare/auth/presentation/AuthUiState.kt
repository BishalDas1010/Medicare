package com.example.madicare.auth.presentation

import com.example.madicare.auth.domain.UserDomainModel
import com.google.firebase.auth.AuthCredential

/**
 * UI State for authentication screens and flows.
 */
sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val user: UserDomainModel) : AuthUiState
    data class Error(val message: String) : AuthUiState
    object PasswordResetSent : AuthUiState
    object VerificationEmailSent : AuthUiState
    data class AccountCollision(
        val credential: AuthCredential,
        val message: String = "An account with this email already exists. Would you like to sign in to that account?"
    ) : AuthUiState
}
