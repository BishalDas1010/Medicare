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
import com.google.firebase.auth.ActionCodeSettings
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
            firebaseAuth.sendPasswordResetEmail(email.trim()).await()
            AuthResult.Success(UserDomainModel(uid = "", email = email))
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

    override suspend fun sendSignInLinkToEmail(email: String): AuthResult {
        return try {
            val actionCodeSettings = ActionCodeSettings.newBuilder()
                .setUrl("https://medicare-8ec87.firebaseapp.com/finishSignUp")
                .setHandleCodeInApp(true)
                .setAndroidPackageName("com.example.madicare", true, "1")
                .build()

            firebaseAuth.sendSignInLinkToEmail(email.trim(), actionCodeSettings).await()
            AuthResult.EmailLinkSent(email.trim())
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    override suspend fun signInWithEmailLink(email: String, emailLink: String): AuthResult {
        return try {
            val result = firebaseAuth.signInWithEmailLink(email.trim(), emailLink).await()
            val user = result.user
            if (user != null) {
                AuthResult.Success(user.toDomainModel())
            } else {
                AuthResult.Error("Sign in with email link returned null user.")
            }
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    override suspend fun checkEmailExists(email: String): Boolean {
        return try {
            val methods = firebaseAuth.fetchSignInMethodsForEmail(email.trim()).await()
            !methods.signInMethods.isNullOrEmpty()
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun sendPhoneOtp(
        activity: android.app.Activity,
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val options = com.google.firebase.auth.PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber.trim())
            .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : com.google.firebase.auth.PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                }

                override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                    onError(e.localizedMessage ?: "Phone verification failed")
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken
                ) {
                    onCodeSent(verificationId)
                }
            })
            .build()
        com.google.firebase.auth.PhoneAuthProvider.verifyPhoneNumber(options)
    }

    override suspend fun verifyPhoneOtp(verificationId: String, code: String): AuthResult {
        return try {
            val credential = com.google.firebase.auth.PhoneAuthProvider.getCredential(verificationId, code)
            signInOrLinkCredential(credential)
        } catch (e: Exception) {
            handleAuthException(e)
        }
    }

    override suspend fun saveUserProfileToFirestore(name: String, email: String, phone: String): AuthResult {
        val user = firebaseAuth.currentUser
            ?: return AuthResult.Error("No authenticated user to save profile.")

        return try {
            val userModel = UserFirestoreModel(
                uid = user.uid,
                name = name,
                email = email,
                phone = phone,
                photoUrl = user.photoUrl?.toString(),
                isAnonymous = user.isAnonymous,
                providers = user.providerData.mapNotNull { it.providerId },
                createdAt = System.currentTimeMillis()
            )
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firestore.collection("users").document(user.uid).set(userModel)
            AuthResult.Success(user.toDomainModel())
        } catch (_: Exception) {
            AuthResult.Success(user.toDomainModel())
        }
    }

    override suspend fun checkEmailOrPhoneRegistered(email: String, phone: String): Pair<Boolean, Boolean> {
        val isEmailRegistered = checkEmailExists(email)
        return Pair(isEmailRegistered, false)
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
            try {
                val result = firebaseAuth.signInWithCredential(credential).await()
                val existingUser = result.user
                if (existingUser != null) {
                    AuthResult.Success(existingUser.toDomainModel())
                } else {
                    AuthResult.AccountAlreadyExists(
                        credential = credential,
                        email = user.email ?: e.email
                    )
                }
            } catch (ex: Exception) {
                handleAuthException(ex, credential)
            }
        } catch (e: Exception) {
            handleAuthException(e, credential)
        }
    }

    override suspend fun signOut(context: Context) {
        try {
            firebaseAuth.signOut()
            LoginManager.getInstance().logOut()
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (_: Exception) {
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
            is FirebaseAuthInvalidCredentialsException -> "Invalid credentials or email link format."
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
