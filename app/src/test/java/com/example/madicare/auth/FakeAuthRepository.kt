package com.example.madicare.auth

import android.app.Activity
import android.content.Context
import com.example.madicare.auth.domain.AuthRepository
import com.example.madicare.auth.domain.AuthResult
import com.example.madicare.auth.domain.UserDomainModel
import com.google.firebase.auth.AuthCredential
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAuthRepository : AuthRepository {
    private val _authState = MutableStateFlow<UserDomainModel?>(null)
    override val authState: Flow<UserDomainModel?> = _authState
    override var currentUser: UserDomainModel? = null

    override suspend fun signUpWithEmail(email: String, password: String, displayName: String): AuthResult {
        val user = UserDomainModel(uid = "fake_uid", email = email, displayName = displayName)
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        val user = UserDomainModel(uid = "fake_uid", email = email)
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun signInWithGoogle(idToken: String): AuthResult {
        val user = UserDomainModel(uid = "fake_google_uid", email = "google@example.com")
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun signInWithFacebook(accessToken: String): AuthResult {
        val user = UserDomainModel(uid = "fake_fb_uid", email = "fb@example.com")
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun signInAnonymously(): AuthResult {
        val user = UserDomainModel(uid = "fake_anon_uid", isAnonymous = true)
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun sendPasswordReset(email: String): AuthResult {
        return AuthResult.Success(UserDomainModel(uid = "", email = email))
    }

    override suspend fun sendEmailVerification(): AuthResult {
        return AuthResult.Success(currentUser ?: UserDomainModel(uid = "fake"))
    }

    override suspend fun sendSignInLinkToEmail(email: String): AuthResult {
        return AuthResult.EmailLinkSent(email)
    }

    override suspend fun signInWithEmailLink(email: String, emailLink: String): AuthResult {
        val user = UserDomainModel(uid = "fake_link_uid", email = email)
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun checkEmailExists(email: String): Boolean {
        return email == "existing@example.com"
    }

    override suspend fun sendPhoneOtp(
        activity: Activity,
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        onCodeSent("fake_verification_id")
    }

    override suspend fun verifyPhoneOtp(verificationId: String, code: String): AuthResult {
        val user = UserDomainModel(uid = "fake_phone_uid")
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun saveUserProfileToFirestore(name: String, email: String, phone: String): AuthResult {
        return AuthResult.Success(currentUser ?: UserDomainModel(uid = "fake"))
    }

    override suspend fun checkEmailOrPhoneRegistered(email: String, phone: String): Pair<Boolean, Boolean> {
        return Pair(email == "existing@example.com", phone == "+919999999999")
    }

    override suspend fun linkGuestWithCredential(credential: AuthCredential): AuthResult {
        val user = UserDomainModel(uid = currentUser?.uid ?: "fake_linked_uid", isAnonymous = false)
        currentUser = user
        _authState.value = user
        return AuthResult.Success(user)
    }

    override suspend fun signOut(context: Context) {
        currentUser = null
        _authState.value = null
    }
}
