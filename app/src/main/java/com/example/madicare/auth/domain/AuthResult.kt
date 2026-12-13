package com.example.madicare.auth.domain

import com.google.firebase.auth.AuthCredential

/**
 * Represents the result of an authentication operation.
 */
sealed interface AuthResult {
    data class Success(val user: UserDomainModel) : AuthResult
    data class Error(val message: String, val exception: Throwable? = null) : AuthResult
    data class AccountAlreadyExists(val credential: AuthCredential, val email: String?) : AuthResult
    data class EmailLinkSent(val email: String) : AuthResult
}
