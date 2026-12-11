package com.example.madicare.auth.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.madicare.auth.domain.AuthRepository
import com.example.madicare.auth.domain.AuthResult
import com.example.madicare.auth.domain.UserDomainModel
import com.example.madicare.auth.domain.toDomainModel
import com.facebook.login.LoginManager
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override val authState: Flow<UserDomainModel?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toDomainModel())
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override val currentUser: UserDomainModel?
        get() = firebaseAuth.currentUser?.toDomainModel()

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String
    ): AuthResult {
        return try {
            val credential = EmailAuthProvider.getCredential(email, password)
            val user = firebaseAuth.currentUser

            if (user != null && user.isAnonymous) {
                // Account linking for guest user
                linkGuestWithCredential(credential)
            } else {
                val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                val newUser = result.user

                if (newUser != null && displayName.isNotBlank()) {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName)
                        .build()
                    newUser.updateProfile(profileUpdates).await()
                }

                // Send email verification
                newUser?.sendEmailVerification()?.await()

                if (newUser != null) {
                    AuthResult.Success(newUser.toDomainModel())
                } else {
                    AuthResult.Error("User creation succeeded but user record is null.")
                }
            }
        } catch (e: Exception) {
            handleAuthException(e, EmailAuthProvider.getCredential(email, password), email)
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        return try {
            val credential = EmailAuthProvider.getCredential(email, password)
            val user = firebaseAuth.currentUser

            if (user != null && user.isAnonymous) {
                linkGuestWithCredential(credential)
            } else {
                val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                val signedInUser = result.user
                if (signedInUser != null) {
                    AuthResult.Success(signedInUser.toDomainModel())
                } else {
                    AuthResult.Error("Sign in succeeded but user is null.")
                }
            }
        } catch (e: Exception) {
            handleAuthException(e, EmailAuthProvider.getCredential(email, password), email)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): AuthResult {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        return signInOrLinkCredential(credential)
    }

    override suspend fun signInWithFacebook(accessToken: String): AuthResult {
        val credential = FacebookAuthProvider.getCredential(accessToken)
        return signInOrLinkCredential(credential)
    }

    override suspend fun signInAnonymously(): AuthResult {
        return try {
            val result = firebaseAuth.signInAnonymously().await()
            val user = result.user
            if (user != null) {
                AuthResult.Success(user.toDomainModel())
            } else {
                AuthResult.Error("Anonymous sign in failed.")
            }
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    override suspend fun sendPasswordReset(email: String): AuthResult {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            val dummyUser = firebaseAuth.currentUser?.toDomainModel()
                ?: UserDomainModel(uid = "", email = email)
            AuthResult.Success(dummyUser)
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    override suspend fun sendEmailVerification(): AuthResult {
        return try {
            val user = firebaseAuth.currentUser
                ?: return AuthResult.Error("No user logged in to send verification email.")
            user.sendEmailVerification().await()
            AuthResult.Success(user.toDomainModel())
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    override suspend fun linkGuestWithCredential(credential: AuthCredential): AuthResult {
        val user = firebaseAuth.currentUser
            ?: return AuthResult.Error("No active guest account to link.")

        return try {
            val result = user.linkWithCredential(credential).await()
            val linkedUser = result.user
            if (linkedUser != null) {
                AuthResult.Success(linkedUser.toDomainModel())
            } else {
                AuthResult.Error("Account linking returned null user.")
            }
        } catch (e: FirebaseAuthUserCollisionException) {
            // Credential already belongs to another existing account
            AuthResult.AccountAlreadyExists(
                credential = credential,
                email = user.email ?: e.email
            )
        } catch (e: Exception) {
            handleAuthException(e, credential)
        }
    }

    override suspend fun signOut(context: Context) {
        try {
            // Firebase Sign Out
            firebaseAuth.signOut()

            // Facebook SDK Logout
            LoginManager.getInstance().logOut()

            // Google Credential Manager state clear
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (_: Exception) {
            // Ignore sign out cleanup errors
        }
    }

    private suspend fun signInOrLinkCredential(credential: AuthCredential): AuthResult {
        val currentUser = firebaseAuth.currentUser
        return if (currentUser != null && currentUser.isAnonymous) {
            linkGuestWithCredential(credential)
        } else {
            try {
                val result = firebaseAuth.signInWithCredential(credential).await()
                val user = result.user
                if (user != null) {
                    AuthResult.Success(user.toDomainModel())
                } else {
                    AuthResult.Error("Authentication failed.")
                }
            } catch (e: Exception) {
                handleAuthException(e, credential)
            }
        }
    }

    private fun handleAuthException(
        e: Exception,
        credential: AuthCredential? = null,
        email: String? = null
    ): AuthResult {
        val message = when (e) {
            is FirebaseAuthWeakPasswordException -> "Password is too weak. Please use at least 6 characters."
            is FirebaseAuthInvalidCredentialsException -> "Invalid email or password format."
            is FirebaseAuthUserCollisionException -> {
                if (credential != null) {
                    return AuthResult.AccountAlreadyExists(credential, email ?: e.email)
                }
                "An account with this email address already exists."
            }
            is FirebaseAuthInvalidUserException -> "No user found with this email address or account has been disabled."
            is FirebaseNetworkException -> "Network error. Please check your internet connection."
            else -> e.localizedMessage ?: "An unexpected authentication error occurred."
        }
        return AuthResult.Error(message, e)
    }
}
