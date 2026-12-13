package com.example.madicare.auth.domain

import android.app.Activity
import android.content.Context
import com.google.firebase.auth.AuthCredential
import kotlinx.coroutines.flow.Flow

/**
 * Interface defining authentication contracts across providers.
 */
interface AuthRepository {
    val authState: Flow<UserDomainModel?>
    val currentUser: UserDomainModel?

    suspend fun signUpWithEmail(email: String, password: String, displayName: String = ""): AuthResult
    suspend fun signInWithEmail(email: String, password: String): AuthResult
    suspend fun signInWithGoogle(idToken: String): AuthResult
    suspend fun signInWithFacebook(accessToken: String): AuthResult
    suspend fun signInAnonymously(): AuthResult
    suspend fun sendPasswordReset(email: String): AuthResult
    suspend fun sendEmailVerification(): AuthResult
    suspend fun sendSignInLinkToEmail(email: String): AuthResult
    suspend fun signInWithEmailLink(email: String, emailLink: String): AuthResult
    suspend fun checkEmailExists(email: String): Boolean
    suspend fun sendPhoneOtp(activity: Activity, phoneNumber: String, onCodeSent: (String) -> Unit, onError: (String) -> Unit)
    suspend fun verifyPhoneOtp(verificationId: String, code: String): AuthResult
    suspend fun saveUserProfileToFirestore(name: String, email: String, phone: String): AuthResult
    suspend fun checkEmailOrPhoneRegistered(email: String, phone: String): Pair<Boolean, Boolean>
    suspend fun linkGuestWithCredential(credential: AuthCredential): AuthResult
    suspend fun signOut(context: Context)
}
